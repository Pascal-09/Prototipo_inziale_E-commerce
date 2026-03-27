package com.progetto.ecommerce.FunzioniUtili

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.progetto.ecommerce.DataClasses.Articolo

class ArticoloConverters {
    @TypeConverter
    fun fromArticoloToJson(articolo: Articolo): String {
        return Gson().toJson(articolo)
    }

    @TypeConverter
    fun fromJsonToArticolo(json: String): Articolo {
        val type = object : TypeToken<Articolo>() {}.type
        return Gson().fromJson(json, type)
    }
}