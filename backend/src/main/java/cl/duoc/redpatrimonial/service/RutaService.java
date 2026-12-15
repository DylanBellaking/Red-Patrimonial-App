package cl.duoc.redpatrimonial.service;

import cl.duoc.redpatrimonial.dto.RutaDtos.*;
import cl.duoc.redpatrimonial.exception.ForbiddenException;
import cl.duoc.redpatrimonial.exception.NotFoundException;
import cl.duoc.redpatrimonial.model.*;
import cl.duoc.redpatrimonial.repository.RecintoRepository;
import cl.duoc.redpatrimonial.repository.RutaRepository;
import cl.duoc.redpatrimonial.repository.UsuarioRepository;
import cl.duoc.redpatrimonial.security.AppUserDetails;
import cl.duoc.redpatrimonial.util.GeoUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/** CU-12 Trazar ruta, CU-13 Rutas sugeridas, CU-34 Rutas oficiales. */
@Service
@RequiredArgsConstructor
public class RutaService {

    /** Minutos sugeridos de permanencia en cada parada. */
    public static final int MINUTOS_POR_PARADA = 20;

    private final RutaRepository rutaRepository;
    private final RecintoRepository recintoRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public List<RutaResponse> oficiales(boolean incluirNoPublicadas) {
        List<Ruta> rutas = incluirNoPublicadas
                ? rutaRepository.findByOficialTrueOrderByNombreAsc()
                : rutaRepository.findByOficialTrueAndPublicadaTrueOrderByNombreAsc();
        return rutas.stream().map(this::aResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<RutaResponse> misRutas(Long usuarioId) {
        return rutaRepository.findByCreadorIdOrderByCreadoEnDesc(usuarioId).stream()
                .filter(r -> !r.isOficial()).map(this::aResponse).toList();
    }

    @Transactional(readOnly = true)
    public RutaResponse obtener(Long id) {
        return aResponse(buscar(id));
    }

    /** Calcula orden, tiempos y advertencias sin guardar. */
    @Transactional(readOnly = true)
    public RutaResponse calcular(CalculoRutaRequest req) {
        List<Recinto> recintos = ordenar(cargarRecintos(req.recintoIds()), req.optimizar(),
                req.latInicio(), req.lngInicio());
        return construir(null, "Ruta personalizada", null, false, false, req.medio(), recintos);
    }

    @Transactional
    public RutaResponse crear(AppUserDetails user, RutaRequest req) {
        List<Recinto> recintos = ordenar(cargarRecintos(req.recintoIds()), req.optimizar(), null, null);
        Ruta ruta = new Ruta();
        ruta.setOficial(user.getRol() == Rol.ADMIN);
        ruta.setCreador(usuarioRepository.getReferenceById(user.getId()));
        aplicar(ruta, req, recintos);
        return aResponse(rutaRepository.save(ruta));
    }

    @Transactional
    public RutaResponse actualizar(AppUserDetails user, Long id, RutaRequest req) {
        Ruta ruta = buscar(id);
        verificarDueno(user, ruta);
        List<Recinto> recintos = ordenar(cargarRecintos(req.recintoIds()), req.optimizar(), null, null);
        ruta.getParadas().clear();
        aplicar(ruta, req, recintos);
        return aResponse(ruta);
    }

    @Transactional
    public void eliminar(AppUserDetails user, Long id) {
        Ruta ruta = buscar(id);
        verificarDueno(user, ruta);
        rutaRepository.delete(ruta);
    }

    // ---------------- helpers ----------------

    private void aplicar(Ruta ruta, RutaRequest req, List<Recinto> recintos) {
        ruta.setNombre(req.nombre().trim());
        ruta.setDescripcion(req.descripcion());
        ruta.setMedio(req.medio() != null ? req.medio() : MedioTraslado.A_PIE);
        if (req.publicada() != null) ruta.setPublicada(req.publicada());
        recintos.forEach(ruta::agregarParada);
        RutaResponse calc = construir(null, ruta.getNombre(), null, false, false, ruta.getMedio(), recintos);
        ruta.setDuracionEstimadaMin(calc.duracionEstimadaMin());
        ruta.setDistanciaKm(calc.distanciaKm());
    }

    private void verificarDueno(AppUserDetails user, Ruta ruta) {
        if (user.getRol() == Rol.ADMIN) return;
        if (ruta.getCreador() != null && ruta.getCreador().getId().equals(user.getId()) && !ruta.isOficial()) return;
        throw new ForbiddenException("No puede modificar esta ruta");
    }

    private Ruta buscar(Long id) {
        return rutaRepository.findById(id).orElseThrow(() -> new NotFoundException("Ruta no encontrada"));
    }

    private List<Recinto> cargarRecintos(List<Long> ids) {
        Map<Long, Recinto> porId = new HashMap<>();
        recintoRepository.findAllById(ids).forEach(r -> porId.put(r.getId(), r));
        List<Recinto> resultado = new ArrayList<>();
        for (Long id : new LinkedHashSet<>(ids)) {
            Recinto r = porId.get(id);
            if (r == null) throw new NotFoundException("Recinto " + id + " no encontrado");
            resultado.add(r);
        }
        return resultado;
    }

    private List<Recinto> ordenar(List<Recinto> recintos, boolean optimizar, Double lat, Double lng) {
        if (!optimizar || recintos.size() < 2) return recintos;
        Map<Long, Recinto> porId = new HashMap<>();
        recintos.forEach(r -> porId.put(r.getId(), r));
        List<GeoUtil.Punto> puntos = recintos.stream()
                .map(r -> new GeoUtil.Punto(r.getId(), r.getLatitud(), r.getLongitud())).toList();
        return GeoUtil.ordenarVecinoMasCercano(puntos, lat, lng).stream()
                .map(p -> porId.get(p.id())).toList();
    }

    private RutaResponse aResponse(Ruta r) {
        List<Recinto> recintos = r.getParadas().stream().map(ParadaRuta::getRecinto).toList();
        return construir(r.getId(), r.getNombre(), r.getDescripcion(), r.isOficial(), r.isPublicada(),
                r.getMedio(), recintos);
    }

    /** Arma la respuesta calculando tramos, total y advertencias. */
    RutaResponse construir(Long id, String nombre, String descripcion, boolean oficial, boolean publicada,
                           MedioTraslado medio, List<Recinto> recintos) {
        MedioTraslado m = medio != null ? medio : MedioTraslado.A_PIE;
        List<ParadaResponse> paradas = new ArrayList<>();
        List<String> advertencias = new ArrayList<>();
        double distanciaTotal = 0;
        int minutosTotal = 0;
        Recinto anterior = null;
        int orden = 1;
        for (Recinto r : recintos) {
            int minutos = 0;
            if (anterior != null) {
                double d = GeoUtil.distanciaKm(anterior.getLatitud(), anterior.getLongitud(),
                        r.getLatitud(), r.getLongitud());
                distanciaTotal += d * GeoUtil.FACTOR_DESVIO;
                minutos = GeoUtil.minutosTraslado(d, m);
            }
            minutosTotal += minutos + MINUTOS_POR_PARADA;
            paradas.add(new ParadaResponse(orden++, r.getId(), r.getNombre(), r.getLatitud(),
                    r.getLongitud(), r.getEstado(), minutos));
            if (r.getEstado() == EstadoRecinto.CERRADO) {
                advertencias.add(r.getNombre() + " se encuentra cerrado actualmente");
            }
            if (!r.isActivo()) {
                advertencias.add(r.getNombre() + " está desactivado en la red");
            }
            anterior = r;
        }
        return new RutaResponse(id, nombre, descripcion, oficial, publicada, m, minutosTotal,
                Math.round(distanciaTotal * 100.0) / 100.0, paradas, advertencias);
    }
}
