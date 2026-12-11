package com.gerzontoro.backend.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.DelegatingSecurityContextRepository;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

/** Inicio de sesión, sesión actual y token CSRF. El cierre de sesión lo atiende SecurityConfig. */
@RestController
@RequestMapping("/api/auth")
class AuthController {

    private static final int MAX_USERNAME_LENGTH = 128;

    record LoginRequest(String username, String password) {}

    record SessionInfo(String username) {}

    private final AuthenticationManager authenticationManager;
    private final LoginAttemptLimiter limiter;
    private final CsrfTokenRepository csrfTokenRepository;
    private final SecurityContextRepository securityContextRepository = new DelegatingSecurityContextRepository(
            new RequestAttributeSecurityContextRepository(), new HttpSessionSecurityContextRepository());

    AuthController(AuthenticationManager authenticationManager, LoginAttemptLimiter limiter,
                   CsrfTokenRepository csrfTokenRepository) {
        this.authenticationManager = authenticationManager;
        this.limiter = limiter;
        this.csrfTokenRepository = csrfTokenRepository;
    }

    /**
     * Entrega la cookie XSRF-TOKEN. La interfaz la llama antes de enviar el primer POST y
     * después de cerrar sesión, porque Spring la borra al salir.
     */
    @GetMapping("/csrf")
    ResponseEntity<Void> csrf(HttpServletRequest request, HttpServletResponse response) {
        // Se escribe a mano: leer el token diferido de Spring no escribía la cookie en las pruebas.
        if (csrfTokenRepository.loadToken(request) == null) {
            csrfTokenRepository.saveToken(csrfTokenRepository.generateToken(request), request, response);
        }
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/login")
    ResponseEntity<SessionInfo> login(@RequestBody LoginRequest body,
                                      HttpServletRequest request, HttpServletResponse response) {
        String client = request.getRemoteAddr();
        if (limiter.isBlocked(client)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .header(HttpHeaders.RETRY_AFTER, String.valueOf(limiter.retryAfterSeconds(client)))
                    .build();
        }

        String username = body.username() == null ? "" : body.username();
        String password = body.password() == null ? "" : body.password();
        if (!hasAcceptableShape(username, password)) {
            limiter.recordFailure(client);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(username, password));
        } catch (AuthenticationException ex) {
            limiter.recordFailure(client); // mismo resultado si el usuario no existe o la clave es incorrecta
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        limiter.recordSuccess(client);

        // Un identificador de sesión nuevo al entrar evita la fijación de sesión (amenaza A2).
        request.getSession(true);
        request.changeSessionId();

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response); // sin esto no queda en la sesión

        return ResponseEntity.ok(new SessionInfo(authentication.getName()));
    }

    @GetMapping("/me")
    SessionInfo me(Authentication authentication) {
        return new SessionInfo(authentication.getName());
    }

    /** Evita enviar a bcrypt textos enormes o de más de 72 bytes, que no podrían ser una clave válida. */
    private static boolean hasAcceptableShape(String username, String password) {
        return username.length() <= MAX_USERNAME_LENGTH
                && password.getBytes(StandardCharsets.UTF_8).length <= FacilitatorBootstrap.MAX_PASSWORD_BYTES;
    }
}
