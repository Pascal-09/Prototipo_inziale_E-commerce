package com.progetto.ecommerce.ViewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.progetto.ecommerce.DataClasses.ArticoloInCarrello
import com.progetto.ecommerce.RoomDBMS.ArticoloDatabase
import com.progetto.ecommerce.RoomDBMS.RoomCarrello.CarrelloRepository
import kotlinx.coroutines.launch



class CarrelloViewModel(application: Application): AndroidViewModel(application) {
    private val repository: CarrelloRepository
    val elementiCarrello: LiveData<List<ArticoloInCarrello>>

    private val _parzialeCarrello = MutableLiveData<Float>()
    val parzialeCarrello: LiveData<Float>
        get() = _parzialeCarrello

    private val _totaleCarrello = MutableLiveData<Float>()
    val totaleCarrello: LiveData<Float>
        get() = _totaleCarrello

    init {
        val carrelloDao = ArticoloDatabase.getDatabase(application).carrelloDao()
        repository = CarrelloRepository(carrelloDao)
        elementiCarrello = repository.listaArticoliInCarrello

        // Calcola il totale del carrello quando cambiano gli articoli nel carrello
        elementiCarrello.observeForever { articoliInCarrello ->
            calcolaTotale(articoliInCarrello)
            calcolaParziale(articoliInCarrello)
        }
    }

    fun insertCart(item: ArticoloInCarrello) = viewModelScope.launch {
        repository.insertArticoloInCarrello(item)
    }

    fun updateCart(item: ArticoloInCarrello) = viewModelScope.launch {
        repository.updateArticoloInCarrello(item)
    }

    fun removeCart(item: ArticoloInCarrello) = viewModelScope.launch {
        repository.removeArticoloInCarrello(item)
    }

    private fun calcolaTotale(articoliInCarrello: List<ArticoloInCarrello>) {
        var totale = 0f
        for (articoloInCarrello in articoliInCarrello) {
            totale += articoloInCarrello.articolo.prezzo * articoloInCarrello.quantita
        }
        // Aggiungi eventuali costi aggiuntivi, ad esempio costi di spedizione
        totale += 10.0f // Esempio di costo di spedizione fisso
        _totaleCarrello.value = totale
    }

    private fun calcolaParziale(articoliInCarrello: List<ArticoloInCarrello>) {
        var parziale = 0f
        for (articoloInCarrello in articoliInCarrello) {
            parziale += articoloInCarrello.articolo.prezzo * articoloInCarrello.quantita
        }
        _parzialeCarrello.value = parziale
    }

    fun svuotaCarrello() {
        viewModelScope.launch {
            repository.deleteArticoliInCarrello()
        }
    }
}



