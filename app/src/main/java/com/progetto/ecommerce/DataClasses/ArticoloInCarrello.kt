package com.progetto.ecommerce.DataClasses

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.progetto.ecommerce.FunzioniUtili.ArticoloInCarrelloConverters

import com.progetto.ecommerce.FunzioniUtili.CarrelloConverters
import kotlinx.parcelize.Parcelize


@Entity(tableName = "articoli_in_carrello")
@Parcelize
@TypeConverters(ArticoloInCarrelloConverters::class)
data class ArticoloInCarrello(
    @PrimaryKey(autoGenerate = true) val id: Int = 0, // ID univoco per ogni elemento nel carrello
    val articolo:Articolo,
    var quantita: Int
):Parcelable
