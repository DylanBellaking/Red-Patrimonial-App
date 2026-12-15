package com.arzobispado.redpatrimonial.model

// Los nombres de las constantes coinciden con el backend (Gson los envía y recibe por nombre).

enum class Rol(val etiqueta: String) {
    TURISTA("Turista"), DOCENTE("Docente / Delegado"), ENCARGADO("Encargado de recinto"),
    GUIA("Guía voluntario"), ADMIN("Administrador de la Red")
}

enum class TipoRecinto(val etiqueta: String) {
    TEMPLO("Templo"), MUSEO("Museo"), COLEGIO("Colegio"), ARCHIVO("Archivo")
}

enum class EstadoRecinto(val etiqueta: String) {
    ABIERTO("Abierto"), CERRADO("Cerrado"), EN_CELEBRACION("En celebración")
}

enum class TipoEvento(val etiqueta: String) {
    CONCIERTO("Concierto"), EXPOSICION("Exposición"), LITURGIA("Litúrgico"), CULTURAL("Cultural")
}

enum class TipoAviso(val etiqueta: String) {
    INFORMATIVO("Informativo"), APERTURA_ESPECIAL("Apertura especial"),
    CIERRE_EXCEPCIONAL("Cierre excepcional"), ALERTA("Alerta")
}

enum class MedioTraslado(val etiqueta: String, val kmPorHora: Double) {
    A_PIE("A pie", 4.5), TRANSPORTE("Transporte público", 18.0), AUTO("Auto", 25.0)
}

enum class EstadoVisita(val etiqueta: String) {
    PENDIENTE("Pendiente"), ACEPTADA("Aceptada"), RECHAZADA("Rechazada"), CANCELADA("Cancelada")
}

enum class EstadoAsignacion(val etiqueta: String) {
    SIN_GUIA("Sin guía"), SOLICITADO("Guía solicitado"),
    PENDIENTE_CONFIRMACION("Pendiente de confirmación"), CONFIRMADA("Guía confirmado"),
    RECHAZADA("Guía rechazó")
}

enum class TipoFavorito { RECINTO, EVENTO, RUTA }
