package zielinskin.preferences.graphql.data;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NonUniqueResultException;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Selection;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;

@Repository
public class ProjectionRepository {
    private final EntityManager entityManager;
    private final boolean batchCollections;

    public ProjectionRepository(EntityManager entityManager,
                                @Value("${zielinskin.graphql.batch-collections:true}") boolean batchCollections) {
        this.batchCollections = batchCollections;
        this.entityManager = entityManager;
    }

    /** Scalar paths are relative to this entity. Relationships name direct JPA associations. */
    public record Mapping(String id, Map<String, String> fields, Map<String, String> relationships) {}

    @Transactional(readOnly = true)
    public <T> Optional<Map<String, Object>> findOne(Class<T> entity, PredicateSpecification<T> filter,
                                                     Map<Class<?>, Mapping> mappings, Set<String> requested) {
        var builder = entityManager.getCriteriaBuilder();
        var query = builder.createTupleQuery();
        var root = query.from(entity);
        List<Selection<?>> selections = new ArrayList<>();
        var execution = new Execution(mappings, requested);
        var projection = execution.plan(root, "", selections);
        query.select(builder.tuple(selections.toArray(Selection<?>[]::new)));
        query.where(filter.toPredicate(root, builder));

        var rows = entityManager.createQuery(query).getResultList();
        var result = projection.single(rows);
        execution.loadCollections();
        return Optional.ofNullable(result);
    }

    private interface Reader {
        Object read(List<Tuple> rows);
    }

    // Each parent receives its own list, filled when all IDs for this path are known.
    private record Batch(Class<?> parentType, Path<?> parentId, String association, String prefix,
                         Map<Object, List<Map<String, Object>>> targets) implements Reader {
        @Override
        public Object read(List<Tuple> rows) {
            return targets.computeIfAbsent(rows.getFirst().get(parentId), ignored -> new ArrayList<>());
        }
    }

    private final class Execution {
        private static final int BATCH_SIZE = 500;
        private final Map<Class<?>, Mapping> mappings;
        private final Set<String> requested;
        private final Queue<Batch> pending = new ArrayDeque<>();

        Execution(Map<Class<?>, Mapping> mappings, Set<String> requested) {
            this.mappings = mappings;
            this.requested = requested;
        }

        void loadCollections() {
            while (!pending.isEmpty()) {
                var batch = pending.remove();
                if (!batch.targets().isEmpty()) {
                    load(batch);
                }
            }
        }

        private void load(Batch batch) {
            var builder = entityManager.getCriteriaBuilder();
            var query = builder.createTupleQuery();
            var parent = query.from(batch.parentType());
            var id = parent.get(mappings.get(batch.parentType()).id());
            List<Selection<?>> selections = new ArrayList<>();
            selections.add(id);
            var child = plan(parent.join(batch.association()), batch.prefix(), selections);
            query.select(builder.tuple(selections.toArray(Selection<?>[]::new)));

            var ids = List.copyOf(batch.targets().keySet());
            for (int start = 0; start < ids.size(); start += BATCH_SIZE) {
                query.where(id.in(ids.subList(start, Math.min(start + BATCH_SIZE, ids.size()))));
                Map<Object, List<Tuple>> groups = new LinkedHashMap<>();
                for (var row : entityManager.createQuery(query).getResultList()) {
                    groups.computeIfAbsent(row.get(id), ignored -> new ArrayList<>()).add(row);
                }
                groups.forEach((key, rows) -> batch.targets().get(key).addAll(child.many(rows)));
            }
        }

        // Only descend along selected paths. The entity mappings themselves may be cyclic.
        private Projection plan(From<?, ?> from, String prefix, List<Selection<?>> selections) {
            var mapping = mappings.get(from.getJavaType());
            if (mapping == null) {
                throw new IllegalArgumentException("Missing projection mapping for " + from.getJavaType());
            }
            Map<String, Path<?>> columns = new LinkedHashMap<>();
            Map<String, Path<?>> fields = new LinkedHashMap<>();
            Map<String, Reader> children = new LinkedHashMap<>();
            // Identity is needed even when only __typename or non-unique values are requested.
            var id = columns.computeIfAbsent(mapping.id(), from::get);
            mapping.fields().forEach((field, path) -> {
                if (requested.contains(prefix + field)) {
                    fields.put(field, columns.computeIfAbsent(path, key -> resolve(from, key)));
                }
            });
            selections.addAll(columns.values());

            mapping.relationships().forEach((field, association) -> {
                if (requested.contains(prefix + field)) {
                    var childPrefix = prefix + field + "/";
                    if (batchCollections && entityManager.getMetamodel().entity(from.getJavaType())
                            .getAttribute(association).isCollection()) {
                        var batch = new Batch(from.getJavaType(), id, association, childPrefix, new LinkedHashMap<>());
                        pending.add(batch);
                        children.put(field, batch);
                    } else {
                        var join = from.join(association, JoinType.LEFT);
                        var child = plan(join, childPrefix, selections);
                        children.put(field, new Relationship(join.getAttribute().isCollection(), child));
                    }
                }
            });
            return new Projection(id, fields, children);
        }
    }

    private static Path<?> resolve(Path<?> path, String entityPath) {
        for (String attribute : entityPath.split("\\.")) {
            path = path.get(attribute);
        }
        return path;
    }

    private record Relationship(boolean collection, Projection target) implements Reader {
        @Override
        public Object read(List<Tuple> rows) {
            return collection ? target.many(rows) : target.single(rows);
        }
    }

    private record Projection(Path<?> id, Map<String, Path<?>> fields, Map<String, Reader> children) {
        Map<String, Object> single(List<Tuple> rows) {
            if (rows.isEmpty() || rows.getFirst().get(id) == null) {
                return null;
            }
            var key = rows.getFirst().get(id);
            if (rows.stream().anyMatch(row -> !key.equals(row.get(id)))) {
                throw new NonUniqueResultException();
            }
            return assemble(rows);
        }

        List<Map<String, Object>> many(List<Tuple> rows) {
            // Group within this parent only. A null ID represents an unmatched left join.
            Map<Object, List<Tuple>> groups = new LinkedHashMap<>();
            for (var row : rows) {
                var key = row.get(id);
                if (key != null) {
                    groups.computeIfAbsent(key, ignored -> new ArrayList<>()).add(row);
                }
            }
            return groups.values().stream().map(this::assemble).toList();
        }

        Map<String, Object> assemble(List<Tuple> rows) {
            Map<String, Object> result = new LinkedHashMap<>();
            fields.forEach((name, path) -> result.put(name, rows.getFirst().get(path)));
            children.forEach((name, child) -> result.put(name, child.read(rows)));
            return result;
        }
    }
}
