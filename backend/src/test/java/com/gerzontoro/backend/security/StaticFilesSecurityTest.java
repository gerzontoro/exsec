package com.gerzontoro.backend.security;

import com.gerzontoro.backend.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * EX-19: la interfaz se sirve desde el mismo servidor, pero solo los archivos de la lista blanca
 * son públicos. Los archivos de prueba están en src/test/resources/static (no entran al jar).
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class StaticFilesSecurityTest {

    @Autowired
    WebApplicationContext context;

    MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void loginPageCanLoadWithoutASession() throws Exception {
        mvc.perform(get("/index.html")).andExpect(status().isOk());
    }

    @Test
    void rootGoesToTheIndexPageWithoutASession() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk()).andExpect(forwardedUrl("index.html"));
    }

    @Test
    void compiledAssetsAreAvailableWithoutASession() throws Exception {
        mvc.perform(get("/assets/prueba.js")).andExpect(status().isOk());
    }

    @Test
    void aStaticFileOutsideTheAllowListStaysDenied() throws Exception {
        mvc.perform(get("/privado.txt")).andExpect(status().isUnauthorized());
    }

    @Test
    void theApiStillRequiresASession() throws Exception {
        mvc.perform(get("/api/exercises/1/state")).andExpect(status().isUnauthorized());
    }

    @Test
    void publicFilesAcceptOnlyGet() throws Exception {
        // Sin token CSRF y sin sesión: no hay forma de escribir en una ruta pública.
        mvc.perform(post("/index.html")).andExpect(status().isForbidden());
    }
}
