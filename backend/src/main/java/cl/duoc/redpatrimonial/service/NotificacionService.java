package cl.duoc.redpatrimonial.service;

import cl.duoc.redpatrimonial.dto.NotificacionDtos.NotificacionResponse;
import cl.duoc.redpatrimonial.exception.ForbiddenException;
import cl.duoc.redpatrimonial.exception.NotFoundException;
import cl.duoc.redpatrimonial.model.*;
import cl.duoc.redpatrimonial.repository.FavoritoRepository;
import cl.duoc.redpatrimonial.repository.NotificacionRepository;
import cl.duoc.redpatrimonial.repository.UsuarioRepository;
import cl.duoc.redpatrimonial.security.AppUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * CU-15 Notificaciones. Cada aviso queda guardado en la tabla "notificaciones" para el usuario
 * que corresponde; la app las descarga y las muestra como notificación del teléfono.
 */
@Service
@RequiredArgsConstructor
public class NotificacionService {

    private final NotificacionRepository notificacionRepository;
    private final FavoritoRepository favoritoRepository;
    private final UsuarioRepository usuarioRepository;

    /** Notifica a un usuario puntual (si tiene las notificaciones activadas). */
    @Transactional
    public void notificar(Usuario usuario, String titulo, String mensaje, Long recintoId) {
        if (usuario == null || !usuario.isActivo() || !usuario.isNotificaciones()) return;
        notificacionRepository.save(Notificacion.builder().usuario(usuario)
                .titulo(recortar(titulo, 120)).mensaje(recortar(mensaje, 400)).recintoId(recintoId).build());
    }

    /** Notifica a todos los que tienen el recinto en favoritos (eventos y aperturas especiales). */
    @Transactional
    public int notificarInteresados(Recinto recinto, String titulo, String mensaje) {
        Set<Usuario> destino = new LinkedHashSet<>(
                favoritoRepository.interesados(TipoFavorito.RECINTO, recinto.getId()));
        destino.forEach(u -> notificar(u, titulo, mensaje, recinto.getId()));
        return destino.size();
    }

    /** Notifica a los encargados del recinto (cancelaciones, respuestas de guías). */
    @Transactional
    public void notificarEncargados(Recinto recinto, String titulo, String mensaje) {
        usuarioRepository.findByRolAndRecintoIdAndActivoTrue(Rol.ENCARGADO, recinto.getId())
                .forEach(u -> notificar(u, titulo, mensaje, recinto.getId()));
    }

    @Transactional(readOnly = true)
    public List<NotificacionResponse> mias(AppUserDetails user) {
        return notificacionRepository.findTop50ByUsuarioIdOrderByCreadoEnDesc(user.getId()).stream()
                .map(NotificacionResponse::from).toList();
    }

    @Transactional
    public NotificacionResponse marcarLeida(AppUserDetails user, Long id) {
        Notificacion n = notificacionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Notificación no encontrada"));
        if (!n.getUsuario().getId().equals(user.getId())) throw new ForbiddenException("No es su notificación");
        n.setLeida(true);
        return NotificacionResponse.from(n);
    }

    @Transactional
    public int marcarTodasLeidas(AppUserDetails user) {
        List<Notificacion> pendientes = notificacionRepository.findByUsuarioIdAndLeidaFalse(user.getId());
        pendientes.forEach(n -> n.setLeida(true));
        return pendientes.size();
    }

    private static String recortar(String texto, int max) {
        if (texto == null) return "";
        return texto.length() <= max ? texto : texto.substring(0, max - 1) + "…";
    }
}
