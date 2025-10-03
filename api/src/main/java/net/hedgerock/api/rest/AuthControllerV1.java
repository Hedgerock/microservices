package net.hedgerock.api.rest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.hedgerock.api.service.TokenService;
import net.hedgerock.api.service.UserService;
import net.hedgerock.individual.dto.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@Validated
@RequestMapping("/v1/auth")
public class AuthControllerV1 {

    private final UserService userService;
    private final TokenService tokenService;

    @GetMapping("/me")
    public Mono<ResponseEntity<UserInfoResponse>> getMe() {
        return userService.getUserInfo().map(ResponseEntity::ok);
    }

    @PostMapping("/login")
    public Mono<ResponseEntity<TokenResponse>> login(@Validated @RequestBody Mono<UserLoginRequest> request) {
       return request.flatMap(tokenService::login).map(ResponseEntity::ok);
    }

    @PostMapping("/refresh-token")
    public Mono<ResponseEntity<TokenResponse>> refreshToken(@Valid @RequestBody Mono<TokenRefreshRequest> request) {
        return request.flatMap(tokenService::refreshToken).map(ResponseEntity::ok);
    }

    @PostMapping("/registration")
    public Mono<ResponseEntity<TokenResponse>> register(@Valid @RequestBody Mono<IndividualWriteDto> request) {
        return request.flatMap(userService::register)
                .map(t -> ResponseEntity.status(HttpStatus.CREATED).body(t));
    }
}
