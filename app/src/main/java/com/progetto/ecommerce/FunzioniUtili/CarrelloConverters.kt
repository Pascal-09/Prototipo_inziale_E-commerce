package com.progetto.ecommerce.FunzioniUtili

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.progetto.ecommerce.DataClasses.ArticoloInCarrello

class CarrelloConverters {
    @TypeConverter
    fun fromListToJson(lista: List<ArticoloInCarrello>): String {
        return Gson().toJson(lista)
    }

    @TypeConverter
    fun fromJsonToList(json: String): List<ArticoloInCarrello> {
        val type = object : TypeToken<List<ArticoloInCarrello>>() {}.type
        return Gson().fromJson(json, type)
    }
}