package cl.duoc.redpatrimonial.service;

import cl.duoc.redpatrimonial.dto.PublicacionDtos.*;
import cl.duoc.redpatrimonial.exception.BusinessException;
import cl.duoc.redpatrimonial.exception.NotFoundException;
import cl.duoc.redpatrimonial.model.*;
import cl.duoc.redpatrimonial.repository.AvisoRepository;
import cl.duoc.redpatrimonial.repository.EventoRepository;
import cl.duoc.redpatrimonial.security.AppUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** Eventos (CU-11, CU-24, CU-26) y avisos sobre el mapa (CU-25), moderación (CU-35). */
@Service
@RequiredArgsConstructor
public class PublicacionService {

    private final EventoRepository eventoRepository;
    private final AvisoRepository avisoRepository;
    private final RecintoService recintoService;
    private final NotificacionService notificacionService;

    // ---------------- EVENTOS ----------------

    @Transactional(readOnly = true)
    public List<EventoResponse> eventosProximos(Long recintoId, TipoEvento tipo) {
        List<Evento> base = recintoId != null
                ? eventoRepository.findByRecintoIdAndOcultoFalseOrderByFechaHoraAsc(recintoId)
                : eventoRepository.findByOcultoFalseAndFechaHoraAfterOrderByFechaHoraAsc(LocalDateTime.now());
        return base.stream()
                .filter(e -> e.getFechaHora().isAfter(LocalDateTime.now()))
                .filter(e -> tipo == null || e.getTipo() == tipo)
                .map(EventoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public EventoResponse evento(Long id) {
        return EventoResponse.from(buscarEvento(id));
    }

    @Transactional
    public EventoResponse crearEvento(AppUserDetails user, EventoRequest req) {
        Long recintoId = recintoDestino(user, req.recintoId());
        RecintoService.verificarPermiso(user, recintoId);
        Evento e = Evento.builder()
                .recinto(recintoService.buscarEntidad(recintoId))
                .titulo(req.titulo().trim())
                .tipo(req.tipo())
                .fechaHora(req.fechaHora())
                .descripcion(req.descripcion())
                .imagenUrl(req.imagenUrl())
                .build();
        Evento guardado = eventoRepository.save(e);
        // CU-15: avisa a quienes tienen el recinto en favoritos
        notificacionService.notificarInteresados(guardado.getRecinto(),
                "Nuevo evento en " + guardado.getRecinto().getNombre(),
                guardado.getTitulo() + " · " + guardado.getFechaHora().toLocalDate());
        return EventoResponse.from(guardado);
    }

    @Transactional
    public EventoResponse actualizarEvento(AppUserDetails user, Long id, EventoRequest req) {
        Evento e = buscarEvento(id);
        RecintoService.verificarPermiso(user, e.getRecinto().getId());
        e.setTitulo(req.titulo().trim());
        e.setTipo(req.tipo());
        e.setFechaHora(req.fechaHora());
        e.setDescripcion(req.descripcion());
        e.setImagenUrl(req.imagenUrl());
        return EventoResponse.from(e);
    }

    @Transactional
    public void eliminarEvento(AppUserDetails user, Long id) {
        Evento e = buscarEvento(id);
        RecintoService.verificarPermiso(user, e.getRecinto().getId());
        eventoRepository.delete(e);
    }

    @Transactional
    public EventoResponse moderarEvento(Long id, boolean oculto) {
        Evento e = buscarEvento(id);
        e.setOculto(oculto);
        return EventoResponse.from(e);
    }

    // ---------------- AVISOS ----------------

    @Transactional(readOnly = true)
    public List<AvisoResponse> avisosVigentes() {
        return avisoRepository.findByOcultoFalseAndVigenteHastaAfterOrderByCreadoEnDesc(LocalDateTime.now())
                .stream().map(AvisoResponse::from).toList();
    }

    @Transactional
    public AvisoResponse crearAviso(AppUserDetails user, AvisoRequest req) {
        Long recintoId = recintoDestino(user, null);
        Aviso a = Aviso.builder()
                .recinto(recintoService.buscarEntidad(recintoId))
                .tipo(req.tipo())
                .mensaje(req.mensaje().trim())
                .vigenteHasta(req.vigenteHasta())
                .build();
        Aviso guardado = avisoRepository.save(a);
        // CU-15: los avisos de cierre y las alertas se notifican a los interesados
        if (guardado.getTipo() == TipoAviso.CIERRE_EXCEPCIONAL || guardado.getTipo() == TipoAviso.ALERTA
                || guardado.getTipo() == TipoAviso.APERTURA_ESPECIAL) {
            notificacionService.notificarInteresados(guardado.getRecinto(),
                    "Aviso en " + guardado.getRecinto().getNombre(), guardado.getMensaje());
        }
        return AvisoResponse.from(guardado);
    }

    @Transactional
    public void eliminarAviso(AppUserDetails user, Long id) {
        Aviso a = avisoRepository.findById(id).orElseThrow(() -> new NotFoundException("Aviso no encontrado"));
        RecintoService.verificarPermiso(user, a.getRecinto().getId());
        avisoRepository.delete(a);
    }

    @Transactional
    public AvisoResponse moderarAviso(Long id, boolean oculto) {
        Aviso a = avisoRepository.findById(id).orElseThrow(() -> new NotFoundException("Aviso no encontrado"));
        a.setOculto(oculto);
        return AvisoResponse.from(a);
    }

    // ---------------- MIS PUBLICACIONES / MODERACIÓN ----------------

    public record MisPublicaciones(List<EventoResponse> eventos, List<AvisoResponse> avisos) {}

    @Transactional(readOnly = true)
    public MisPublicaciones misPublicaciones(AppUserDetails user) {
        Long recintoId = recintoDestino(user, null);
        return new MisPublicaciones(
                eventoRepository.findByRecintoIdOrderByFechaHoraDesc(recintoId).stream().map(EventoResponse::from).toList(),
                avisoRepository.findByRecintoIdOrderByCreadoEnDesc(recintoId).stream().map(AvisoResponse::from).toList());
    }

    @Transactional(readOnly = true)
    public MisPublicaciones todasParaModeracion() {
        return new MisPublicaciones(
                eventoRepository.findAllByOrderByCreadoEnDesc().stream().map(EventoResponse::from).toList(),
                avisoRepository.findAllByOrderByCreadoEnDesc().stream().map(AvisoResponse::from).toList());
    }

    private Evento buscarEvento(Long id) {
        return eventoRepository.findById(id).orElseThrow(() -> new NotFoundException("Evento no encontrado"));
    }

    /** Encargado: siempre su recinto. Admin: el indicado en la petición. */
    private Long recintoDestino(AppUserDetails user, Long recintoSolicitado) {
        if (user.getRol() == Rol.ENCARGADO) {
            if (user.getRecintoId() == null) throw new BusinessException("El encargado no tiene recinto asignado");
            return user.getRecintoId();
        }
        if (user.getRol() == Rol.ADMIN && recintoSolicitado != null) return recintoSolicitado;
        throw new BusinessException("Debe indicar el recinto de la publicación");
    }
}
