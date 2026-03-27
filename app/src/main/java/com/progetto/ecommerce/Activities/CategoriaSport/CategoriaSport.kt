package com.progetto.ecommerce.Activities.CategoriaSport

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.progetto.ecommerce.Retrofit
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.progetto.ecommerce.Activities.Dettagli.DettagliArticolo
import com.progetto.ecommerce.FunzioniUtili.setupBarraRicerca
import com.progetto.ecommerce.Activities.HomePage
import com.progetto.ecommerce.DataClasses.Articolo
import com.progetto.ecommerce.R
import com.progetto.ecommerce.databinding.ActivityCategoriaSportBinding
import com.progetto.ecommerce.databinding.LayoutCustomBarraDiRicercaBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale

class CategoriaSport : AppCompatActivity(), SportAdapter.OnClickListener {
    private lateinit var bindingRicerca: LayoutCustomBarraDiRicercaBinding
    private lateinit var binding: ActivityCategoriaSportBinding
    private lateinit var recyclerViewSport: RecyclerView
    private lateinit var adapter: SportAdapter
    private var listaSport = ArrayList<Articolo>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityCategoriaSportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        bindingRicerca = LayoutCustomBarraDiRicercaBinding.inflate(layoutInflater)

        setupRecyclerViewSport()
        setupBarraDiRicercaSport()
        initUISport()
    }

    private fun initUISport(){
        binding.btnIndietroSport.setOnClickListener{
            val i = Intent(this, HomePage::class.java)
            startActivity(i)
        }
    }

    private fun setupRecyclerViewSport(){
        val layoutManager = LinearLayoutManager(this)
        recyclerViewSport = binding.recyclerViewSport
        recyclerViewSport.layoutManager = layoutManager
        recyclerViewSport.setHasFixedSize(true)
        listaSport = readJsonFromServer()
        adapter = SportAdapter(listaSport)
        adapter.setOnClickListener(this)
        recyclerViewSport.adapter = adapter
    }

    override fun onClick(position: Int, articoloSport: Articolo){
        val i = Intent(this, DettagliArticolo::class.java)
        i.putExtra("articolo_sport_selezionato", articoloSport)
        i.putExtra("categoria", "Sport")
        startActivity(i)
    }


    // Carica e popola la lista di articoli di sport dal file JSON (estraendo solo gli articoli di ambito Sport)

    fun readJsonFromServer() : ArrayList<Articolo>
    {
        val lista = ArrayList<Articolo>()
        Retrofit(applicationContext).retrofit.get_items_by_cat("Sport").enqueue(
            object : Callback<JsonArray>
            {
                override fun onResponse(call: Call<JsonArray>?, response: Response<JsonArray>?) {
                    if(response!!.isSuccessful)
                    {
                        val result = response.body()
                        for (i in result) {
                            val item = i as JsonObject

                            val id = item.get("id").asInt
                            val imgUrl = item.get("imgUrl").asString
                            val nomeProdotto = item.get("nomeProdotto").asString
                            val prezzo = item.get("prezzo").asFloat
                            val descrizione = item.get("descrizione").asString
                            val cat = item.get("cat").asString
                            val subcat = item.get("subcat").asString
                            val seller = item.get("seller").asString
                            val numRecensioni = item.get("numRecensioni").asInt
                            val valutaz = item.get("valutaz").asFloat

                            Log.i("Element", "${id} - ${imgUrl} - ${nomeProdotto} - ${prezzo} - ${cat}")//per vedere se ha caricato i dati

                            lista.add(Articolo(id, imgUrl, nomeProdotto, prezzo, descrizione, cat, subcat, seller, numRecensioni, false, valutaz))
                        }
                    }
                }

                override fun onFailure(call: Call<JsonArray>?, t: Throwable?) {
                    Log.i("Response", t.toString())
                }
            }
        )
        return lista
    }

    private fun setupBarraDiRicercaSport() {
        // Ottieni riferimenti agli elementi della barra di ricerca inclusa
        val spinnerCustom = findViewById<Spinner>(R.id.spinnerCustom)
        val searchViewCustom = findViewById<android.widget.SearchView>(R.id.searchViewCustom)

        // Definisco le sottocategorie e richiamo la funzione setupBarraDiRicerca
        val sottoCategoria = arrayOf("Fitness", "Campeggio", "Calcio", "Basket", "Palestra")

        // Richiama la funzione di utilità per configurare la barra di ricerca

        setupBarraRicerca(this, spinnerCustom, searchViewCustom, sottoCategoria,
            { newText ->
                // Gestione del cambio del testo nella SearchView
                // Esegui il filtro basato sul testo nella SearchView
                filterCategoryList(newText, spinnerCustom.selectedItem.toString())
            },
            { selectedCategory ->
                // Gestione della selezione nello Spinner
                // Esegui il filtro basato sulla sottocategoria selezionata nello Spinner
                filterCategoryList(searchViewCustom.query.toString(), selectedCategory)
            }
        )
    }

    private fun filterCategoryList(searchText: String, selectedCategory: String) {
        // Filtra la lista degli articoli in base al testo di ricerca e alla sottocategoria selezionata
        val filteredList = if (searchText.isNotBlank()) {
            // Se è stato immesso del testo nella SearchView, filtra in base al testo
            listaSport.filter { articolo ->
                articolo.nomeProdotto.toLowerCase(Locale.ROOT).contains(searchText.toLowerCase(
                    Locale.ROOT))
            }
        } else if (selectedCategory == "Tutto") {
            // Se è stata selezionata la voce "Tutto", mostra tutti gli elementi della lista
            listaSport
        } else if (selectedCategory.isNotBlank()) {
            // Altrimenti, filtra in base alla sottocategoria selezionata
            listaSport.filter { articolo ->
                articolo.sottocategoriaProdotto.equals(selectedCategory, ignoreCase = true)
            }
        } else {
            // Se non è stato immesso del testo e non è stata selezionata una sottocategoria, mostra tutti gli elementi della lista
            listaSport
        }

        // Aggiorna la RecyclerView con la lista filtrata
        adapter.setFilteredListSport(filteredList)

        // Verifica se la lista filtrata è vuota e mostra un Toast se necessario
        if (filteredList.isEmpty()) {
            showToastNoResults()
        } else {
            // Nasconde il Toast se la lista filtrata non è vuota
            toastShown = false
        }
    }

    private var lastQueryText: String? = null
    private var toastShown = false

    private fun showToastNoResults() {
        // Verifica se l'ultima query è ancora quella attuale (utente ha smesso di digitare) e se il Toast non è stato ancora mostrato
        if (!toastShown && lastQueryText == bindingRicerca.searchViewCustom.query.toString()) {
            // Mostra il Toast solo se l'utente ha smesso di digitare e la lista filtrata è vuota
            Toast.makeText(this, "Nessun risultato trovato", Toast.LENGTH_SHORT).show()
            toastShown = true // Imposta il flag per indicare che il Toast è stato mostrato
        }
    }
}