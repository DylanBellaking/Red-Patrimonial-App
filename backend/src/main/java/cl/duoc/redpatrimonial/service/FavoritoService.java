package cl.duoc.redpatrimonial.service;

import cl.duoc.redpatrimonial.dto.NotificacionDtos.FavoritoRequest;
import cl.duoc.redpatrimonial.dto.NotificacionDtos.FavoritoResponse;
import cl.duoc.redpatrimonial.model.Favorito;
import cl.duoc.redpatrimonial.model.TipoFavorito;
import cl.duoc.redpatrimonial.repository.FavoritoRepository;
import cl.duoc.redpatrimonial.repository.UsuarioRepository;
import cl.duoc.redpatrimonial.security.AppUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** CU-14 Favoritos guardados en la cuenta (tabla "favoritos"). */
@Service
@RequiredArgsConstructor
public class FavoritoService {

    private final FavoritoRepository favoritoRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public List<FavoritoResponse> mios(AppUserDetails user) {
        return favoritoRepository.findByUsuarioIdOrderByCreadoEnDesc(user.getId()).stream()
                .map(FavoritoResponse::from).toList();
    }

    /** Guardar dos veces el mismo favorito no lo duplica: devuelve el existente. */
    @Transactional
    public FavoritoResponse agregar(AppUserDetails user, FavoritoRequest req) {
        return favoritoRepository.findByUsuarioIdAndTipoAndRefId(user.getId(), req.tipo(), req.refId())
                .map(FavoritoResponse::from)
                .orElseGet(() -> FavoritoResponse.from(favoritoRepository.save(Favorito.builder()
                        .usuario(usuarioRepository.getReferenceById(user.getId()))
                        .tipo(req.tipo()).refId(req.refId())
                        .titulo(req.titulo().trim()).subtitulo(req.subtitulo())
                        .build())));
    }

    @Transactional
    public void quitar(AppUserDetails user, TipoFavorito tipo, Long refId) {
        favoritoRepository.findByUsuarioIdAndTipoAndRefId(user.getId(), tipo, refId)
                .ifPresent(favoritoRepository::delete);
    }
}
