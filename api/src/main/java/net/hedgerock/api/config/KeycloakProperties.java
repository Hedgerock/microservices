package net.hedgerock.api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("application.keycloak")
public record KeycloakProperties(
        String serverUrl,
        String realmUrl,
        String realm,
        String tokenUrl,
        String clientSecret,
        String clientId,
        String adminUsername,
        String adminPassword,
        String adminClientId
) {
}
