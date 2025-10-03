package net.hedgerock.api.service;

import io.opentelemetry.instrumentation.annotations.WithSpan;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.hedgerock.api.client.KeycloakClient;
import net.hedgerock.api.exception.ApiException;
import net.hedgerock.api.mapper.TokenResponseMapper;
import net.hedgerock.individual.dto.IndividualWriteDto;
import net.hedgerock.individual.dto.TokenResponse;
import net.hedgerock.individual.dto.UserInfoResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.ZoneOffset;

import static net.hedgerock.api.util.UserServiceUtils.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final PersonService personService;
    private final KeycloakClient keycloakClient;
    private final TokenResponseMapper tokenResponseMapper;

    @WithSpan("userService.getUserInfo")
    public Mono<UserInfoResponse> getUserInfo() {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .flatMap(UserService::getUserInfoResponseMono)
                .switchIfEmpty(Mono.error(
                        new ApiException("Unable to get current user info")
                ));
    }

    private static Mono<UserInfoResponse> getUserInfoResponseMono(Authentication authentication) {
        if (authentication.getPrincipal() instanceof Jwt jwt) {
            var userInfoResponse = new UserInfoResponse();

            userInfoResponse.setId(jwt.getSubject());
            userInfoResponse.setEmail(jwt.getClaimAsString("email"));
            userInfoResponse.setRoles(jwt.getClaimAsStringList("roles"));

            if (jwt.getIssuedAt() != null) {
                userInfoResponse.setCreatedAt(jwt.getIssuedAt().atOffset(ZoneOffset.UTC));
            }

            log.info("User = [email={}] was successfully authenticated", userInfoResponse.getEmail());

            return Mono.just(userInfoResponse);
        }

        log.error("Unable to get current user info");
        return Mono.error(new ApiException("Unable to get current user info"));
    }

    @WithSpan("userService.register")
    public Mono<TokenResponse> register(IndividualWriteDto request) {
        return personService.register(request) // Mono<UUID> personId
                .flatMap(personId ->
                        keycloakClient.adminLogin()
                                .flatMap(adminToken -> {
                                    var kcUser = new net.hedgerock.api.dto.KeycloakUserRepresentation(
                                            null,
                                            request.getEmail(),
                                            request.getEmail(),
                                            true,
                                            true,
                                            null
                                    );
                                    return keycloakClient.registerUser(adminToken, kcUser)
                                            .flatMap(kcUserId -> {
                                                var cred = new net.hedgerock.api.dto.KeycloakCredentialsRepresentation(
                                                        "password",
                                                        request.getPassword(),
                                                        false
                                                );
                                                return keycloakClient
                                                        .resetUserPassword(kcUserId, cred, adminToken.getAccessToken())
                                                        .thenReturn(kcUserId);
                                            })
                                            .flatMap(r ->
                                                    keycloakClient.login(
                                                            new net.hedgerock.keycloak.dto.UserLoginRequest(
                                                                    request.getEmail(),
                                                                    request.getPassword()
                                                            )
                                                    )
                                            )
                                            .onErrorResume(err ->
                                                    personService.compensateRegistration(personId.getId().toString())
                                                            .then(Mono.error(err))
                                            )
                                            .map(tokenResponseMapper::toTokenResponse);

                                })
                );
    }

//    @WithSpan("userService.register")
//    public Mono<TokenResponse> register(IndividualWriteDto dto) {
//        return personService.register(dto)
//            .flatMap(personId ->
//                keycloakClient.adminLogin()
//                        .flatMap(adminToken -> {
//                            var kcUser = initUserRepresentation(dto);
//
//                            return keycloakClient.registerUser(adminToken.getAccessToken(), kcUser)
//                                    .flatMap(keycloakUserId ->
//                                            initResetPassword(dto, keycloakUserId, adminToken.getAccessToken(), keycloakClient)
//                                    .flatMap(r -> initRegistration(dto, keycloakClient))
//                                    .onErrorResume(err ->
//                                            initError(personId.getId().toString(), err, personService))
//                                    .map(tokenResponseMapper::toTokenResponse)
//                            );
//                        })
//                );
//    }

}
