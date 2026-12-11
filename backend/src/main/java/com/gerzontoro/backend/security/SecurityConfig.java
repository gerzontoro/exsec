package com.gerzontoro.backend.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

/**
 * Reglas de acceso (EX-20). Todo se deniega salvo lo que se permite aquí de forma explícita.
 * Amenazas que responde: A1, A2, A3 y A13 de docs/modelo-amenazas.md.
 */
@Configuration
class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, CsrfTokenRepository csrfTokenRepository) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // Para iniciar sesión hace falta el token CSRF y poder enviar las credenciales.
                        .requestMatchers("/api/auth/login", "/api/auth/csrf").permitAll()
                        // Respuestas de error (por ejemplo, un 404 de la API para un usuario con sesión).
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/api/**").authenticated()
                        // Cualquier otra ruta queda denegada. EX-19 abrirá los archivos de la interfaz.
                        .anyRequest().denyAll())
                // La API responde 401 (no redirige a una página de login).
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                // La interfaz lee la cookie XSRF-TOKEN y la devuelve tal cual en el encabezado X-XSRF-TOKEN.
                // Se usa el manejador "plano" porque el token nunca se incrusta en HTML, donde la
                // codificación XOR contra BREACH sí importaría. csrf.spa() no bastó: la prueba
                // csrfCookieFlowWorksAsTheBrowserUsesIt recibió 403 con la cookie y el encabezado correctos.
                .csrf(csrf -> {
                    csrf.csrfTokenRepository(csrfTokenRepository);
                    csrf.csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler() {
                        @Override
                        public String resolveCsrfTokenValue(jakarta.servlet.http.HttpServletRequest request,
                                                            org.springframework.security.web.csrf.CsrfToken token) {
                            String resolved = super.resolveCsrfTokenValue(request, token);
                            System.out.println("DIAG3 tokenClass=" + token.getClass().getName() + " tokenHeaderName="
                                    + token.getHeaderName() + " xsrfHeader=" + request.getHeader("X-XSRF-TOKEN")
                                    + " cookies=" + java.util.Arrays.toString(request.getCookies() == null ? new jakarta.servlet.http.Cookie[0] : request.getCookies()).length()
                                    + " method=" + request.getMethod() + " uri=" + request.getRequestURI());
                            System.out.println("DIAG2 handler=" + getClass().getName() + " header="
                                    + request.getHeader(token.getHeaderName()) + " resolved=" + resolved
                                    + " expected=" + token.getToken());
                            return resolved;
                        }
                    });
                })
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)));
        return http.build();
    }

    /**
     * Cookie XSRF-TOKEN sin HttpOnly, para que la interfaz pueda leerla. Es un bean porque lo usan
     * la cadena de seguridad y el endpoint /api/auth/csrf, y deben ser el mismo.
     */
    @Bean
    CsrfTokenRepository csrfTokenRepository() {
        return CookieCsrfTokenRepository.withHttpOnlyFalse();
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
