package com.progetto.ecommerce.RoomDBMS.RoomCarrello

import androidx.lifecycle.LiveData
import com.progetto.ecommerce.DataClasses.ArticoloInCarrello


class CarrelloRepository(private val carrelloDao: CarrelloDao) {

    val listaArticoliInCarrello: LiveData<List<ArticoloInCarrello>> = carrelloDao.getAllArticoliInCarrello()

    suspend fun insertArticoloInCarrello(articoloInCarrello: ArticoloInCarrello){
        carrelloDao.inserisciNellArticoliInCarrello(articoloInCarrello)
    }

    suspend fun updateArticoloInCarrello(articoloInCarrello: ArticoloInCarrello){
        carrelloDao.aggiornaArticoloInCarrello(articoloInCarrello)
    }

    suspend fun removeArticoloInCarrello(articoloInCarrello: ArticoloInCarrello){
        carrelloDao.rimuoviDallArticoliInCarrello(articoloInCarrello)
    }

    suspend fun deleteArticoliInCarrello() {
        carrelloDao.svuotaArticoliInCarrello()
    }
}