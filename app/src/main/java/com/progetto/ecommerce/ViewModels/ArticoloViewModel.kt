package com.progetto.ecommerce.ViewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.progetto.ecommerce.DataClasses.Articolo
import com.progetto.ecommerce.RoomDBMS.ArticoloDatabase
import com.progetto.ecommerce.RoomDBMS.RoomPreferiti.ArticoloRepository
import kotlinx.coroutines.launch

class ArticoloViewModel (application: Application): AndroidViewModel(application) {

    private val repository: ArticoloRepository
    val preferiti: LiveData<List<Articolo>>

    init {
        val articoloDao = ArticoloDatabase.getDatabase(application).articoloDao()
        repository = ArticoloRepository(articoloDao)
        preferiti = repository.preferiti
    }

    fun insert(articolo: Articolo) = viewModelScope.launch {
        repository.insert(articolo)
        // Log for debugging
        println("Inserimento chiamato: $articolo")
    }

    fun update(articolo: Articolo) = viewModelScope.launch {
        repository.update(articolo)
        // Log for debugging
        println("Aggiornamento chiamato: $articolo")
    }
}