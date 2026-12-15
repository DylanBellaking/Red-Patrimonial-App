package cl.duoc.redpatrimonial.service;

import cl.duoc.redpatrimonial.dto.RecintoDtos.*;
import cl.duoc.redpatrimonial.exception.BusinessException;
import cl.duoc.redpatrimonial.exception.ForbiddenException;
import cl.duoc.redpatrimonial.exception.NotFoundException;
import cl.duoc.redpatrimonial.model.*;
import cl.duoc.redpatrimonial.repository.BloqueHorarioRepository;
import cl.duoc.redpatrimonial.repository.RecintoRepository;
import cl.duoc.redpatrimonial.security.AppUserDetails;
import cl.duoc.redpatrimonial.util.GeoUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** CU-05 a CU-10, CU-21 a CU-23, CU-32. */
@Service
@RequiredArgsConstructor
public class RecintoService {

    private final RecintoRepository recintoRepository;
    private final BloqueHorarioRepository bloqueRepository;
    private final NotificacionService notificacionService;

    @Transactional(readOnly = true)
    public List<RecintoResponse> buscar(String q, TipoRecinto tipo, EstadoRecinto estado) {
        String texto = (q == null || q.isBlank()) ? null : q.trim();
        return recintoRepository.buscar(texto, tipo, estado).stream()
                .map(RecintoResponse::from).toList();
    }

    /** CU-06: recintos dentro de un radio, ordenados por distancia. */
    @Transactional(readOnly = true)
    public List<RecintoResponse> cercanos(double lat, double lng, double radioKm) {
        return recintoRepository.findByActivoTrueOrderByNombreAsc().stream()
                .map(r -> RecintoResponse.from(r,
                        Math.round(GeoUtil.distanciaKm(lat, lng, r.getLatitud(), r.getLongitud()) * 100.0) / 100.0))
                .filter(r -> r.distanciaKm() <= radioKm)
                .sorted(Comparator.comparing(RecintoResponse::distanciaKm))
                .toList();
    }

    @Transactional(readOnly = true)
    public RecintoResponse obtener(Long id) {
        return RecintoResponse.from(buscarEntidad(id));
    }

    @Transactional
    public RecintoResponse crear(RecintoRequest req) {
        Recinto r = new Recinto();
        aplicar(r, req);
        return RecintoResponse.from(recintoRepository.save(r));
    }

    /** CU-21 (Encargado de su recinto) y CU-32 (Admin). */
    @Transactional
    public RecintoResponse actualizar(AppUserDetails user, Long id, RecintoRequest req) {
        verificarPermiso(user, id);
        Recinto r = buscarEntidad(id);
        aplicar(r, req);
        return RecintoResponse.from(r);
    }

    /** CU-09 / CU-21: agrega una foto subida desde el teléfono a la galería del recinto. */
    @Transactional
    public RecintoResponse agregarImagen(AppUserDetails user, Long id, String url) {
        verificarPermiso(user, id);
        Recinto r = buscarEntidad(id);
        r.getImagenes().add(url);
        r.setActualizadoEn(LocalDateTime.now());
        return RecintoResponse.from(r);
    }

    /** Listado paginado (para catálogos grandes): /api/recintos/pagina?page=0&size=10 */
    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<RecintoResponse> pagina(org.springframework.data.domain.Pageable pageable) {
        return recintoRepository.findByActivoTrue(pageable).map(RecintoResponse::from);
    }

    /** CU-22: cambio de estado en tiempo real. */
    @Transactional
    public RecintoResponse cambiarEstado(AppUserDetails user, Long id, EstadoRecinto estado) {
        verificarPermiso(user, id);
        Recinto r = buscarEntidad(id);
        r.setEstado(estado);
        r.setActualizadoEn(LocalDateTime.now());
        return RecintoResponse.from(r);
    }

    @Transactional
    public RecintoResponse cambiarActivo(Long id, boolean activo) {
        Recinto r = buscarEntidad(id);
        r.setActivo(activo);
        r.setActualizadoEn(LocalDateTime.now());
        return RecintoResponse.from(r);
    }

    // ---------- Bloques de apertura especial (CU-10, CU-23) ----------

    @Transactional(readOnly = true)
    public List<BloqueResponse> bloques(Long recintoId) {
        return bloqueRepository
                .findByRecintoIdAndFechaGreaterThanEqualOrderByFechaAscHoraInicioAsc(recintoId, LocalDate.now())
                .stream().map(BloqueResponse::from).toList();
    }

    @Transactional
    public BloqueResponse crearBloque(AppUserDetails user, Long recintoId, BloqueRequest req) {
        verificarPermiso(user, recintoId);
        if (!req.horaFin().isAfter(req.horaInicio())) {
            throw new BusinessException("La hora de término debe ser posterior a la de inicio");
        }
        boolean superpuesto = bloqueRepository.findByRecintoIdAndFecha(recintoId, req.fecha()).stream()
                .anyMatch(b -> req.horaInicio().isBefore(b.getHoraFin()) && b.getHoraInicio().isBefore(req.horaFin()));
        if (superpuesto) {
            throw new BusinessException("El bloque se superpone con otro bloque existente");
        }
        BloqueHorario b = BloqueHorario.builder()
                .recinto(buscarEntidad(recintoId))
                .fecha(req.fecha())
                .horaInicio(req.horaInicio())
                .horaFin(req.horaFin())
                .observacion(req.observacion())
                .build();
        BloqueHorario guardado = bloqueRepository.save(b);
        // CU-15: avisa a quienes tienen el recinto en favoritos
        notificacionService.notificarInteresados(guardado.getRecinto(),
                "Apertura especial: " + guardado.getRecinto().getNombre(),
                guardado.getFecha() + " de " + guardado.getHoraInicio() + " a " + guardado.getHoraFin()
                        + (guardado.getObservacion() != null ? " · " + guardado.getObservacion() : ""));
        return BloqueResponse.from(guardado);
    }

    @Transactional
    public void eliminarBloque(AppUserDetails user, Long recintoId, Long bloqueId) {
        verificarPermiso(user, recintoId);
        BloqueHorario b = bloqueRepository.findById(bloqueId)
                .filter(x -> x.getRecinto().getId().equals(recintoId))
                .orElseThrow(() -> new NotFoundException("Bloque no encontrado"));
        bloqueRepository.delete(b);
    }

    // ---------- Helpers ----------

    public Recinto buscarEntidad(Long id) {
        return recintoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Recinto " + id + " no encontrado"));
    }

    /** El Admin puede todo; el Encargado solo su propio recinto. */
    public static void verificarPermiso(AppUserDetails user, Long recintoId) {
        if (user.getRol() == Rol.ADMIN) return;
        if (user.getRol() == Rol.ENCARGADO && recintoId.equals(user.getRecintoId())) return;
        throw new ForbiddenException("No tiene permisos sobre este recinto");
    }

    private void aplicar(Recinto r, RecintoRequest req) {
        r.setNombre(req.nombre().trim());
        r.setTipo(req.tipo());
        r.setDireccion(req.direccion());
        r.setComuna(req.comuna());
        r.setLatitud(req.latitud());
        r.setLongitud(req.longitud());
        r.setDescripcionHistorica(req.descripcionHistorica());
        r.setHorarioRegular(req.horarioRegular());
        if (req.imagenes() != null) r.setImagenes(new ArrayList<>(req.imagenes()));
        r.setActualizadoEn(LocalDateTime.now());
    }
}
