package com.progetto.ecommerce.FunzioniUtili

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.progetto.ecommerce.DataClasses.ArticoloInCarrello

class ArticoloInCarrelloConverters {
    @TypeConverter
    fun fromArticoloInCarrelloToJson(articoloInCarrello: ArticoloInCarrello): String {
        return Gson().toJson(articoloInCarrello)
    }

    @TypeConverter
    fun fromJsonToArticoloInCarrello(json: String): ArticoloInCarrello {
        val type = object : TypeToken<ArticoloInCarrello>() {}.type
        return Gson().fromJson(json, type)
    }
}