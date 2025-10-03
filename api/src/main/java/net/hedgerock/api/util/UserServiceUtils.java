package net.hedgerock.api.util;

import lombok.experimental.UtilityClass;
import net.hedgerock.api.client.KeycloakClient;
import net.hedgerock.api.dto.KeycloakCredentialsRepresentation;
import net.hedgerock.api.dto.KeycloakUserRepresentation;
import net.hedgerock.api.service.PersonService;
import net.hedgerock.individual.dto.IndividualWriteDto;
import net.hedgerock.keycloak.dto.TokenResponse;
import net.hedgerock.keycloak.dto.UserLoginRequest;
import reactor.core.publisher.Mono;

@UtilityClass
public class UserServiceUtils {

    public static KeycloakUserRepresentation initUserRepresentation(IndividualWriteDto dto) {
        return new KeycloakUserRepresentation(
                null,
                dto.getEmail(),
                dto.getEmail(),
                true,
                true,
                null
        );
    }

    public static KeycloakCredentialsRepresentation initCredRepresentation(IndividualWriteDto dto) {
        return new KeycloakCredentialsRepresentation(
                "password",
                dto.getPassword(),
                false
        );
    }

    public static Mono<TokenResponse> initRegistration(
            IndividualWriteDto dto, KeycloakClient keycloakClient) {
        return keycloakClient.login(
                new UserLoginRequest(
                        dto.getEmail(),
                        dto.getPassword()
                ));
    }

    public static Mono<Void> initResetPassword(
            IndividualWriteDto dto, String keycloakUserId, String accessToken, KeycloakClient keycloakClient
    ) {
        var credentials = initCredRepresentation(dto);

        return keycloakClient.resetUserPassword(
                keycloakUserId,
                credentials,
                accessToken
        );
    }

    public static Mono<? extends net.hedgerock.keycloak.dto.TokenResponse> initError(
            String id, Throwable err, PersonService personService
    ) {
        return personService.compensateRegistration(id)
                .then(Mono.error(err));
    }
}
