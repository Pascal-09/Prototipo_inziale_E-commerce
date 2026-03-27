package com.progetto.ecommerce.DataClasses

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Ordine(
    //var idProdotto:Int,
    var idOrdine: String, //Era string, modificato in Int
    var idAcquirente: Int,
    var dataConsegna: String,
    var indirizzoOrdine: String,
    var dataAcquisto: String,
    var corriereOrdine: String,
    var qtaSingoloProdotto: Int,
    var oggettoOrdinato : Articolo,
    val statusSpedizione: String) : Parcelable
