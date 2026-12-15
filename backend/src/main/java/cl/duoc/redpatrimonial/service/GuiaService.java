package cl.duoc.redpatrimonial.service;

import cl.duoc.redpatrimonial.dto.VisitaDtos.GuiaRequest;
import cl.duoc.redpatrimonial.dto.VisitaDtos.GuiaResponse;
import cl.duoc.redpatrimonial.exception.NotFoundException;
import cl.duoc.redpatrimonial.model.Guia;
import cl.duoc.redpatrimonial.repository.GuiaRepository;
import cl.duoc.redpatrimonial.repository.UsuarioRepository;
import cl.duoc.redpatrimonial.repository.VisitaRepository;
import cl.duoc.redpatrimonial.security.AppUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** CU-28 Registrar disponibilidad de guías del recinto. */
@Service
@RequiredArgsConstructor
public class GuiaService {

    /** Duración asumida de una visita guiada para detectar choques de horario. */
    public static final int HORAS_BLOQUEO = 2;

    private final GuiaRepository guiaRepository;
    private final VisitaRepository visitaRepository;
    private final UsuarioRepository usuarioRepository;
    private final RecintoService recintoService;

    @Transactional(readOnly = true)
    public List<GuiaResponse> listar(Long recintoId) {
        return guiaRepository.findByRecintoIdOrderByNombreAsc(recintoId).stream()
                .map(GuiaResponse::from).toList();
    }

    /** Guías activos y sin otra visita en ±2 horas (CU-18, CU-29). */
    @Transactional(readOnly = true)
    public List<GuiaResponse> disponibles(Long recintoId, LocalDateTime fechaHora) {
        return guiaRepository.findByRecintoIdAndActivoTrue(recintoId).stream()
                .filter(g -> g.getDisponibilidad() != null && !g.getDisponibilidad().isBlank())
                .filter(g -> estaLibre(g.getId(), fechaHora, null))
                .map(GuiaResponse::from).toList();
    }

    public boolean estaLibre(Long guiaId, LocalDateTime fechaHora, Long visitaExcluida) {
        return visitaRepository.ocupacionGuia(guiaId,
                        fechaHora.minusHours(HORAS_BLOQUEO), fechaHora.plusHours(HORAS_BLOQUEO))
                .stream().noneMatch(v -> !v.getId().equals(visitaExcluida));
    }

    @Transactional
    public GuiaResponse crear(AppUserDetails user, Long recintoId, GuiaRequest req) {
        RecintoService.verificarPermiso(user, recintoId);
        Guia g = new Guia();
        g.setRecinto(recintoService.buscarEntidad(recintoId));
        aplicar(g, req);
        return GuiaResponse.from(guiaRepository.save(g));
    }

    @Transactional
    public GuiaResponse actualizar(AppUserDetails user, Long guiaId, GuiaRequest req) {
        Guia g = buscar(guiaId);
        RecintoService.verificarPermiso(user, g.getRecinto().getId());
        aplicar(g, req);
        return GuiaResponse.from(g);
    }

    @Transactional
    public void eliminar(AppUserDetails user, Long guiaId) {
        Guia g = buscar(guiaId);
        RecintoService.verificarPermiso(user, g.getRecinto().getId());
        guiaRepository.delete(g);
    }

    public Guia buscar(Long id) {
        return guiaRepository.findById(id).orElseThrow(() -> new NotFoundException("Guía no encontrado"));
    }

    private void aplicar(Guia g, GuiaRequest req) {
        g.setNombre(req.nombre().trim());
        g.setIdiomas(req.idiomas());
        g.setDisponibilidad(req.disponibilidad());
        // Regla CU-28: guía sin horario queda inactivo
        boolean sinHorario = req.disponibilidad() == null || req.disponibilidad().isBlank();
        g.setActivo(!sinHorario && (req.activo() == null || req.activo()));
        if (req.usuarioId() != null) {
            g.setUsuario(usuarioRepository.findById(req.usuarioId())
                    .orElseThrow(() -> new NotFoundException("Usuario no encontrado")));
        }
    }
}
