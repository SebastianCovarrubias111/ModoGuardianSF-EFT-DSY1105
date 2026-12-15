package cl.duoc.modoguardian.usuarios.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Prueba de integración: Spring + JPA (H2 en modo MySQL) + Security + JWT de punta a punta. */
@SpringBootTest
@AutoConfigureMockMvc
class AuthFlowIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    private String login(String email, String pass) throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + pass + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return mapper.readTree(body).get("token").asText();
    }

    @Test
    void flujoCompletoRegistroLoginPerfilRecuperacionYRoles() throws Exception {
        // Validación de formulario en backend
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"A\",\"email\":\"malo\",\"password\":\"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.email").exists())
                .andExpect(jsonPath("$.campos.password").exists());

        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Cliente Test\",\"email\":\"cliente@test.cl\",\"password\":\"Clave123\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usuario.rol").value("CLIENTE"));

        String tokenCliente = login("cliente@test.cl", "Clave123");

        mvc.perform(get("/api/usuarios/me").header("Authorization", "Bearer " + tokenCliente))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value("cliente@test.cl"));

        mvc.perform(put("/api/usuarios/me").header("Authorization", "Bearer " + tokenCliente)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Cliente Editado\",\"telefono\":\"912345678\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nombre").value("Cliente Editado"));

        // CLIENTE no puede listar usuarios (privilegios diferenciados)
        mvc.perform(get("/api/usuarios").header("Authorization", "Bearer " + tokenCliente))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/usuarios")).andExpect(status().isUnauthorized());

        // ADMIN sí puede y cambia el rol
        String tokenAdmin = login("admin@modoguardian.cl", "Admin2026!");
        String lista = mvc.perform(get("/api/usuarios").header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        long idCliente = 0;
        for (JsonNode n : mapper.readTree(lista)) if (n.get("email").asText().equals("cliente@test.cl")) idCliente = n.get("id").asLong();

        mvc.perform(put("/api/usuarios/" + idCliente + "/rol").header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"rol\":\"SUPERVISOR\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.rol").value("SUPERVISOR"));

        // Recuperación de contraseña
        String rec = mvc.perform(post("/api/auth/recuperar").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"cliente@test.cl\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String codigo = mapper.readTree(rec).get("codigo").asText();
        mvc.perform(post("/api/auth/restablecer").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"cliente@test.cl\",\"codigo\":\"" + codigo + "\",\"passwordNueva\":\"Nueva1234\"}"))
                .andExpect(status().isOk());
        login("cliente@test.cl", "Nueva1234");

        mvc.perform(delete("/api/usuarios/" + idCliente).header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/usuarios/" + idCliente).header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isNotFound());
    }
}
