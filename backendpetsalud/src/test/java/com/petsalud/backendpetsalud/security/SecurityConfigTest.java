package com.petsalud.backendpetsalud.security;

import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void protectedEndpointReturnsUnauthorizedWithoutBrowserBasicChallenge() throws Exception {
        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist("WWW-Authenticate"));
    }

    @Test
    void userRegistrationIsPublic() throws Exception {
        mockMvc.perform(post("/api/usuarios/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "registro-prueba@petsalud.cl",
                                  "password": "Prueba123!",
                                  "nombre": "Prueba",
                                  "apellido": "Usuario"
                                }
                                """))
                .andExpect(status().isOk());
    }

    @Test
    void newlyRegisteredUserCanAuthenticateAndCreatePetWithHttpBasic() throws Exception {
        String email = "basic-" + UUID.randomUUID() + "@petsalud.cl";
        String password = "Prueba123!";

        mockMvc.perform(post("/api/usuarios/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "%s",
                                  "password": "%s",
                                  "nombre": "Prueba",
                                  "apellido": "Usuario"
                                }
                                """.formatted(email, password)))
                .andExpect(status().isOk());

        MvcResult userList = mockMvc.perform(get("/api/usuarios")
                        .with(httpBasic(email, password)))
                .andExpect(status().isOk())
                .andReturn();

        Long ownerId = usuarioRepository.findByEmail(email).orElseThrow().getId();
        Cookie csrfCookie = userList.getResponse().getCookie("XSRF-TOKEN");
        assertNotNull(csrfCookie);
        String petJson = """
                {
                  "nombre": "Luna",
                  "especie": "Gato",
                  "raza": "Mestiza",
                  "fechaNacimiento": "2022-05-10",
                  "sexo": "Hembra"
                }
                """;

        mockMvc.perform(post("/api/mascotas/propietario/{propietarioId}", ownerId)
                        .with(httpBasic(email, password))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(petJson))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/mascotas/propietario/{propietarioId}", ownerId)
                        .with(httpBasic(email, password))
                        .cookie(csrfCookie)
                        .header("X-XSRF-TOKEN", csrfCookie.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(petJson))
                .andExpect(status().isOk());
    }
}
