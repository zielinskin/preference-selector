package zielinskin.preferences.graphql.data;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.Selection;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Repository;
import zielinskin.preferences.data.OptionEntity;
import zielinskin.preferences.data.OptionTypeEntity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Repository
public class OptionProjectionRepository {
    private final EntityManager entityManager;

    public OptionProjectionRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public Optional<Map<String, Object>> findById(int id, Set<String> optionFields, Set<String> typeFields) {
        var builder = entityManager.getCriteriaBuilder();
        var query = builder.createTupleQuery();
        var option = query.from(OptionEntity.class);
        List<Selection<?>> selections = new ArrayList<>();

        if (optionFields.contains("id")) {
            selections.add(option.get("id").alias("id"));
        }
        if (optionFields.contains("name")) {
            selections.add(option.get("name").alias("name"));
        }
        if (optionFields.contains("optionTypeId") || typeFields.contains("id")) {
            selections.add(option.<OptionTypeEntity>get("optionType").get("id").alias("optionTypeId"));
        }
        if (typeFields.contains("name")) {
            selections.add(option.join("optionType").get("name").alias("optionType.name"));
        }
        if (selections.isEmpty()) {
            // A __typename-only selection still needs to check whether the option exists.
            selections.add(option.get("id"));
        }

        PredicateSpecification<OptionEntity> hasId = (root, criteria) -> criteria.equal(root.get("id"), id);
        query.select(builder.tuple(selections.toArray(Selection<?>[]::new)))
                .where(hasId.toPredicate(option, builder));

        return Optional.ofNullable(entityManager.createQuery(query).getSingleResultOrNull())
                .map(row -> toResult(row, optionFields, typeFields));
    }

    private Map<String, Object> toResult(Tuple row, Set<String> optionFields, Set<String> typeFields) {
        Map<String, Object> option = new LinkedHashMap<>();
        Map<String, Object> type = new LinkedHashMap<>();
        for (var element : row.getElements()) {
            String alias = element.getAlias();
            if (alias == null) {
                continue;
            }
            if (optionFields.contains(alias)) {
                option.put(alias, row.get(element));
            }
        }
        if (typeFields.contains("id")) {
            type.put("id", row.get("optionTypeId"));
        }
        if (typeFields.contains("name")) {
            type.put("name", row.get("optionType.name"));
        }
        if (optionFields.contains("optionType")) {
            option.put("optionType", type);
        }
        return option;
    }
}
