package com.arzobispado.redpatrimonial.model

import androidx.room.Entity

/** Favorito de la cuenta (CU-14): se guarda en el backend y se copia en Room. */
@Entity(tableName = "favoritos", primaryKeys = ["tipo", "refId"])
data class Favorito(
    val tipo: TipoFavorito,
    val refId: Long,
    val titulo: String,
    val subtitulo: String? = null,
    val creadoEn: Long = System.currentTimeMillis()
)
