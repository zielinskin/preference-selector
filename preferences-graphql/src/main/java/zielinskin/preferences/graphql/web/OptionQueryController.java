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
        var fields = environment.getSelectionSet().getImmediateFields();
        Set<String> optionFields = fields.stream()
                .map(SelectedField::getName)
                .collect(Collectors.toSet());
        Set<String> typeFields = fields.stream()
                .filter(field -> field.getName().equals("optionType"))
                .flatMap(field -> field.getSelectionSet().getImmediateFields().stream())
                .map(SelectedField::getName)
                .collect(Collectors.toSet());

        return repository.findById(id, optionFields, typeFields).orElse(null);
    }
}
