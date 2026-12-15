package zielinskin.preferences.data;

import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration(proxyBeanMethods = false)
@EntityScan(basePackageClasses = OptionEntity.class)
@EnableJpaRepositories(basePackageClasses = OptionRepository.class)
class PreferencesPersistenceConfiguration {
}
