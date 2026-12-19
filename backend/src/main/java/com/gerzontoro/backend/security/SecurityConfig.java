package com.gerzontoro.backend.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HeaderWriterLogoutHandler;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.header.writers.ClearSiteDataHeaderWriter;

/**
 * Reglas de acceso (EX-20). Todo se deniega salvo lo que se permite aquí de forma explícita.
 * Amenazas que responde: A1, A2, A3 y A13 de docs/modelo-amenazas.md.
 */
@Configuration
class SecurityConfig {

    /** Prefijo __Host-: el navegador solo la acepta con Secure, Path=/ y sin Domain (ASVS V3.3.1). */
    static final String CSRF_COOKIE = "__Host-XSRF-TOKEN";

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, CsrfTokenRepository csrfTokenRepository) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // Para iniciar sesión hace falta el token CSRF y poder enviar las credenciales.
                        .requestMatchers("/api/auth/login", "/api/auth/csrf").permitAll()
                        // Respuestas de error (por ejemplo, un 404 de la API para un usuario con sesión).
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/api/**").authenticated()
                        // Archivos públicos de la interfaz (EX-19). La pantalla de ingreso debe poder
                        // cargarse sin sesión; los datos siguen detrás de /api/**. Se listan uno a uno
                        // para no abrir por accidente otros archivos que lleguen a /static.
                        .requestMatchers(HttpMethod.GET, "/", "/index.html", "/favicon.svg", "/icons.svg",
                                "/assets/**").permitAll()
                        // Cualquier otra ruta queda denegada.
                        .anyRequest().denyAll())
                // La API responde 401 (no redirige a una página de login).
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                // La interfaz lee la cookie __Host-XSRF-TOKEN y la devuelve tal cual en el encabezado X-XSRF-TOKEN.
                // Se usa el manejador "plano" porque el token nunca se incrusta en HTML, donde la
                // codificación XOR contra BREACH sí importaría.
                .csrf(csrf -> {
                    csrf.csrfTokenRepository(csrfTokenRepository);
                    csrf.csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler());
                })
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        // Al salir, el navegador borra lo que guardó de la sesión (ASVS V14.3.1).
                        .addLogoutHandler(new HeaderWriterLogoutHandler(new ClearSiteDataHeaderWriter(
                                ClearSiteDataHeaderWriter.Directive.CACHE, ClearSiteDataHeaderWriter.Directive.STORAGE)))
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)));
        return http.build();
    }

    /**
     * Cookie __Host-XSRF-TOKEN sin HttpOnly, para que la interfaz pueda leerla. Es un bean porque lo usan
     * la cadena de seguridad y el endpoint /api/auth/csrf, y deben ser el mismo.
     */
    @Bean
    CsrfTokenRepository csrfTokenRepository() {
        CookieCsrfTokenRepository repository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        repository.setCookieName(CSRF_COOKIE);
        repository.setCookieCustomizer(cookie -> cookie.secure(true).path("/"));
        return repository;
    }

    /** Hash adaptativo con prefijo ({bcrypt}), para poder cambiar de algoritmo más adelante. */
    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
}
