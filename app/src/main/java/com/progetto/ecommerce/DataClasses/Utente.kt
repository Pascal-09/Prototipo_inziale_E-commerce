package com.progetto.ecommerce.DataClasses

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Utente(var idUtente : String,
                  var username : String,
                  var nome : String,
                  var cognome : String,
                  var email: String,
                  var numero : String?,
                  var indirizzo : String,
                  var password : String?) : Parcelable
