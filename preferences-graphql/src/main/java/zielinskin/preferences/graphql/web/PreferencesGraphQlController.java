package zielinskin.preferences.graphql.web;

import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
class PreferencesGraphQlController {

    @QueryMapping
    String greeting() {
        return "Hello from Spring for GraphQL";
    }
}
