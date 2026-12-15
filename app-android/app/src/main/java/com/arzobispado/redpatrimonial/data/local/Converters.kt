package com.arzobispado.redpatrimonial.data.local

import androidx.room.TypeConverter
import com.arzobispado.redpatrimonial.model.Parada
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Room solo guarda tipos simples (texto, números). Las listas se guardan como texto JSON con Gson.
 * Los enum (Rol, EstadoRecinto, etc.) Room ya los guarda por su nombre.
 */
class Converters {
    private val gson = Gson()

    @TypeConverter
    fun desdeListaTexto(lista: List<String>?): String = gson.toJson(lista ?: emptyList<String>())

    @TypeConverter
    fun aListaTexto(json: String?): List<String> =
        if (json.isNullOrBlank()) emptyList()
        else gson.fromJson(json, object : TypeToken<List<String>>() {}.type)

    @TypeConverter
    fun desdeListaIds(lista: List<Long>?): String = gson.toJson(lista ?: emptyList<Long>())

    @TypeConverter
    fun aListaIds(json: String?): List<Long> =
        if (json.isNullOrBlank()) emptyList()
        else gson.fromJson(json, object : TypeToken<List<Long>>() {}.type)

    @TypeConverter
    fun desdeParadas(lista: List<Parada>?): String = gson.toJson(lista ?: emptyList<Parada>())

    @TypeConverter
    fun aParadas(json: String?): List<Parada> =
        if (json.isNullOrBlank()) emptyList()
        else gson.fromJson(json, object : TypeToken<List<Parada>>() {}.type)
}
