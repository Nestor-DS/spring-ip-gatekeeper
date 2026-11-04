package com.ndsp.groogy;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class GroogyApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	@DisplayName("1. Bloquea con HTTP 403 cuando la IP no es reconocida ni envia JWT de login")
	void shouldBlockRequestFromNonWhitelistedIpWithoutLogin() throws Exception {
		mockMvc.perform(get("/api/greeting")
						.header("X-Forwarded-For", "203.0.113.99"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.error").value("IP_NOT_ALLOWED"));
	}

	@Test
	@DisplayName("2. Bloquea acceso a /admin o /api/admin/** si la IP no es de Admin")
	void shouldBlockNonAdminIpFromAdminSection() throws Exception {
		mockMvc.perform(get("/api/admin/overview")
						.header("X-Forwarded-For", "192.168.1.100")) // Está en whitelist de USER pero NO de ADMIN
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.error").value("ADMIN_IP_FORBIDDEN"));
	}

	@Test
	@DisplayName("3. Opcion A: IP no reconocida pide acceso -> Admin aprueba -> entra directo")
	void shouldAllowAccessAfterAdminGrantsTemporaryPermission() throws Exception {
		String testIp = "10.0.0.77";

		// A. Al inicio está bloqueada
		mockMvc.perform(get("/api/greeting?text=Laura")
						.header("X-Forwarded-For", testIp))
				.andExpect(status().isForbidden());

		// B. Solicita acceso al admin
		String requestBody = "{\"requestedBy\":\"Laura\",\"justification\":\"Acceso temporal para pruebas\"}";
		MvcResult reqResult = mockMvc.perform(post("/api/public/access-request")
						.header("X-Forwarded-For", testIp)
						.contentType(MediaType.APPLICATION_JSON)
						.content(requestBody))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.requestId").isNotEmpty())
				.andReturn();

		JsonNode reqJson = objectMapper.readTree(reqResult.getResponse().getContentAsString());
		String requestId = reqJson.get("requestId").asText();

		// C. Intento duplicado antes de 5 min -> HTTP 429 Cooldown
		mockMvc.perform(post("/api/public/access-request")
						.header("X-Forwarded-For", testIp)
						.contentType(MediaType.APPLICATION_JSON)
						.content(requestBody))
				.andExpect(status().isTooManyRequests())
				.andExpect(jsonPath("$.error").value("COOLDOWN_ACTIVE"));

		// D. Admin (127.0.0.1) aprueba con 60 minutos de acceso
		mockMvc.perform(post("/api/admin/requests/" + requestId + "/approve?durationMinutes=60")
						.header("X-Forwarded-For", "127.0.0.1"))
				.andExpect(status().isOk());

		// E. Ahora Laura puede ingresar directamente sin login y obtener "Hola Laura"
		mockMvc.perform(get("/api/greeting?text=Laura")
						.header("X-Forwarded-For", testIp))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.greeting").value("Hola Laura"))
				.andExpect(jsonPath("$.role").value("USER"));
	}

	@Test
	@DisplayName("4. Opcion B: IP no reconocida entra por Login con credenciales validas")
	void shouldAllowAccessFromUnrecognizedIpIfLoggedInWithJwt() throws Exception {
		String unknownIp = "200.50.60.70";

		// A. Sin login -> Bloqueado
		mockMvc.perform(get("/api/greeting?text=Prueba")
						.header("X-Forwarded-For", unknownIp))
				.andExpect(status().isForbidden());

		// B. Inicia sesion en /api/auth/login
		String loginBody = "{\"username\":\"developer\",\"password\":\"dev123\"}";
		MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
						.header("X-Forwarded-For", unknownIp)
						.contentType(MediaType.APPLICATION_JSON)
						.content(loginBody))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").isNotEmpty())
				.andReturn();

		JsonNode loginJson = objectMapper.readTree(loginResult.getResponse().getContentAsString());
		String token = loginJson.get("token").asText();

		// C. Con el Bearer Token obtenido -> Acceso permitido a la pantalla de usuario
		mockMvc.perform(get("/api/greeting?text=Mario")
						.header("X-Forwarded-For", unknownIp)
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.greeting").value("Hola Mario"))
				.andExpect(jsonPath("$.authenticatedUser").value("developer"));
	}
}
