package zielinskin.preferences.configuration;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class PreferencesInstrumentationConfiguration {
    @Bean
    public GroupedOpenApi preferencesDocket() {


        return GroupedOpenApi.builder()
                .group("Preferences")
                .pathsToMatch("/preferences/**")
                .build();
    }

    @Bean
    public GroupedOpenApi testDocket() {
        return GroupedOpenApi.builder()
                .group("Test")
                .pathsToMatch("/test/**")
                .build();
    }
}
