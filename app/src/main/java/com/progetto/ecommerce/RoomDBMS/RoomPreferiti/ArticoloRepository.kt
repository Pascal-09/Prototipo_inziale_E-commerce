package com.progetto.ecommerce.RoomDBMS.RoomPreferiti

import androidx.lifecycle.LiveData
import com.progetto.ecommerce.DataClasses.Articolo
import com.progetto.ecommerce.RoomDBMS.RoomPreferiti.ArticoloDao

class ArticoloRepository (private val articoloDao: ArticoloDao) {

    val preferiti: LiveData<List<Articolo>> = articoloDao.getPreferiti()

    suspend fun insert (articolo: Articolo){
        articoloDao.insert(articolo)
        // Log for debugging
        println("Articolo inserito: $articolo")
    }

    suspend fun update (articolo: Articolo){
        articoloDao.update(articolo)
        // Log for debugging
        println("Articolo aggiornato: $articolo")
    }
}