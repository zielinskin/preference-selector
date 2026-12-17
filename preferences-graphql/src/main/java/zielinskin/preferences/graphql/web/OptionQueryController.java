package zielinskin.preferences.graphql.web;

import graphql.schema.DataFetchingEnvironment;
import graphql.schema.SelectedField;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import zielinskin.preferences.graphql.data.OptionProjectionRepository;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
class OptionQueryController {
    private final OptionProjectionRepository repository;

    OptionQueryController(OptionProjectionRepository repository) {
        this.repository = repository;
    }

    @QueryMapping
    Map<String, Object> option(@Argument("id") int id, DataFetchingEnvironment environment) {
        Set<String> fields = environment.getSelectionSet().getFields().stream()
                .map(SelectedField::getQualifiedName)
                .collect(Collectors.toSet());
        return repository.findById(id, fields).orElse(null);
    }
}
