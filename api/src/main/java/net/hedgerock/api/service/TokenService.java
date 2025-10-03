package net.hedgerock.api.service;

import io.opentelemetry.instrumentation.annotations.WithSpan;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import net.hedgerock.api.client.KeycloakClient;
import net.hedgerock.api.mapper.KeycloakMapper;
import net.hedgerock.api.mapper.TokenResponseMapper;
import net.hedgerock.individual.dto.TokenRefreshRequest;
import net.hedgerock.individual.dto.TokenResponse;
import net.hedgerock.individual.dto.UserLoginRequest;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class TokenService {

    private final KeycloakClient keycloakClient;
    private final KeycloakMapper keycloakMapper;
    private final TokenResponseMapper tokenResponseMapper;

    @WithSpan("tokenService.login")
    public Mono<TokenResponse> login(UserLoginRequest userLoginRequest) {
        var kcUserLoginRequest = keycloakMapper.toKeycloakTokenRefreshRequest(userLoginRequest);

        return keycloakClient.login(kcUserLoginRequest)
                .doOnNext(t ->
                        log.info("Token successfully generated for email = [{}]", userLoginRequest.getEmail()))
                .doOnError(e ->
                        log.error("Failed to generate token for email = [{}]", userLoginRequest.getEmail()))
                .map(tokenResponseMapper::toTokenResponse);
    }

    @WithSpan("tokenService.refreshToken")
    public Mono<TokenResponse> refreshToken(TokenRefreshRequest tokenRefreshRequest) {
        var kcTokenRefreshRequest = keycloakMapper.toKeycloakTokenRefreshRequest(tokenRefreshRequest);

        return keycloakClient.refreshToken(kcTokenRefreshRequest)
                .doOnNext(t -> log.info("Token refreshed successfully"))
                .map(tokenResponseMapper::toTokenResponse);
    }

    @WithSpan("tokenService.obtainAdminServiceToken")
    public Mono<TokenResponse> obtainAdminServiceToken() {
        return keycloakClient.adminLogin()
                .doOnNext(t -> log.info("Admin token obtained"))
                .map(tokenResponseMapper::toTokenResponse);
    }

}



























