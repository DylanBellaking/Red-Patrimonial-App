package cl.duoc.redpatrimonial.repository;

import cl.duoc.redpatrimonial.model.Favorito;
import cl.duoc.redpatrimonial.model.TipoFavorito;
import cl.duoc.redpatrimonial.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FavoritoRepository extends JpaRepository<Favorito, Long> {
    List<Favorito> findByUsuarioIdOrderByCreadoEnDesc(Long usuarioId);
    Optional<Favorito> findByUsuarioIdAndTipoAndRefId(Long usuarioId, TipoFavorito tipo, Long refId);

    /** Usuarios activos que guardaron el recinto y tienen las notificaciones activadas. */
    @Query("select f.usuario from Favorito f where f.tipo = :tipo and f.refId = :refId "
            + "and f.usuario.activo = true and f.usuario.notificaciones = true")
    List<Usuario> interesados(@Param("tipo") TipoFavorito tipo, @Param("refId") Long refId);
}
