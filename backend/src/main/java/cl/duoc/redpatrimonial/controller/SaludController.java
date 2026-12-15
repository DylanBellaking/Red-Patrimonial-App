package cl.duoc.redpatrimonial.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/** Prueba rápida para la demo: http://localhost:8080/api/salud (público). */
@RestController
public class SaludController {

    private final DataSource dataSource;

    public SaludController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/api/salud")
    public Map<String, Object> salud() {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("estado", "OK");
        try (Connection c = dataSource.getConnection()) {
            r.put("baseDeDatos", c.getMetaData().getDatabaseProductName());
            r.put("url", c.getMetaData().getURL());
        } catch (Exception e) {
            r.put("estado", "SIN_BASE_DE_DATOS");
            r.put("error", e.getMessage());
        }
        r.put("hora", LocalDateTime.now());
        return r;
    }
}
