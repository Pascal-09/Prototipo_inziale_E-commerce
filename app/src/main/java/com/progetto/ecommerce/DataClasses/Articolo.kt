package com.progetto.ecommerce.DataClasses

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.progetto.ecommerce.FunzioniUtili.ArticoloConverters
import kotlinx.parcelize.Parcelize

@Entity(tableName = "articoli")
@Parcelize
@TypeConverters(ArticoloConverters::class)

data class Articolo(
    @PrimaryKey var idProdotto : Int,
    val imgUrl: String,
    var nomeProdotto : String,
    var prezzo : Float,
    var descrizioneProdotto : String,
    var categoriaProdotto : String,
    var sottocategoriaProdotto : String,
    var venditoreProdotto : String,
    val numeroRecensioni: Int,
    var isPreferito: Boolean,
    val valutazioneStelle: Float) : Parcelable {
}


