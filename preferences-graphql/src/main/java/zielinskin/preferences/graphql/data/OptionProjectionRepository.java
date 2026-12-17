package zielinskin.preferences.graphql.data;

import org.springframework.stereotype.Repository;
import zielinskin.preferences.data.OptionEntity;
import zielinskin.preferences.data.OptionTypeEntity;
import zielinskin.preferences.data.UserEntity;
import zielinskin.preferences.data.UserPreferenceEntity;
import zielinskin.preferences.graphql.data.ProjectionRepository.Mapping;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Repository
public class OptionProjectionRepository {
    private static final Map<Class<?>, Mapping> MAPPINGS = Map.of(
            OptionEntity.class, new Mapping("id",
                    Map.of("id", "id",
                            "name", "name",
                            "optionTypeId", "optionType.id"),
                    Map.of("optionType", "optionType", "preferences", "preferences")),
            OptionTypeEntity.class, new Mapping("id",
                    Map.of("id", "id",
                            "name", "name"), Map.of()),
            UserPreferenceEntity.class, new Mapping("id", Map.of(
                    "id", "id",
                    "userId", "user.id",
                    "optionId", "option.id",
                    "preferenceValue", "preferenceValue",
                    "necessary", "necessary"
            ), Map.of("user", "user")),
            UserEntity.class, new Mapping("id",
                    Map.of("id", "id",
                            "name", "name"),
                    Map.of("preferences", "preferences"))
    );

    private final ProjectionRepository projections;

    public OptionProjectionRepository(ProjectionRepository projections) {
        this.projections = projections;
    }

    public Optional<Map<String, Object>> findById(int id, Set<String> fields) {
        return projections.findOne(OptionEntity.class, (root, builder) -> builder.equal(root.get("id"), id),
                MAPPINGS, fields);
    }
}
