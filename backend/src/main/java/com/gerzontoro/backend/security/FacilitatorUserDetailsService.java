package com.gerzontoro.backend.security;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/** Busca al facilitador en la tabla {@code facilitator} (EX-17). */
@Service
class FacilitatorUserDetailsService implements UserDetailsService {

    private final JdbcTemplate jdbc;

    FacilitatorUserDetailsService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        List<UserDetails> found = jdbc.query(
                "select username, password_hash from facilitator where username = ?",
                (rs, row) -> User.withUsername(rs.getString("username"))
                        .password(rs.getString("password_hash"))
                        .roles("FACILITATOR")
                        .build(),
                username);
        if (found.isEmpty()) {
            // Spring lo convierte en el mismo error que una clave incorrecta.
            throw new UsernameNotFoundException("Facilitador no encontrado");
        }
        return found.get(0);
    }
}
