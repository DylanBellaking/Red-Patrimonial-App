package com.arzobispado.redpatrimonial.data.local

import com.arzobispado.redpatrimonial.model.*
import com.arzobispado.redpatrimonial.util.Fechas
import com.arzobispado.redpatrimonial.util.GeoUtils
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Catálogo sintético (datos 100% ficticios o públicos) que se carga en memoria la
 * primera vez que se abre la app. Así la app funciona aunque el backend esté apagado.
 * Los IDs coinciden con los que genera el DataSeeder del backend.
 */
object SeedData {

    const val PASSWORD_DEMO = "Demo1234"

    private fun img(seed: String) = (1..3).map { "https://picsum.photos/seed/$seed$it/800/500" }

    private fun desc(nombre: String) =
        "Descripción histórica de prueba para $nombre. Este texto es sintético y será " +
            "reemplazado por el contenido oficial del Área de Cultura del Arzobispado."

    private fun r(
        id: Long, nombre: String, tipo: TipoRecinto, dir: String, comuna: String,
        lat: Double, lng: Double, estado: EstadoRecinto, horario: String, seed: String
    ) = Recinto(id, nombre, tipo, dir, comuna, lat, lng, desc(nombre), horario, estado, img(seed))

    val recintos = listOf(
        r(1, "Catedral Metropolitana de Santiago", TipoRecinto.TEMPLO, "Plaza de Armas s/n", "Santiago", -33.4378, -70.6504, EstadoRecinto.ABIERTO, "Lun a Dom 09:00 - 19:00", "catedral"),
        r(2, "Iglesia y Museo de San Francisco", TipoRecinto.TEMPLO, "Av. Libertador Bernardo O'Higgins 834", "Santiago", -33.4446, -70.6489, EstadoRecinto.ABIERTO, "Mar a Dom 10:00 - 18:00", "sanfrancisco"),
        r(3, "Basílica de la Merced", TipoRecinto.TEMPLO, "Mac Iver 341", "Santiago", -33.4365, -70.6475, EstadoRecinto.EN_CELEBRACION, "Lun a Sáb 08:00 - 20:00", "merced"),
        r(4, "Iglesia de Santo Domingo", TipoRecinto.TEMPLO, "Santo Domingo 961", "Santiago", -33.4355, -70.6517, EstadoRecinto.CERRADO, "Lun a Vie 11:00 - 13:00", "santodomingo"),
        r(5, "Iglesia de San Agustín", TipoRecinto.TEMPLO, "Estado 181", "Santiago", -33.4405, -70.6494, EstadoRecinto.ABIERTO, "Lun a Sáb 09:00 - 18:00", "sanagustin"),
        r(6, "Basílica del Salvador", TipoRecinto.TEMPLO, "Huérfanos 1781", "Santiago", -33.4400, -70.6640, EstadoRecinto.CERRADO, "Cerrada por restauración", "salvador"),
        r(7, "Archivo Histórico Arzobispal (sintético)", TipoRecinto.ARCHIVO, "Dirección de prueba 1200", "Santiago", -33.4412, -70.6610, EstadoRecinto.ABIERTO, "Lun a Vie 09:30 - 13:30", "archivo"),
        r(8, "Basílica de Lourdes", TipoRecinto.TEMPLO, "Av. Portales 3271", "Quinta Normal", -33.4372, -70.6832, EstadoRecinto.ABIERTO, "Lun a Dom 08:00 - 20:00", "lourdes"),
        r(9, "Colegio Patrimonial San Ignacio (sintético)", TipoRecinto.COLEGIO, "Alonso Ovalle 1452", "Santiago", -33.4478, -70.6588, EstadoRecinto.CERRADO, "Visitas con agendamiento", "colegio"),
        r(10, "Iglesia de los Sacramentinos", TipoRecinto.TEMPLO, "Arturo Prat 471", "Santiago", -33.4521, -70.6470, EstadoRecinto.ABIERTO, "Lun a Sáb 10:00 - 18:00", "sacramentinos"),
        r(11, "Museo del Carmen de Maipú", TipoRecinto.MUSEO, "Av. 5 de Abril 260", "Maipú", -33.5104, -70.7577, EstadoRecinto.ABIERTO, "Mar a Dom 10:00 - 17:00", "maipu"),
        r(12, "Parroquia Patrimonial de Puente Alto (sintético)", TipoRecinto.TEMPLO, "Plaza de Puente Alto s/n", "Puente Alto", -33.6110, -70.5757, EstadoRecinto.ABIERTO, "Lun a Dom 09:00 - 19:00", "puentealto"),
    )

    private fun rec(id: Long) = recintos.first { it.id == id }

    /** Cuentas demo: todas con la clave Demo1234 (igual que el backend). */
    val usuarios = listOf(
        Usuario(1, "Admin Red Patrimonial", "admin@demo.cl", Rol.ADMIN),
        Usuario(2, "Turista Demo", "turista@demo.cl", Rol.TURISTA),
        Usuario(3, "Docente Demo", "docente@demo.cl", Rol.DOCENTE, institucion = "Colegio Ficticio N°1"),
        Usuario(4, "Encargado Catedral", "encargado@demo.cl", Rol.ENCARGADO, recintoId = 1, recintoNombre = rec(1).nombre),
        Usuario(5, "Guía Demo", "guia@demo.cl", Rol.GUIA, recintoId = 1, recintoNombre = rec(1).nombre),
    )

    val guias = listOf(
        Guia(1, "Guía Demo", "Español, Inglés", "Lun a Vie 10:00 - 13:00", true, 1, usuarioId = 5),
        Guia(2, "Guía Voluntario B", "Español, Portugués", "Sáb y Dom 11:00 - 17:00", true, 1),
        Guia(3, "Guía Voluntario C", "Español", "", false, 1),
    )

    fun eventos(): List<Evento> {
        val ahora = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0)
        fun e(id: Long, recintoId: Long, titulo: String, tipo: TipoEvento, fecha: LocalDateTime, d: String): Evento {
            val r = rec(recintoId)
            return Evento(id, r.id, r.nombre, r.latitud, r.longitud, titulo, tipo, Fechas.iso(fecha), d,
                "https://picsum.photos/seed/ev${r.id}/800/500")
        }
        return listOf(
            e(1, 1, "Concierto de música sacra", TipoEvento.CONCIERTO, ahora.plusDays(2).withHour(19), "Coro de prueba interpreta obras del período colonial."),
            e(2, 2, "Exposición de arte colonial", TipoEvento.EXPOSICION, ahora.plusDays(4).withHour(11), "Muestra simulada de pinturas de la serie franciscana."),
            e(3, 3, "Misa solemne patronal", TipoEvento.LITURGIA, ahora.plusDays(1).withHour(12), "Celebración litúrgica con acceso libre."),
            e(4, 8, "Recorrido nocturno por la gruta", TipoEvento.CULTURAL, ahora.plusDays(6).withHour(20), "Actividad cultural con guía (datos de prueba)."),
            e(5, 11, "Taller familiar de patrimonio", TipoEvento.CULTURAL, ahora.plusDays(8).withHour(10), "Taller para familias y colegios en el museo."),
            e(6, 12, "Concierto de órgano", TipoEvento.CONCIERTO, ahora.plusDays(10).withHour(18), "Concierto de prueba en parroquia periférica."),
        )
    }

    fun avisos(): List<Aviso> {
        val ahora = LocalDateTime.now().withSecond(0).withNano(0)
        val m = rec(3); val s = rec(6)
        return listOf(
            Aviso(1, m.id, m.nombre, m.latitud, m.longitud, TipoAviso.INFORMATIVO,
                "Templo en celebración: visitas turísticas suspendidas hasta las 13:00",
                Fechas.iso(ahora.plusHours(6)), creadoEn = Fechas.iso(ahora)),
            Aviso(2, s.id, s.nombre, s.latitud, s.longitud, TipoAviso.CIERRE_EXCEPCIONAL,
                "Cerrado por trabajos de restauración", Fechas.iso(ahora.plusDays(30)),
                creadoEn = Fechas.iso(ahora.minusHours(1))),
        )
    }

    fun bloques() = listOf(
        BloqueHorario(1, 4, LocalDate.now().plusDays(3).toString(), "16:00", "19:00",
            "Apertura especial Día del Patrimonio (prueba)")
    )

    fun rutas(): List<Ruta> = listOf(
        GeoUtils.calcularRuta(listOf(1L, 3L, 4L, 5L, 2L).map(::rec), MedioTraslado.A_PIE, true,
            nombre = "Ruta Fundacional", id = 1, oficial = true,
            descripcion = "Templos históricos en torno a la Plaza de Armas."),
        GeoUtils.calcularRuta(listOf(6L, 7L, 8L).map(::rec), MedioTraslado.TRANSPORTE, true,
            nombre = "Ruta Poniente", id = 2, oficial = true,
            descripcion = "Patrimonio menos conocido hacia el poniente de Santiago."),
        GeoUtils.calcularRuta(listOf(10L, 11L, 12L).map(::rec), MedioTraslado.AUTO, false,
            nombre = "Ruta Periférica Sur", id = 3, oficial = true,
            descripcion = "Recintos fuera del centro: Maipú y Puente Alto."),
    )

    fun visitas(): List<Visita> {
        val ahora = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0)
        val c = rec(1)
        return listOf(
            Visita(1, c.id, c.nombre, 3, "Docente Demo", "Colegio Ficticio N°1",
                Fechas.iso(ahora.plusDays(5).withHour(10)), 30, "Curso de 2° medio", true,
                EstadoVisita.PENDIENTE, estadoAsignacion = EstadoAsignacion.SOLICITADO,
                latitud = c.latitud, longitud = c.longitud),
            Visita(2, c.id, c.nombre, 3, "Docente Demo", "Colegio Ficticio N°1",
                Fechas.iso(ahora.plusDays(9).withHour(11)), 25, null, true,
                EstadoVisita.ACEPTADA, guiaId = 1, guiaNombre = "Guía Demo",
                estadoAsignacion = EstadoAsignacion.PENDIENTE_CONFIRMACION,
                latitud = c.latitud, longitud = c.longitud),
        )
    }
}
