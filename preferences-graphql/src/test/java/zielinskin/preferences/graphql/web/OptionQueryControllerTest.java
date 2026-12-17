package zielinskin.preferences.graphql.web;

import graphql.GraphQL;
import graphql.schema.idl.RuntimeWiring;
import graphql.schema.idl.SchemaGenerator;
import graphql.schema.idl.SchemaParser;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import zielinskin.preferences.data.*;
import zielinskin.preferences.graphql.data.OptionProjectionRepository;
import zielinskin.preferences.graphql.data.ProjectionRepository;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class OptionQueryControllerTest {
    private SessionFactory factory;
    private Session session;

    @BeforeEach
    void setUp() {
        var config = new Configuration()
                .setProperty("hibernate.connection.url", "jdbc:h2:mem:projections_" + java.util.UUID.randomUUID())
                .setProperty("hibernate.hbm2ddl.auto", "create-drop")
                .setProperty("hibernate.generate_statistics", "true")
                .addAnnotatedClass(OptionEntity.class)
                .addAnnotatedClass(OptionTypeEntity.class)
                .addAnnotatedClass(UserEntity.class)
                .addAnnotatedClass(UserPreferenceEntity.class)
                .addAnnotatedClass(OptionSelectionResultEntity.class);
        factory = config.buildSessionFactory();
        session = factory.openSession();
        var type = new OptionTypeEntity();
        type.setName("Color");
        var option = new OptionEntity();
        option.setName("Blue");
        option.setOptionType(type);
        session.beginTransaction();
        session.persist(type);
        session.persist(option);
        var empty = new OptionEntity();
        empty.setOptionType(type);
        session.persist(empty);
        for (int i = 0; i < 2; i++) {
            var user = new UserEntity();
            user.setName("User " + i);
            session.persist(user);
            var preference = new UserPreferenceEntity();
            preference.setUser(user);
            preference.setOption(option);
            preference.setPreferenceValue(5);
            preference.setNecessary(false);
            session.persist(preference);
        }
        var other = new OptionEntity();
        other.setOptionType(type);
        session.persist(other);
        var extra = new UserPreferenceEntity();
        extra.setUser(session.getReference(UserEntity.class, 1));
        extra.setOption(other);
        session.persist(extra);
        session.getTransaction().commit();
        session.clear();
    }

    @AfterEach
    void tearDown() {
        if (session != null) {
            session.close();
        }
        if (factory != null) {
            factory.close();
        }
    }

    private Map<String, Object> option(boolean batchCollections, int id, String fields) {
        var projections = new ProjectionRepository(session, batchCollections);
        var controller = new OptionQueryController(new OptionProjectionRepository(projections));
        var schema = new SchemaParser().parse(getClass().getResourceAsStream("/graphql/preferences/schema.graphqls"));
        var wiring = RuntimeWiring.newRuntimeWiring().type("Query", query -> query.dataFetcher("option",
                env -> controller.option(env.getArgument("id"), env))).build();
        var graphql = GraphQL.newGraphQL(new SchemaGenerator().makeExecutableSchema(schema, wiring)).build();
        factory.getStatistics().clear();
        var response = graphql.execute("{ option(id: " + id + ") { " + fields + " } }");
        assertTrue(response.getErrors().isEmpty(), response.getErrors().toString());
        Map<String, Map<String, Object>> data = response.getData();
        assertTrue(data.containsKey("option"));
        return data.get("option");
    }

    @ParameterizedTest(name = "batchCollections={0}")
    @ValueSource(booleans = {true, false})
    void projectsAliasedRelationshipAndSharedId(boolean batch) {
        var result = option(batch, 1, "id name optionTypeId kind: optionType { id label: name }");
        assertEquals(Map.of("id", 1, "name", "Blue", "optionTypeId", 1,
                "kind", Map.of("id", 1, "label", "Color")), result);
    }

    @ParameterizedTest(name = "batchCollections={0}")
    @ValueSource(booleans = {true, false})
    void projectsOnlyForeignKey(boolean batch) {
        var result = option(batch, 1, "optionTypeId");
        assertEquals(Map.of("optionTypeId", 1), result);
    }

    @ParameterizedTest(name = "batchCollections={0}")
    @ValueSource(booleans = {true, false})
    void resolvesTypeNameOnRelatedObject(boolean batch) {
        var result = option(batch, 1, "optionType { __typename }");
        assertEquals(Map.of("optionType", Map.of("__typename", "OptionType")), result);
    }

    @ParameterizedTest(name = "batchCollections={0}")
    @ValueSource(booleans = {true, false})
    void returnsEmptyCollectionForExistingOption(boolean batch) {
        var result = option(batch, 2, "preferences { userId }");
        assertEquals(Map.of("preferences", List.of()), result);
    }

    @ParameterizedTest(name = "batchCollections={0}")
    @ValueSource(booleans = {true, false})
    void returnsNullForMissingOptionWithCollection(boolean batch) {
        assertNull(option(batch, 4, "preferences { id }"));
    }

    @ParameterizedTest(name = "batchCollections={0}")
    @ValueSource(booleans = {true, false})
    void checksExistenceForTypeNameOnly(boolean batch) {
        assertNull(option(batch, 4, "__typename"));
    }

    @ParameterizedTest(name = "batchCollections={0}")
    @ValueSource(booleans = {true, false})
    void projectsPreferencesAlongsideOptionType(boolean batch) {
        var all = option(batch, 1, """
                name optionType { name }
                preferences { id userId optionId preferenceValue necessary }
                """);
        assertEquals("Blue", all.get("name"));
        assertEquals(Map.of("name", "Color"), all.get("optionType"));
        var preferences = (List<?>) all.get("preferences");
        assertEquals(2, preferences.size());
        for (int id = 1; id <= 2; id++) {
            assertTrue(preferences.contains(Map.of("id", id, "userId", id, "optionId", 1,
                    "preferenceValue", 5, "necessary", false)));
        }
    }

    @ParameterizedTest(name = "batchCollections={0}")
    @ValueSource(booleans = {true, false})
    void preservesDistinctPreferencesWithEqualValues(boolean batch) {
        var result = option(batch, 1, "preferences { preferenceValue }");
        var value = Map.of("preferenceValue", 5);
        assertEquals(Map.of("preferences", List.of(value, value)), result);
    }

    @ParameterizedTest(name = "batchCollections={0}")
    @ValueSource(booleans = {true, false})
    void preservesCollectionSizeForTypeNameOnly(boolean batch) {
        var result = option(batch, 1, "preferences { __typename }");
        var value = Map.of("__typename", "UserPreference");
        assertEquals(Map.of("preferences", List.of(value, value)), result);
    }

    private static final String NESTED_FIELDS = """
            preferences {
              owner: user {
                name
                preferences { optionId user { id } }
                summary: preferences { __typename }
              }
            }
            """;

    @ParameterizedTest(name = "batchCollections={0}")
    @ValueSource(booleans = {true, false})
    void groupsNestedPreferencesByUser(boolean batch) {
        var result = option(batch, 1, NESTED_FIELDS);
        var preferences = (List<?>) result.get("preferences");
        assertEquals(2, preferences.size());
        var users = preferences.stream().map(entry -> (Map<?, ?>) ((Map<?, ?>) entry).get("owner")).toList();
        var first = users.stream().filter(user -> "User 0".equals(user.get("name"))).findFirst().orElseThrow();
        var second = users.stream().filter(user -> "User 1".equals(user.get("name"))).findFirst().orElseThrow();
        var nested = (List<?>) first.get("preferences");
        assertEquals(2, nested.size());
        assertTrue(nested.contains(Map.of("optionId", 1, "user", Map.of("id", 1))));
        assertTrue(nested.contains(Map.of("optionId", 3, "user", Map.of("id", 1))));
        assertEquals(List.of(Map.of("optionId", 1, "user", Map.of("id", 2))), second.get("preferences"));
        var type = Map.of("__typename", "UserPreference");
        assertEquals(List.of(type, type), first.get("summary"));
        assertEquals(List.of(type), second.get("summary"));
    }

    @ParameterizedTest(name = "batchCollections={0}")
    @ValueSource(booleans = {true, false})
    void usesExpectedStatementCountForNestedPreferences(boolean batch) {
        option(batch, 1, NESTED_FIELDS);
        assertEquals(batch ? 3 : 1, factory.getStatistics().getPrepareStatementCount());
    }

    @Test
    void splits501ParentIdsAcrossTwoBatches() {
        session.beginTransaction();
        var parent = session.getReference(OptionEntity.class, 2);
        for (int i = 0; i < 501; i++) {
            var user = new UserEntity();
            session.persist(user);
            var preference = new UserPreferenceEntity();
            preference.setUser(user);
            preference.setOption(parent);
            session.persist(preference);
        }
        session.getTransaction().commit();
        session.clear();
        var result = option(true, 2, "preferences { user { preferences { optionId } } }");
        var entries = (List<?>) result.get("preferences");
        assertEquals(501, entries.size());
        var expected = Map.of("user", Map.of("preferences", List.of(Map.of("optionId", 2))));
        entries.forEach(entry -> assertEquals(expected, entry));
        assertEquals(4, factory.getStatistics().getPrepareStatementCount());
    }
}
