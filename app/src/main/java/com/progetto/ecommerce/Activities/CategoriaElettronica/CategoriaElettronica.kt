package com.progetto.ecommerce.Activities.CategoriaElettronica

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
import com.progetto.ecommerce.Activities.HomePage
import com.progetto.ecommerce.DataClasses.Articolo
import com.progetto.ecommerce.FunzioniUtili.setupBarraRicerca
import com.progetto.ecommerce.R
import com.progetto.ecommerce.databinding.ActivityCategoriaElettronicaBinding
import com.progetto.ecommerce.databinding.LayoutCustomBarraDiRicercaBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale

//L'activity deve implementare l'interfaccia OnclickListener di ElettronicaAdapter
class CategoriaElettronica : AppCompatActivity(), ElettronicaAdapter.OnClickListener {

    private lateinit var bindingRicerca: LayoutCustomBarraDiRicercaBinding
    private lateinit var binding: ActivityCategoriaElettronicaBinding
    private lateinit var recyclerViewElettro: RecyclerView
    private var listaElettronica = ArrayList<Articolo>()
    private lateinit var adapter: ElettronicaAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityCategoriaElettronicaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Assegna il binding per la barra di ricerca
        bindingRicerca = LayoutCustomBarraDiRicercaBinding.inflate(layoutInflater)

        // Imposta la RecyclerView
        setupRecyclerViewElettronica()

        // Imposta la barra di ricerca
        setupBarraDiRicercaElettronica()

        // Inizializza la UI della categoria elettronica
        initUIElettronica()
    }


    private fun initUIElettronica() {
        //torno indietro all'actvity di homepage
        binding.btnIndietroElettronica.setOnClickListener{
            val i = Intent(this, HomePage::class.java)
            startActivity(i)
        }
    }

    private fun setupRecyclerViewElettronica() {
        val layoutManager = LinearLayoutManager(this)
        recyclerViewElettro = binding.recyclerViewElettronica
        recyclerViewElettro.layoutManager = layoutManager
        recyclerViewElettro.setHasFixedSize(true)
        listaElettronica = readJsonFromServer()
        adapter = ElettronicaAdapter(listaElettronica)
        adapter.setOnclickListener(this)
        recyclerViewElettro.adapter = adapter
    }

    /* Imposta il listener per il click sugli elementi della lista
    Avvia l'Activity di dettaglio dell'articolo e passa i dati necessari tramite Intent*/

    override fun onClick(position: Int, articoloElettronica: Articolo){

        val i = Intent (this, DettagliArticolo::class.java) //PASSAGGIO A NUOVA ACTIVITY DETTAGLI
        i.putExtra("articolo_elettronica_selezionato", articoloElettronica) // Passo l'oggetto articolo elettronica cliccato all'Activity dei dettagli:
        i.putExtra("categoria", "Elettronica") // Passo la macrocategoria dell'oggetto cliccato
        startActivity(i) //Non termino activity corrente perché da dettagli dovrei poter tornare indietro
    }

    // Carica e popola la lista di articoli in formato JSON dal server (estraendo solo gli articoli di ambito elettronica)

    fun readJsonFromServer() : ArrayList<Articolo>
    {
        val lista = ArrayList<Articolo>()
        Retrofit(applicationContext).retrofit.get_items_by_cat("Elettronica").enqueue(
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

    private fun setupBarraDiRicercaElettronica() {
        // Ottieni riferimenti agli elementi della barra di ricerca inclusa
        val spinnerCustom = findViewById<Spinner>(R.id.spinnerCustom)
        val searchViewCustom = findViewById<android.widget.SearchView>(R.id.searchViewCustom)

        // Definisco le sottocategorie e richiamo la funzione setupBarraDiRicerca
        val sottoCategoria = arrayOf("Telefonia", "Computer", "Smartwatch", "Tablet", "Cuffie")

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
            listaElettronica.filter { articolo ->
                articolo.nomeProdotto.toLowerCase(Locale.ROOT).contains(searchText.toLowerCase(Locale.ROOT))
            }
        } else if (selectedCategory == "Tutto") {
            // Se è stata selezionata la voce "Tutto", mostra tutti gli elementi della lista
            listaElettronica
        } else if (selectedCategory.isNotBlank()) {
            // Altrimenti, filtra in base alla sottocategoria selezionata
            listaElettronica.filter { articolo ->
                articolo.sottocategoriaProdotto.equals(selectedCategory, ignoreCase = true)
            }
        } else {
            // Se non è stato immesso del testo e non è stata selezionata una sottocategoria, mostra tutti gli elementi della lista
            listaElettronica
        }

        // Aggiorna la RecyclerView con la lista filtrata
        adapter.setFilteredListElettro(filteredList)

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