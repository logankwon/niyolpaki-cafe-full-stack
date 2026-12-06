package com.niyolpaki.cafe.account.controller;

import com.niyolpaki.cafe.account.dto.IssuedSession;
import com.niyolpaki.cafe.account.dto.LoginRequest;
import com.niyolpaki.cafe.account.dto.SessionProfile;
import com.niyolpaki.cafe.account.service.AuthService;
import com.niyolpaki.cafe.config.SessionCookies;
import com.niyolpaki.cafe.exception.HandledException;
import com.niyolpaki.cafe.utilities.ApiEnvelope;
import com.niyolpaki.cafe.utilities.ResponseHandler;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/coffeecore/auth")
public class AuthController {

    private final AuthService authService;
    private final ResponseHandler responseHandler;
    private final SessionCookies sessionCookies;

    public AuthController(AuthService authService, ResponseHandler responseHandler, SessionCookies sessionCookies) {
        this.authService = authService;
        this.responseHandler = responseHandler;
        this.sessionCookies = sessionCookies;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiEnvelope<SessionProfile>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse response
    ) {
        IssuedSession issued = authService.login(request);
        sessionCookies.write(response, issued.accessToken(), issued.refreshToken());
        return responseHandler.ok("Sesión iniciada", issued.profile());
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiEnvelope<SessionProfile>> refresh(HttpServletRequest request, HttpServletResponse response) {
        String refreshToken = sessionCookies.read(request, SessionCookies.REFRESH);
        if (refreshToken == null) {
            throw new HandledException("AUTH_REFRESH", "El token de refresco no es válido");
        }
        IssuedSession issued = authService.refresh(refreshToken);
        sessionCookies.write(response, issued.accessToken(), issued.refreshToken());
        return responseHandler.ok("Sesión renovada", issued.profile());
    }

    @GetMapping("/me")
    public ResponseEntity<ApiEnvelope<SessionProfile>> me(@AuthenticationPrincipal UserDetails user) {
        return responseHandler.ok(authService.profile(user.getUsername()));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiEnvelope<Void>> logout(HttpServletResponse response) {
        sessionCookies.clear(response);
        return responseHandler.ok("Sesión cerrada", null);
    }
}
