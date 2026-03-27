package com.progetto.ecommerce.DataClasses

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.progetto.ecommerce.FunzioniUtili.CarrelloConverters
import kotlinx.parcelize.Parcelize


//Room non supporta la memorizzazione diretta di oggetti complessi, quindi si deve convertire la lista di Articoli con un typeConverte
@Parcelize
@Entity(tableName = "carrello")
@TypeConverters(CarrelloConverters::class)

data class Carrello(
    @PrimaryKey val idCarrello: String,
    val listaProdotti: List<ArticoloInCarrello>
): Parcelable //Necessario per passarlo come dato extra all'intent del fragmentCarrello
