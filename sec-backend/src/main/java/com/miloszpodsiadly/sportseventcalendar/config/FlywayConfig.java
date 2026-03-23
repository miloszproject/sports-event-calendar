package com.miloszpodsiadly.sportseventcalendar.config;

import org.flywaydb.core.Flyway;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.util.Arrays;

@Configuration
public class FlywayConfig {

    @Bean(initMethod = "migrate")
    public Flyway flyway(DataSource dataSource, @Value("${spring.flyway.locations:classpath:db/migration}") String locations) {
        String[] parsedLocations = Arrays.stream(locations.split(","))
            .map(String::trim)
            .filter(value -> !value.isEmpty())
            .toArray(String[]::new);

        return Flyway.configure()
            .dataSource(dataSource)
            .locations(parsedLocations)
            .load();
    }

    @Bean
    public static BeanFactoryPostProcessor entityManagerFactoryDependsOnFlyway() {
        return new BeanFactoryPostProcessor() {
            @Override
            public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
                if (!beanFactory.containsBeanDefinition("entityManagerFactory")) {
                    return;
                }

                BeanDefinition beanDefinition = beanFactory.getBeanDefinition("entityManagerFactory");
                String[] existingDependencies = beanDefinition.getDependsOn();
                if (existingDependencies == null || existingDependencies.length == 0) {
                    beanDefinition.setDependsOn("flyway");
                    return;
                }

                String[] updatedDependencies = Arrays.copyOf(existingDependencies, existingDependencies.length + 1);
                updatedDependencies[existingDependencies.length] = "flyway";
                beanDefinition.setDependsOn(updatedDependencies);
            }
        };
    }
}
