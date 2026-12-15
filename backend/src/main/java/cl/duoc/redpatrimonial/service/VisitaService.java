package cl.duoc.redpatrimonial.service;

import cl.duoc.redpatrimonial.dto.RutaDtos.RutaResponse;
import cl.duoc.redpatrimonial.dto.VisitaDtos.*;
import cl.duoc.redpatrimonial.exception.BusinessException;
import cl.duoc.redpatrimonial.exception.ForbiddenException;
import cl.duoc.redpatrimonial.exception.NotFoundException;
import cl.duoc.redpatrimonial.model.*;
import cl.duoc.redpatrimonial.repository.*;
import cl.duoc.redpatrimonial.security.AppUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Salidas pedagógicas y visitas: CU-16 a CU-20, CU-27, CU-29 a CU-31. */
@Service
@RequiredArgsConstructor
public class VisitaService {

    /** Plazo mínimo para modificar o cancelar (CU-20). */
    public static final int HORAS_PLAZO_CAMBIO = 24;

    private final VisitaRepository visitaRepository;
    private final SalidaPedagogicaRepository salidaRepository;
    private final UsuarioRepository usuarioRepository;
    private final RutaRepository rutaRepository;
    private final GuiaRepository guiaRepository;
    private final RecintoService recintoService;
    private final RutaService rutaService;
    private final GuiaService guiaService;
    private final NotificacionService notificacionService;

    // ===================== SALIDAS (CU-16, CU-19) =====================

    @Transactional
    public SalidaResponse crearSalida(AppUserDetails user, SalidaRequest req) {
        SalidaPedagogica s = SalidaPedagogica.builder()
                .docente(usuarioRepository.getReferenceById(user.getId()))
                .nombre(req.nombre().trim())
                .fecha(req.fecha())
                .tamanoGrupo(req.tamanoGrupo())
                .objetivo(req.objetivo())
                .ruta(req.rutaId() != null ? rutaRepository.findById(req.rutaId())
                        .orElseThrow(() -> new NotFoundException("Ruta no encontrada")) : null)
                .build();
        return aSalidaResponse(salidaRepository.save(s));
    }

    @Transactional(readOnly = true)
    public List<SalidaResponse> misSalidas(AppUserDetails user) {
        return salidaRepository.findByDocenteIdOrderByFechaDesc(user.getId()).stream()
                .map(this::aSalidaResponse).toList();
    }

    @Transactional(readOnly = true)
    public SalidaResponse salida(AppUserDetails user, Long id) {
        SalidaPedagogica s = salidaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Salida no encontrada"));
        if (!s.getDocente().getId().equals(user.getId())) throw new ForbiddenException("No es su salida");
        return aSalidaResponse(s);
    }

    private SalidaResponse aSalidaResponse(SalidaPedagogica s) {
        Integer duracion = null;
        List<String> advertencias = new ArrayList<>();
        if (s.getRuta() != null) {
            RutaResponse r = rutaService.obtener(s.getRuta().getId());
            duracion = r.duracionEstimadaMin();
            advertencias.addAll(r.advertencias());
        }
        List<VisitaResponse> visitas = s.getId() == null ? List.of()
                : visitaRepository.findBySalidaId(s.getId()).stream().map(VisitaResponse::from).toList();
        return new SalidaResponse(s.getId(), s.getNombre(), s.getFecha(), s.getTamanoGrupo(),
                s.getObjetivo(), s.getRuta() != null ? s.getRuta().getId() : null,
                s.getRuta() != null ? s.getRuta().getNombre() : null, duracion, advertencias, visitas);
    }

    // ===================== VISITAS DOCENTE (CU-17 a CU-20) =====================

    @Transactional
    public VisitaResponse solicitar(AppUserDetails user, VisitaRequest req) {
        Recinto recinto = recintoService.buscarEntidad(req.recintoId());
        if (!recinto.isActivo()) throw new BusinessException("El recinto no recibe visitas actualmente");
        Visita v = Visita.builder()
                .docente(usuarioRepository.getReferenceById(user.getId()))
                .recinto(recinto)
                .salida(req.salidaId() != null ? salidaRepository.findById(req.salidaId())
                        .orElseThrow(() -> new NotFoundException("Salida no encontrada")) : null)
                .fechaHora(req.fechaHora())
                .tamanoGrupo(req.tamanoGrupo())
                .comentario(req.comentario())
                .requiereGuia(req.requiereGuia())
                .estadoAsignacion(req.requiereGuia() ? EstadoAsignacion.SOLICITADO : EstadoAsignacion.SIN_GUIA)
                .build();
        return VisitaResponse.from(visitaRepository.save(v));
    }

    @Transactional(readOnly = true)
    public List<VisitaResponse> misVisitas(AppUserDetails user) {
        return visitaRepository.findByDocenteIdOrderByFechaHoraDesc(user.getId()).stream()
                .map(VisitaResponse::from).toList();
    }

    @Transactional
    public VisitaResponse modificar(AppUserDetails user, Long id, VisitaRequest req) {
        Visita v = visitaDelDocente(user, id);
        validarPlazo(v);
        v.setFechaHora(req.fechaHora());
        v.setTamanoGrupo(req.tamanoGrupo());
        v.setComentario(req.comentario());
        v.setRequiereGuia(req.requiereGuia());
        // Un cambio vuelve a requerir aprobación del encargado
        v.setEstado(EstadoVisita.PENDIENTE);
        if (!req.requiereGuia()) {
            v.setGuia(null);
            v.setEstadoAsignacion(EstadoAsignacion.SIN_GUIA);
        } else if (v.getGuia() == null) {
            v.setEstadoAsignacion(EstadoAsignacion.SOLICITADO);
        }
        return VisitaResponse.from(v);
    }

    @Transactional
    public VisitaResponse cancelar(AppUserDetails user, Long id) {
        Visita v = visitaDelDocente(user, id);
        validarPlazo(v);
        v.setEstado(EstadoVisita.CANCELADA);
        // CU-15 / CU-20: se avisa al Encargado y, si había guía, al guía
        String detalle = v.getRecinto().getNombre() + " · " + v.getFechaHora() + " · " + v.getTamanoGrupo() + " personas";
        notificacionService.notificarEncargados(v.getRecinto(), "Visita cancelada", detalle);
        if (v.getGuia() != null && v.getGuia().getUsuario() != null) {
            notificacionService.notificar(v.getGuia().getUsuario(), "Recorrido cancelado", detalle, v.getRecinto().getId());
        }
        return VisitaResponse.from(v);
    }

    private void validarPlazo(Visita v) {
        if (v.getEstado() == EstadoVisita.CANCELADA || v.getEstado() == EstadoVisita.RECHAZADA) {
            throw new BusinessException("La visita ya no está vigente");
        }
        if (v.getFechaHora().isBefore(LocalDateTime.now().plusHours(HORAS_PLAZO_CAMBIO))) {
            throw new BusinessException("Los cambios deben hacerse con al menos "
                    + HORAS_PLAZO_CAMBIO + " horas de anticipación");
        }
    }

    private Visita visitaDelDocente(AppUserDetails user, Long id) {
        Visita v = buscar(id);
        if (!v.getDocente().getId().equals(user.getId())) throw new ForbiddenException("No es su visita");
        return v;
    }

    // ===================== ENCARGADO (CU-27, CU-29) =====================

    @Transactional(readOnly = true)
    public List<VisitaResponse> solicitudesDeRecinto(AppUserDetails user, Long recintoId) {
        Long id = recintoId != null ? recintoId : user.getRecintoId();
        if (id == null) throw new BusinessException("Debe indicar el recinto");
        RecintoService.verificarPermiso(user, id);
        return visitaRepository.findByRecintoIdOrderByFechaHoraAsc(id).stream()
                .map(VisitaResponse::from).toList();
    }

    @Transactional
    public VisitaResponse responder(AppUserDetails user, Long id, RespuestaVisitaRequest req) {
        Visita v = buscar(id);
        RecintoService.verificarPermiso(user, v.getRecinto().getId());
        if (v.getEstado() != EstadoVisita.PENDIENTE) throw new BusinessException("La solicitud ya fue respondida");
        if (req.aceptar()) {
            v.setEstado(EstadoVisita.ACEPTADA);
            v.setMotivoRechazo(null);
        } else if (req.nuevaFechaHora() != null) {
            // Flujo alternativo: proponer otro horario
            v.setFechaHora(req.nuevaFechaHora());
            v.setMotivoRechazo("Horario propuesto por el encargado: " + req.nuevaFechaHora()
                    + (req.motivo() != null ? " — " + req.motivo() : ""));
        } else {
            if (req.motivo() == null || req.motivo().isBlank()) {
                throw new BusinessException("Debe indicar el motivo del rechazo");
            }
            v.setEstado(EstadoVisita.RECHAZADA);
            v.setMotivoRechazo(req.motivo());
        }
        // CU-15 / CU-27: el docente recibe la respuesta
        String titulo = switch (v.getEstado()) {
            case ACEPTADA -> "Visita aceptada";
            case RECHAZADA -> "Visita rechazada";
            default -> "Nuevo horario propuesto";
        };
        notificacionService.notificar(v.getDocente(), titulo,
                v.getRecinto().getNombre() + " · " + v.getFechaHora()
                        + (v.getMotivoRechazo() != null ? " · " + v.getMotivoRechazo() : ""),
                v.getRecinto().getId());
        return VisitaResponse.from(v);
    }

    @Transactional
    public VisitaResponse asignarGuia(AppUserDetails user, Long visitaId, Long guiaId) {
        Visita v = buscar(visitaId);
        RecintoService.verificarPermiso(user, v.getRecinto().getId());
        Guia g = guiaService.buscar(guiaId);
        if (!g.getRecinto().getId().equals(v.getRecinto().getId())) {
            throw new BusinessException("El guía no pertenece a este recinto");
        }
        if (!g.isActivo()) throw new BusinessException("El guía está inactivo");
        if (!guiaService.estaLibre(guiaId, v.getFechaHora(), v.getId())) {
            throw new BusinessException("El guía ya tiene una visita en ese horario");
        }
        v.setGuia(g);
        v.setEstadoAsignacion(EstadoAsignacion.PENDIENTE_CONFIRMACION);
        // CU-15 / CU-29: el guía debe confirmar el recorrido
        if (g.getUsuario() != null) {
            notificacionService.notificar(g.getUsuario(), "Nuevo recorrido asignado",
                    v.getRecinto().getNombre() + " · " + v.getFechaHora() + " · " + v.getTamanoGrupo() + " personas",
                    v.getRecinto().getId());
        }
        return VisitaResponse.from(v);
    }

    // ===================== GUÍA (CU-30, CU-31) =====================

    @Transactional(readOnly = true)
    public List<VisitaResponse> recorridosDelGuia(AppUserDetails user) {
        Guia g = guiaRepository.findByUsuarioId(user.getId())
                .orElseThrow(() -> new NotFoundException("Su cuenta no está asociada a un guía"));
        return visitaRepository.findByGuiaIdOrderByFechaHoraAsc(g.getId()).stream()
                .filter(v -> v.getEstado() != EstadoVisita.CANCELADA)
                .map(VisitaResponse::from).toList();
    }

    @Transactional
    public VisitaResponse confirmarAsignacion(AppUserDetails user, Long visitaId, boolean confirmar) {
        Visita v = buscar(visitaId);
        Guia g = v.getGuia();
        if (g == null || g.getUsuario() == null || !g.getUsuario().getId().equals(user.getId())) {
            throw new ForbiddenException("La asignación no le corresponde");
        }
        if (v.getEstadoAsignacion() != EstadoAsignacion.PENDIENTE_CONFIRMACION) {
            throw new BusinessException("La asignación no está pendiente");
        }
        if (confirmar) {
            v.setEstadoAsignacion(EstadoAsignacion.CONFIRMADA);
        } else {
            // El encargado deberá reasignar
            v.setEstadoAsignacion(EstadoAsignacion.RECHAZADA);
            v.setGuia(null);
        }
        // CU-15 / CU-31: el Encargado y el docente se enteran de la respuesta del guía
        String titulo = confirmar ? "Guía confirmó el recorrido" : "Guía rechazó el recorrido";
        String detalle = g.getNombre() + " · " + v.getRecinto().getNombre() + " · " + v.getFechaHora();
        notificacionService.notificarEncargados(v.getRecinto(), titulo, detalle);
        notificacionService.notificar(v.getDocente(), titulo, detalle, v.getRecinto().getId());
        return VisitaResponse.from(v);
    }

    private Visita buscar(Long id) {
        return visitaRepository.findById(id).orElseThrow(() -> new NotFoundException("Visita no encontrada"));
    }
}
