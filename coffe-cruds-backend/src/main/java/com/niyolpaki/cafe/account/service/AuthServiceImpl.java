package com.niyolpaki.cafe.account.service;

import com.niyolpaki.cafe.account.dao.StaffUserRepository;
import com.niyolpaki.cafe.account.dto.IssuedSession;
import com.niyolpaki.cafe.account.dto.LoginRequest;
import com.niyolpaki.cafe.account.dto.SessionProfile;
import com.niyolpaki.cafe.account.entity.StaffRole;
import com.niyolpaki.cafe.account.entity.StaffUser;
import com.niyolpaki.cafe.config.AccessCatalog;
import com.niyolpaki.cafe.config.JwtService;
import com.niyolpaki.cafe.exception.HandledException;
import io.jsonwebtoken.JwtException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final StaffUserRepository staffUserRepository;
    private final JwtService jwtService;
    private final AccessCatalog accessCatalog;

    public AuthServiceImpl(
            AuthenticationManager authenticationManager,
            StaffUserRepository staffUserRepository,
            JwtService jwtService,
            AccessCatalog accessCatalog
    ) {
        this.authenticationManager = authenticationManager;
        this.staffUserRepository = staffUserRepository;
        this.jwtService = jwtService;
        this.accessCatalog = accessCatalog;
    }

    @Override
    public IssuedSession login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password())
            );
        } catch (AuthenticationException ex) {
            throw new HandledException("AUTH_INVALID", "Usuario o contraseña incorrectos");
        }
        StaffUser user = staffUserRepository.findByUsernameAndActiveTrue(request.username())
                .orElseThrow(() -> new HandledException("AUTH_INVALID", "Usuario o contraseña incorrectos"));
        return issue(user);
    }

    @Override
    public IssuedSession refresh(String refreshToken) {
        String username;
        try {
            username = jwtService.parseRefresh(refreshToken).getSubject();
        } catch (JwtException | IllegalArgumentException ex) {
            throw new HandledException("AUTH_REFRESH", "El token de refresco no es válido");
        }
        StaffUser user = staffUserRepository.findByUsernameAndActiveTrue(username)
                .orElseThrow(() -> new HandledException("AUTH_REFRESH", "La sesión ya no existe"));
        return issue(user);
    }

    @Override
    public SessionProfile profile(String username) {
        StaffUser user = staffUserRepository.findByUsernameAndActiveTrue(username)
                .orElseThrow(() -> new HandledException("AUTH_INVALID", "La sesión ya no existe"));
        return profileOf(user);
    }

    private IssuedSession issue(StaffUser user) {
        String role = user.getRole().name();
        return new IssuedSession(
                profileOf(user),
                jwtService.generateAccessToken(user.getUsername(), role),
                jwtService.generateRefreshToken(user.getUsername(), role)
        );
    }

    private SessionProfile profileOf(StaffUser user) {
        StaffRole role = user.getRole();
        return new SessionProfile(
                user.getUsername(),
                user.getFullName(),
                role.name(),
                accessCatalog.modulesFor(role),
                accessCatalog.editableFor(role)
        );
    }
}
