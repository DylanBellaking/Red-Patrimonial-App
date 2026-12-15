package cl.duoc.redpatrimonial.util;

import cl.duoc.redpatrimonial.model.MedioTraslado;

import java.util.ArrayList;
import java.util.List;

/**
 * Cálculos geográficos simples para el MVP (sin API de mapas externa):
 * distancia Haversine, tiempo estimado por medio de traslado y
 * ordenamiento de paradas por "vecino más cercano".
 */
public final class GeoUtil {
    private GeoUtil() {}

    private static final double RADIO_TIERRA_KM = 6371.0;
    /** Las calles no son línea recta: se aplica un factor de desvío. */
    public static final double FACTOR_DESVIO = 1.3;

    public static double distanciaKm(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return RADIO_TIERRA_KM * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    public static double velocidadKmH(MedioTraslado medio) {
        if (medio == null) return 4.5;
        return switch (medio) {
            case A_PIE -> 4.5;
            case TRANSPORTE -> 18.0;
            case AUTO -> 25.0;
        };
    }

    /** Minutos de traslado entre dos puntos según el medio. */
    public static int minutosTraslado(double distanciaKm, MedioTraslado medio) {
        double km = distanciaKm * FACTOR_DESVIO;
        return (int) Math.ceil(km / velocidadKmH(medio) * 60.0);
    }

    /** Punto genérico para ordenar. */
    public record Punto(Long id, double lat, double lng) {}

    /**
     * Ordena los puntos con heurística de vecino más cercano partiendo desde
     * (latInicio, lngInicio) o, si es null, desde el primer punto de la lista.
     */
    public static List<Punto> ordenarVecinoMasCercano(List<Punto> puntos, Double latInicio, Double lngInicio) {
        List<Punto> pendientes = new ArrayList<>(puntos);
        List<Punto> orden = new ArrayList<>();
        if (pendientes.isEmpty()) return orden;

        double lat, lng;
        if (latInicio == null || lngInicio == null) {
            Punto primero = pendientes.remove(0);
            orden.add(primero);
            lat = primero.lat();
            lng = primero.lng();
        } else {
            lat = latInicio;
            lng = lngInicio;
        }
        while (!pendientes.isEmpty()) {
            Punto masCercano = null;
            double min = Double.MAX_VALUE;
            for (Punto p : pendientes) {
                double d = distanciaKm(lat, lng, p.lat(), p.lng());
                if (d < min) { min = d; masCercano = p; }
            }
            pendientes.remove(masCercano);
            orden.add(masCercano);
            lat = masCercano.lat();
            lng = masCercano.lng();
        }
        return orden;
    }
}
