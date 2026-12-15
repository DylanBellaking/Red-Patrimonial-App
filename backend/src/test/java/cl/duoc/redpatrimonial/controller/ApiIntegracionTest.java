package cl.duoc.redpatrimonial.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de integración de los controladores con MockMvc.
 * Levantan la aplicación completa con H2 en memoria y los datos del DataSeeder.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegracionTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private String token(String email) throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"Demo1234\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        return json.readTree(body).get("token").asText();
    }

    private long idCatedral() throws Exception {
        String body = mvc.perform(get("/api/recintos").param("q", "Catedral"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        return json.readTree(body).get(0).get("id").asLong();
    }

    @Test
    void saludRespondeSinToken() throws Exception {
        mvc.perform(get("/api/salud")).andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("OK"));
    }

    @Test
    void loginCorrectoEntregaTokenYUsuario() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"encargado@demo.cl\",\"password\":\"Demo1234\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.usuario.rol").value("ENCARGADO"));
    }

    @Test
    void loginConClaveIncorrectaDa401() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"turista@demo.cl\",\"password\":\"otra\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void refreshRenuevaElToken() throws Exception {
        mvc.perform(post("/api/auth/refresh").header("Authorization", "Bearer " + token("docente@demo.cl")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.usuario.email").value("docente@demo.cl"));
    }

    @Test
    void recintosSonPublicosYPaginados() throws Exception {
        mvc.perform(get("/api/recintos")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(12)));
        mvc.perform(get("/api/recintos/pagina").param("page", "0").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(5))
                .andExpect(jsonPath("$.totalElements").value(org.hamcrest.Matchers.greaterThanOrEqualTo(12)));
    }

    @Test
    void soloElAdminCreaRecintos() throws Exception {
        String recinto = """
                {"nombre":"Templo de prueba MockMvc","tipo":"TEMPLO","direccion":"Calle 1",
                 "comuna":"Santiago","latitud":-33.44,"longitud":-70.65,"estado":"ABIERTO",
                 "horarioRegular":"Lun a Vie 10:00 - 18:00","imagenes":[]}""";
        mvc.perform(post("/api/recintos").contentType(MediaType.APPLICATION_JSON).content(recinto))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/recintos").header("Authorization", "Bearer " + token("turista@demo.cl"))
                        .contentType(MediaType.APPLICATION_JSON).content(recinto))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/recintos").header("Authorization", "Bearer " + token("admin@demo.cl"))
                        .contentType(MediaType.APPLICATION_JSON).content(recinto))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("Templo de prueba MockMvc"));
    }

    @Test
    void eventoNuevoNotificaAQuienTieneElRecintoEnFavoritos() throws Exception {
        String fecha = LocalDateTime.now().plusDays(3).withNano(0).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        mvc.perform(post("/api/eventos").header("Authorization", "Bearer " + token("encargado@demo.cl"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Vísperas de prueba\",\"tipo\":\"LITURGIA\",\"fechaHora\":\"" + fecha + "\"}"))
                .andExpect(status().isCreated());

        String body = mvc.perform(get("/api/notificaciones").header("Authorization", "Bearer " + token("turista@demo.cl")))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        JsonNode lista = json.readTree(body);
        boolean llego = false;
        for (JsonNode n : lista) llego |= n.get("mensaje").asText().contains("Vísperas de prueba");
        assertThat(llego).isTrue();
    }

    @Test
    void notificacionesRequierenToken() throws Exception {
        mvc.perform(get("/api/notificaciones")).andExpect(status().isUnauthorized());
    }

    @Test
    void favoritosSeGuardanEnLaCuenta() throws Exception {
        String t = token("docente@demo.cl");
        mvc.perform(post("/api/favoritos").header("Authorization", "Bearer " + t)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\":\"RUTA\",\"refId\":1,\"titulo\":\"Ruta Fundacional\"}"))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/favoritos").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.tipo=='RUTA' && @.refId==1)]").exists());
        mvc.perform(delete("/api/favoritos/RUTA/1").header("Authorization", "Bearer " + t))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/favoritos").header("Authorization", "Bearer " + t))
                .andExpect(jsonPath("$[?(@.tipo=='RUTA')]").doesNotExist());
    }

    @Test
    void encargadoSubeFotoYQuedaPublicada() throws Exception {
        long id = idCatedral();
        MockMultipartFile foto = new MockMultipartFile("archivo", "foto.jpg", "image/jpeg", new byte[]{1, 2, 3, 4});
        String body = mvc.perform(multipart("/api/recintos/" + id + "/imagenes").file(foto)
                        .header("Authorization", "Bearer " + token("encargado@demo.cl")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        JsonNode imagenes = json.readTree(body).get("imagenes");
        String url = imagenes.get(imagenes.size() - 1).asText();
        assertThat(url).contains("/uploads/recintos/");
        mvc.perform(get(url.substring(url.indexOf("/uploads/")))).andExpect(status().isOk());
    }

    @Test
    void turistaNoPuedeSubirFotos() throws Exception {
        MockMultipartFile foto = new MockMultipartFile("archivo", "foto.jpg", "image/jpeg", new byte[]{1});
        mvc.perform(multipart("/api/recintos/" + idCatedral() + "/imagenes").file(foto)
                        .header("Authorization", "Bearer " + token("turista@demo.cl")))
                .andExpect(status().isForbidden());
    }
}
