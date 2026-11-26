package com.capunay.almuerzoservice;

import com.capunay.almuerzoservice.dto.AlmuerzoRequest;
import com.capunay.almuerzoservice.dto.AuthResponse;
import com.capunay.almuerzoservice.dto.LoginRequest;
import com.capunay.almuerzoservice.dto.RegisterRequest;
import com.capunay.almuerzoservice.entity.Rol;
import com.capunay.almuerzoservice.entity.Usuario;
import com.capunay.almuerzoservice.repository.AlmuerzoRepository;
import com.capunay.almuerzoservice.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AlmuerzoserviceApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AlmuerzoRepository almuerzoRepository;

    @BeforeEach
    void cleanDb() {
        almuerzoRepository.deleteAll();
        usuarioRepository.deleteAll();
    }

    @Test
    void registroYLoginGeneranTokenYEncriptanPassword() throws Exception {
        RegisterRequest registerRequest = new RegisterRequest("Ana", "ana@test.com", "secreto123", Rol.USER);

        MvcResult registerResult = mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.email").value("ana@test.com"))
                .andExpect(jsonPath("$.rol").value("USER"))
                .andReturn();

        AuthResponse authResponse = objectMapper.readValue(
                registerResult.getResponse().getContentAsString(), AuthResponse.class);
        assertThat(authResponse.token()).isNotBlank();

        Usuario guardado = usuarioRepository.findByEmail("ana@test.com").orElseThrow();
        assertThat(guardado.getPassword()).isNotEqualTo("secreto123");
        assertThat(guardado.getPassword()).startsWith("$2");

        LoginRequest loginRequest = new LoginRequest("ana@test.com", "secreto123");
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void endpointsProtegidosSinTokenOTokenInvalidoResponden401() throws Exception {
        mockMvc.perform(get("/almuerzos"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/almuerzos")
                        .header("Authorization", "Bearer token.invalido.firmado"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void crudCompletoYAislamientoEntreUsuarios() throws Exception {
        String tokenUsuario1 = registrarYObtenerToken("Usuario Uno", "uno@test.com");
        String tokenUsuario2 = registrarYObtenerToken("Usuario Dos", "dos@test.com");

        // Registrar pedido como Usuario 1
        AlmuerzoRequest nuevoPedido = new AlmuerzoRequest("Carlos", "Arroz con pato", 2, new BigDecimal("18.50"), false);
        MvcResult createResult = mockMvc.perform(post("/almuerzos")
                        .header("Authorization", "Bearer " + tokenUsuario1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevoPedido)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cliente").value("Carlos"))
                .andExpect(jsonPath("$.total").value(37.00))
                .andExpect(jsonPath("$.entregado").value(false))
                .andExpect(jsonPath("$.fechaPedido").isNotEmpty())
                .andReturn();

        Long pedidoId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        // Usuario 1 lista y ve su pedido
        mockMvc.perform(get("/almuerzos")
                        .header("Authorization", "Bearer " + tokenUsuario1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        // Usuario 2 no ve pedidos de Usuario 1
        mockMvc.perform(get("/almuerzos")
                        .header("Authorization", "Bearer " + tokenUsuario2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        // Usuario 2 no puede obtener ni modificar el pedido de Usuario 1
        mockMvc.perform(get("/almuerzos/" + pedidoId)
                        .header("Authorization", "Bearer " + tokenUsuario2))
                .andExpect(status().isNotFound());

        // Usuario 1 actualiza y marca como entregado
        AlmuerzoRequest actualizarPedido = new AlmuerzoRequest("Carlos", "Seco de cabrito", 3, new BigDecimal("20.00"), true);
        mockMvc.perform(put("/almuerzos/" + pedidoId)
                        .header("Authorization", "Bearer " + tokenUsuario1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(actualizarPedido)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.plato").value("Seco de cabrito"))
                .andExpect(jsonPath("$.total").value(60.00))
                .andExpect(jsonPath("$.entregado").value(true));

        // Resumen del día para Usuario 1
        mockMvc.perform(get("/almuerzos/resumen")
                        .header("Authorization", "Bearer " + tokenUsuario1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPedidos").value(1))
                .andExpect(jsonPath("$.totalAlmuerzos").value(3))
                .andExpect(jsonPath("$.montoTotal").value(60.00));

        // Usuario 1 elimina el pedido
        mockMvc.perform(delete("/almuerzos/" + pedidoId)
                        .header("Authorization", "Bearer " + tokenUsuario1))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/almuerzos")
                        .header("Authorization", "Bearer " + tokenUsuario1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    private String registrarYObtenerToken(String nombre, String email) throws Exception {
        RegisterRequest req = new RegisterRequest(nombre, email, "clave123", Rol.USER);
        MvcResult result = mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readValue(result.getResponse().getContentAsString(), AuthResponse.class).token();
    }
}
