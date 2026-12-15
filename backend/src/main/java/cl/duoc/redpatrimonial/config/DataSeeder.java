package cl.duoc.redpatrimonial.config;

import cl.duoc.redpatrimonial.dto.RutaDtos.RutaRequest;
import cl.duoc.redpatrimonial.model.*;
import cl.duoc.redpatrimonial.repository.*;
import cl.duoc.redpatrimonial.security.AppUserDetails;
import cl.duoc.redpatrimonial.service.RutaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Carga el catálogo sintético (datos 100% ficticios / públicos) al iniciar,
 * solo si la base está vacía. Contraseña de todas las cuentas demo: Demo1234
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    public static final String PASSWORD_DEMO = "Demo1234";

    private final UsuarioRepository usuarioRepository;
    private final RecintoRepository recintoRepository;
    private final EventoRepository eventoRepository;
    private final AvisoRepository avisoRepository;
    private final BloqueHorarioRepository bloqueRepository;
    private final GuiaRepository guiaRepository;
    private final VisitaRepository visitaRepository;
    private final FavoritoRepository favoritoRepository;
    private final NotificacionRepository notificacionRepository;
    private final PasswordEncoder passwordEncoder;
    private final RutaService rutaService;

    @Override
    @Transactional
    public void run(String... args) {
        if (recintoRepository.count() > 0) return;

        // ---------- Recintos (catálogo sintético; coordenadas GPS de prueba) ----------
        Recinto catedral = recinto("Catedral Metropolitana de Santiago", TipoRecinto.TEMPLO,
                "Plaza de Armas s/n", "Santiago", -33.4378, -70.6504, EstadoRecinto.ABIERTO,
                "Lun a Dom 09:00 - 19:00", "catedral");
        Recinto sanFrancisco = recinto("Iglesia y Museo de San Francisco", TipoRecinto.TEMPLO,
                "Av. Libertador Bernardo O'Higgins 834", "Santiago", -33.4446, -70.6489,
                EstadoRecinto.ABIERTO, "Mar a Dom 10:00 - 18:00", "sanfrancisco");
        Recinto merced = recinto("Basílica de la Merced", TipoRecinto.TEMPLO, "Mac Iver 341",
                "Santiago", -33.4365, -70.6475, EstadoRecinto.EN_CELEBRACION,
                "Lun a Sáb 08:00 - 20:00", "merced");
        Recinto santoDomingo = recinto("Iglesia de Santo Domingo", TipoRecinto.TEMPLO,
                "Santo Domingo 961", "Santiago", -33.4355, -70.6517, EstadoRecinto.CERRADO,
                "Lun a Vie 11:00 - 13:00", "santodomingo");
        Recinto sanAgustin = recinto("Iglesia de San Agustín", TipoRecinto.TEMPLO, "Estado 181",
                "Santiago", -33.4405, -70.6494, EstadoRecinto.ABIERTO, "Lun a Sáb 09:00 - 18:00",
                "sanagustin");
        Recinto salvador = recinto("Basílica del Salvador", TipoRecinto.TEMPLO, "Huérfanos 1781",
                "Santiago", -33.4400, -70.6640, EstadoRecinto.CERRADO, "Cerrada por restauración",
                "salvador");
        Recinto archivo = recinto("Archivo Histórico Arzobispal (sintético)", TipoRecinto.ARCHIVO,
                "Dirección de prueba 1200", "Santiago", -33.4412, -70.6610, EstadoRecinto.ABIERTO,
                "Lun a Vie 09:30 - 13:30", "archivo");
        Recinto lourdes = recinto("Basílica de Lourdes", TipoRecinto.TEMPLO, "Av. Portales 3271",
                "Quinta Normal", -33.4372, -70.6832, EstadoRecinto.ABIERTO, "Lun a Dom 08:00 - 20:00",
                "lourdes");
        Recinto colegio = recinto("Colegio Patrimonial San Ignacio (sintético)", TipoRecinto.COLEGIO,
                "Alonso Ovalle 1452", "Santiago", -33.4478, -70.6588, EstadoRecinto.CERRADO,
                "Visitas con agendamiento", "colegio");
        Recinto sacramentinos = recinto("Iglesia de los Sacramentinos", TipoRecinto.TEMPLO,
                "Arturo Prat 471", "Santiago", -33.4521, -70.6470, EstadoRecinto.ABIERTO,
                "Lun a Sáb 10:00 - 18:00", "sacramentinos");
        Recinto maipu = recinto("Museo del Carmen de Maipú", TipoRecinto.MUSEO,
                "Av. 5 de Abril 260", "Maipú", -33.5104, -70.7577, EstadoRecinto.ABIERTO,
                "Mar a Dom 10:00 - 17:00", "maipu");
        Recinto puenteAlto = recinto("Parroquia Patrimonial de Puente Alto (sintético)", TipoRecinto.TEMPLO,
                "Plaza de Puente Alto s/n", "Puente Alto", -33.6110, -70.5757, EstadoRecinto.ABIERTO,
                "Lun a Dom 09:00 - 19:00", "puentealto");

        // ---------- Usuarios demo (nombres ficticios) ----------
        Usuario admin = usuario("Admin Red Patrimonial", "admin@demo.cl", Rol.ADMIN, null, null);
        Usuario turista = usuario("Turista Demo", "turista@demo.cl", Rol.TURISTA, null, null);
        Usuario docente = usuario("Docente Demo", "docente@demo.cl", Rol.DOCENTE, "Colegio Ficticio N°1", null);
        usuario("Encargado Catedral", "encargado@demo.cl", Rol.ENCARGADO, null, catedral);
        Usuario guiaUser = usuario("Guía Demo", "guia@demo.cl", Rol.GUIA, null, catedral);

        // ---------- Guías (CU-28) ----------
        Guia g1 = guiaRepository.save(Guia.builder().nombre("Guía Demo").idiomas("Español, Inglés")
                .disponibilidad("Lun a Vie 10:00 - 13:00").recinto(catedral).usuario(guiaUser).build());
        guiaRepository.save(Guia.builder().nombre("Guía Voluntario B").idiomas("Español, Portugués")
                .disponibilidad("Sáb y Dom 11:00 - 17:00").recinto(catedral).build());
        guiaRepository.save(Guia.builder().nombre("Guía Voluntario C").idiomas("Español")
                .disponibilidad("").activo(false).recinto(catedral).build());

        // ---------- Eventos (calendario ficticio) ----------
        LocalDateTime ahora = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);
        evento(catedral, "Concierto de música sacra", TipoEvento.CONCIERTO, ahora.plusDays(2).withHour(19),
                "Coro de prueba interpreta obras del período colonial.");
        evento(sanFrancisco, "Exposición de arte colonial", TipoEvento.EXPOSICION, ahora.plusDays(4).withHour(11),
                "Muestra simulada de pinturas de la serie franciscana.");
        evento(merced, "Misa solemne patronal", TipoEvento.LITURGIA, ahora.plusDays(1).withHour(12),
                "Celebración litúrgica con acceso libre.");
        evento(lourdes, "Recorrido nocturno por la gruta", TipoEvento.CULTURAL, ahora.plusDays(6).withHour(20),
                "Actividad cultural con guía (datos de prueba).");
        evento(maipu, "Taller familiar de patrimonio", TipoEvento.CULTURAL, ahora.plusDays(8).withHour(10),
                "Taller para familias y colegios en el museo.");
        evento(puenteAlto, "Concierto de órgano", TipoEvento.CONCIERTO, ahora.plusDays(10).withHour(18),
                "Concierto de prueba en parroquia periférica.");

        // ---------- Avisos sobre el mapa (CU-25) ----------
        avisoRepository.save(Aviso.builder().recinto(merced).tipo(TipoAviso.INFORMATIVO)
                .mensaje("Templo en celebración: visitas turísticas suspendidas hasta las 13:00")
                .vigenteHasta(ahora.plusHours(6)).build());
        avisoRepository.save(Aviso.builder().recinto(salvador).tipo(TipoAviso.CIERRE_EXCEPCIONAL)
                .mensaje("Cerrado por trabajos de restauración")
                .vigenteHasta(ahora.plusDays(30)).build());

        // ---------- Apertura especial (CU-23) ----------
        bloqueRepository.save(BloqueHorario.builder().recinto(santoDomingo)
                .fecha(LocalDate.now().plusDays(3)).horaInicio(LocalTime.of(16, 0)).horaFin(LocalTime.of(19, 0))
                .observacion("Apertura especial Día del Patrimonio (prueba)").build());

        // ---------- Rutas oficiales (CU-34) ----------
        AppUserDetails adminDetails = new AppUserDetails(admin);
        rutaService.crear(adminDetails, new RutaRequest("Ruta Fundacional",
                "Templos históricos en torno a la Plaza de Armas.", MedioTraslado.A_PIE,
                List.of(catedral.getId(), merced.getId(), santoDomingo.getId(), sanAgustin.getId(), sanFrancisco.getId()),
                true, true));
        rutaService.crear(adminDetails, new RutaRequest("Ruta Poniente",
                "Patrimonio menos conocido hacia el poniente de Santiago.", MedioTraslado.TRANSPORTE,
                List.of(salvador.getId(), archivo.getId(), lourdes.getId()), true, true));
        rutaService.crear(adminDetails, new RutaRequest("Ruta Periférica Sur",
                "Recintos fuera del centro: Maipú y Puente Alto.", MedioTraslado.AUTO,
                List.of(sacramentinos.getId(), maipu.getId(), puenteAlto.getId()), false, true));

        // ---------- Visitas de ejemplo (CU-17, CU-29) ----------
        visitaRepository.save(Visita.builder().docente(docente).recinto(catedral)
                .fechaHora(ahora.plusDays(5).withHour(10)).tamanoGrupo(30)
                .comentario("Curso de 2° medio").requiereGuia(true)
                .estadoAsignacion(EstadoAsignacion.SOLICITADO).build());
        visitaRepository.save(Visita.builder().docente(docente).recinto(catedral)
                .fechaHora(ahora.plusDays(9).withHour(11)).tamanoGrupo(25).requiereGuia(true)
                .estado(EstadoVisita.ACEPTADA).guia(g1)
                .estadoAsignacion(EstadoAsignacion.PENDIENTE_CONFIRMACION).build());

        // ---------- Favoritos (CU-14): quien guarda la Catedral recibe sus novedades (CU-15) ----------
        favoritoRepository.save(Favorito.builder().usuario(turista).tipo(TipoFavorito.RECINTO)
                .refId(catedral.getId()).titulo(catedral.getNombre()).subtitulo(catedral.getComuna()).build());
        favoritoRepository.save(Favorito.builder().usuario(docente).tipo(TipoFavorito.RECINTO)
                .refId(catedral.getId()).titulo(catedral.getNombre()).subtitulo(catedral.getComuna()).build());

        // ---------- Notificación de bienvenida (CU-15) ----------
        notificacionRepository.save(Notificacion.builder().usuario(turista)
                .titulo("Bienvenido/a a la Red Patrimonial")
                .mensaje("Guarda recintos en favoritos y te avisaremos de sus eventos y aperturas especiales.")
                .build());

        log.info("Datos sintéticos cargados. Cuentas demo (clave {}): admin@demo.cl, turista@demo.cl, "
                + "docente@demo.cl, encargado@demo.cl, guia@demo.cl", PASSWORD_DEMO);
    }

    private Recinto recinto(String nombre, TipoRecinto tipo, String direccion, String comuna,
                            double lat, double lng, EstadoRecinto estado, String horario, String seed) {
        return recintoRepository.save(Recinto.builder()
                .nombre(nombre).tipo(tipo).direccion(direccion).comuna(comuna)
                .latitud(lat).longitud(lng).estado(estado).horarioRegular(horario)
                .descripcionHistorica("Descripción histórica de prueba para " + nombre
                        + ". Este texto es sintético y será reemplazado por el contenido oficial "
                        + "del Área de Cultura del Arzobispado.")
                .imagenes(new java.util.ArrayList<>(List.of(
                        "https://picsum.photos/seed/" + seed + "1/800/500",
                        "https://picsum.photos/seed/" + seed + "2/800/500",
                        "https://picsum.photos/seed/" + seed + "3/800/500")))
                .build());
    }

    private Usuario usuario(String nombre, String email, Rol rol, String institucion, Recinto recinto) {
        return usuarioRepository.save(Usuario.builder().nombre(nombre).email(email)
                .password(passwordEncoder.encode(PASSWORD_DEMO)).rol(rol)
                .institucion(institucion).recinto(recinto).build());
    }

    private void evento(Recinto r, String titulo, TipoEvento tipo, LocalDateTime fecha, String desc) {
        eventoRepository.save(Evento.builder().recinto(r).titulo(titulo).tipo(tipo).fechaHora(fecha)
                .descripcion(desc).imagenUrl("https://picsum.photos/seed/ev" + r.getId() + "/800/500").build());
    }
}
