package com.example.kubernetes.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.context.ConfigurationPropertiesAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class AppPropertiesTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
        .withUserConfiguration(PropertiesConfig.class)
        .withConfiguration(
            org.springframework.boot.autoconfigure.AutoConfigurations.of(
                ConfigurationPropertiesAutoConfiguration.class
            )
        );

    @Test
    void shouldBindAllAppProperties() {
        contextRunner
            .withPropertyValues(
                "app.name=kubernetes-demo",
                "app.env=dev",
                "app.message=Hola desde test",
                "app.feature-flag=true",
                "app.api-key=test-api-key",
                "app.db-password=test-db-password"
            )
            .run(context -> {
                AppProperties properties = context.getBean(AppProperties.class);

                assertThat(properties.getName()).isEqualTo("kubernetes-demo");
                assertThat(properties.getEnv()).isEqualTo("dev");
                assertThat(properties.getMessage()).isEqualTo("Hola desde test");
                assertThat(properties.isFeatureFlag()).isTrue();
                assertThat(properties.getApiKey()).isEqualTo("test-api-key");
                assertThat(properties.getDbPassword()).isEqualTo("test-db-password");
            });
    }

    @Test
    void shouldUseDefaultBooleanValueWhenFeatureFlagIsNotConfigured() {
        contextRunner
            .withPropertyValues(
                "app.name=kubernetes-demo"
            )
            .run(context -> {
                AppProperties properties = context.getBean(AppProperties.class);

                assertThat(properties.getName()).isEqualTo("kubernetes-demo");
                assertThat(properties.isFeatureFlag()).isFalse();
                assertThat(properties.getEnv()).isNull();
                assertThat(properties.getMessage()).isNull();
                assertThat(properties.getApiKey()).isNull();
                assertThat(properties.getDbPassword()).isNull();
            });
    }
}
