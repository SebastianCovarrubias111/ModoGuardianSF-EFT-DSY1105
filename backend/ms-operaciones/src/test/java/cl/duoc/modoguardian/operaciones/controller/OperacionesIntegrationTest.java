package cl.duoc.modoguardian.operaciones.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** CRUD completo contra la base de datos (H2 modo MySQL) con tokens firmados igual que ms-usuarios. */
@SpringBootTest
@AutoConfigureMockMvc
class OperacionesIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    private String token(String email, String rol) {
        var key = Keys.hmacShaKeyFor("clave-de-pruebas-unitarias-con-mas-de-32-caracteres".getBytes(StandardCharsets.UTF_8));
        return "Bearer " + Jwts.builder().subject(email).claim("rol", rol)
                .expiration(new Date(System.currentTimeMillis() + 60_000)).signWith(key).compact();
    }

    private long id(String json) throws Exception {
        return mapper.readTree(json).get("id").asLong();
    }

    @Test
    void crudCompletoConPrivilegiosPorRol() throws Exception {
        String sup = token("sup@mg.cl", "SUPERVISOR");
        String op = token("op@mg.cl", "OPERADOR");
        String admin = token("admin@mg.cl", "ADMIN");
        String cli = token("cliente@mg.cl", "CLIENTE");

        mvc.perform(get("/api/clientes")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/clientes").header("Authorization", sup).contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"X\",\"rut\":\"abc\",\"email\":\"no\",\"direccion\":\"\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos.rut").exists());

        long clienteId = id(mvc.perform(post("/api/clientes").header("Authorization", sup).contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Cliente Uno\",\"rut\":\"12345678-9\",\"email\":\"cliente@mg.cl\",\"direccion\":\"Av. Uno 100\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());

        mvc.perform(post("/api/clientes").header("Authorization", op).contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Otro\",\"rut\":\"22222222-2\",\"email\":\"o@mg.cl\",\"direccion\":\"Av\"}"))
                .andExpect(status().isForbidden());

        mvc.perform(put("/api/clientes/" + clienteId).header("Authorization", sup).contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Cliente Uno SpA\",\"rut\":\"12345678-9\",\"email\":\"cliente@mg.cl\",\"direccion\":\"Av. Uno 200\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.direccion").value("Av. Uno 200"));

        long pedidoId = id(mvc.perform(post("/api/pedidos").header("Authorization", sup).contentType(MediaType.APPLICATION_JSON)
                .content("{\"clienteId\":" + clienteId + ",\"descripcion\":\"Notebook\",\"monto\":450000}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andReturn().getResponse().getContentAsString());

        mvc.perform(get("/api/pedidos/mios").header("Authorization", cli))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(pedidoId));
        mvc.perform(get("/api/pedidos").header("Authorization", cli)).andExpect(status().isForbidden());

        mvc.perform(patch("/api/pedidos/" + pedidoId + "/estado").header("Authorization", op).contentType(MediaType.APPLICATION_JSON)
                .content("{\"estado\":\"EN_RUTA\"}")).andExpect(status().isOk());

        long entregaId = id(mvc.perform(post("/api/entregas").header("Authorization", op).contentType(MediaType.APPLICATION_JSON)
                .content("{\"pedidoId\":" + pedidoId + ",\"exitosa\":true,\"latitud\":-33.44,\"longitud\":-70.65,\"fotoBase64\":\"aGVsbG8=\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.operadorEmail").value("op@mg.cl"))
                .andReturn().getResponse().getContentAsString());

        mvc.perform(get("/api/pedidos/" + pedidoId).header("Authorization", op)).andExpect(jsonPath("$.estado").value("ENTREGADO"));
        mvc.perform(get("/api/resumen").header("Authorization", sup))
                .andExpect(jsonPath("$.entregados").value(1)).andExpect(jsonPath("$.clientes").value(1));

        mvc.perform(delete("/api/entregas/" + entregaId).header("Authorization", sup)).andExpect(status().isForbidden());
        mvc.perform(delete("/api/entregas/" + entregaId).header("Authorization", admin)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/clientes/" + clienteId).header("Authorization", admin)).andExpect(status().isConflict());
        mvc.perform(delete("/api/pedidos/" + pedidoId).header("Authorization", admin)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/clientes/" + clienteId).header("Authorization", admin)).andExpect(status().isNoContent());
        mvc.perform(get("/api/clientes/" + clienteId).header("Authorization", admin)).andExpect(status().isNotFound());
    }
}
