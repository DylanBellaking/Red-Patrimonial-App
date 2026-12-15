package cl.duoc.redpatrimonial.service;

import cl.duoc.redpatrimonial.dto.AuthDtos.AsignarRolRequest;
import cl.duoc.redpatrimonial.dto.AuthDtos.UsuarioResponse;
import cl.duoc.redpatrimonial.exception.BusinessException;
import cl.duoc.redpatrimonial.exception.NotFoundException;
import cl.duoc.redpatrimonial.model.Rol;
import cl.duoc.redpatrimonial.model.Usuario;
import cl.duoc.redpatrimonial.repository.RecintoRepository;
import cl.duoc.redpatrimonial.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** CU-33 Gestionar encargados y roles (Administrador de la Red). */
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RecintoRepository recintoRepository;

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(Rol rol) {
        List<Usuario> usuarios = rol == null ? usuarioRepository.findAll() : usuarioRepository.findByRol(rol);
        return usuarios.stream().map(UsuarioResponse::from).toList();
    }

    @Transactional
    public UsuarioResponse asignarRol(Long usuarioId, AsignarRolRequest req) {
        Usuario u = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
        boolean requiereRecinto = req.rol() == Rol.ENCARGADO || req.rol() == Rol.GUIA;
        if (requiereRecinto && req.recintoId() == null) {
            throw new BusinessException("Los roles Encargado y Guía deben asociarse a un recinto");
        }
        u.setRol(req.rol());
        u.setRecinto(requiereRecinto
                ? recintoRepository.findById(req.recintoId())
                    .orElseThrow(() -> new NotFoundException("Recinto no encontrado"))
                : null);
        return UsuarioResponse.from(u);
    }

    @Transactional
    public UsuarioResponse cambiarActivo(Long usuarioId, boolean activo) {
        Usuario u = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
        u.setActivo(activo);
        return UsuarioResponse.from(u);
    }
}
