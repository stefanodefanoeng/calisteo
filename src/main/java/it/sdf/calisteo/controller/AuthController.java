package it.sdf.calisteo.controller;

import it.sdf.calisteo.dto.AuthLoginRequestDto;
import it.sdf.calisteo.dto.AuthRegisterRequestDto;
import it.sdf.calisteo.dto.AuthResponseDto;
import it.sdf.calisteo.dto.CambioPasswordRequestDto;
import it.sdf.calisteo.dto.UtenteResponseDto;
import it.sdf.calisteo.service.AuthResult;
import it.sdf.calisteo.service.AuthService;
import it.sdf.calisteo.service.AuthenticatedActor;
import it.sdf.calisteo.service.UtenteService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String REFRESH_COOKIE = "refresh_token";

    private final AuthService authService;
    private final UtenteService utenteService;
    private final int refreshTokenDays;
    private final boolean cookieSecure;

    public AuthController(AuthService authService, UtenteService utenteService,
            @Value("${calisteo.auth.refresh-token-days}") int refreshTokenDays,
            @Value("${calisteo.auth.cookie-secure}") boolean cookieSecure) {
        this.authService = authService;
        this.utenteService = utenteService;
        this.refreshTokenDays = refreshTokenDays;
        this.cookieSecure = cookieSecure;
    }

    @GetMapping("/csrf")
    public ResponseEntity<Void> csrf(CsrfToken token) {
        token.getToken();
        return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody AuthLoginRequestDto request,
            HttpServletRequest servletRequest) {
        return authResponse(authService.login(request, clientAddress(servletRequest)));
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDto> register(@Valid @RequestBody AuthRegisterRequestDto request,
            HttpServletRequest servletRequest) {
        return authResponse(authService.register(request, clientAddress(servletRequest)));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDto> refresh(
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken,
            HttpServletRequest request) {
        return authResponse(authService.refresh(refreshToken, clientAddress(request)));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@AuthenticationPrincipal Jwt jwt,
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken) {
        Long userId = jwt == null ? null : Long.valueOf(jwt.getSubject());
        String sessionId = jwt == null ? null : jwt.getClaimAsString("sid");
        authService.logout(userId, sessionId, refreshToken);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, refreshCookie("", Duration.ZERO).toString()).build();
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    public UtenteResponseDto me() {
        return utenteService.getById(AuthenticatedActor.requireId());
    }

    @PostMapping("/password")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody CambioPasswordRequestDto request) {
        utenteService.changeCurrentPassword(request.passwordAttuale(), request.nuovaPassword());
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<AuthResponseDto> authResponse(AuthResult result) {
        ResponseCookie cookie = refreshCookie(result.refreshToken(),
                Duration.ofDays(refreshTokenDays));
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(new AuthResponseDto(result.accessToken(), result.utente()));
    }

    private ResponseCookie refreshCookie(String token, Duration maxAge) {
        return ResponseCookie.from(REFRESH_COOKIE, token)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Strict")
                .path("/api/auth")
                .maxAge(maxAge)
                .build();
    }

    private String clientAddress(HttpServletRequest request) {
        return request.getRemoteAddr() == null ? "unknown" : request.getRemoteAddr();
    }
}
