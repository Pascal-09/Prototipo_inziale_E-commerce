package com.progetto.ecommerce.Fragments.SezioneProfilo.SezioniOrdini

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.progetto.ecommerce.FunzioniUtili.setupBarraRicerca
import com.progetto.ecommerce.DataClasses.Ordine
import com.progetto.ecommerce.R
import com.progetto.ecommerce.databinding.FragmentMieiOrdiniBinding
import com.progetto.ecommerce.databinding.LayoutCustomBarraDiRicercaBinding
import java.util.Locale


class MieiOrdiniFragment : Fragment(), OrdiniAdapter.OnItemClickListener {

    private lateinit var progressBar: ProgressBar
    private lateinit var bindingRicerca: LayoutCustomBarraDiRicercaBinding
    private var _binding: FragmentMieiOrdiniBinding? = null
    private val binding get() = _binding!!
    private lateinit var recyclerViewOrdini: RecyclerView
    private var listaOrdini = ArrayList<Ordine>()
    private lateinit var ordiniAdapter: OrdiniAdapter


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentMieiOrdiniBinding.inflate(inflater, container, false)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Trova la progressBar
        bindingRicerca = LayoutCustomBarraDiRicercaBinding.bind(view.findViewById(R.id.barra_ricerca_ordini))
        progressBar = view.findViewById(R.id.progressBarOrdini)
        setupRecyclerViewOrdini()
        setupBarraDiRicercaOrdini()
        initUIOrdini()
        popolaOrdini()
    }


    private fun initUIOrdini() {
        // Torno indietro al fragment Profilo
        binding.btnIndietroFragmProfilo.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    private fun setupRecyclerViewOrdini() {
        val layoutManager = LinearLayoutManager(context)
        recyclerViewOrdini = binding.recyclerViewOrdini
        recyclerViewOrdini.layoutManager = layoutManager
        recyclerViewOrdini.setHasFixedSize(true)
        ordiniAdapter = OrdiniAdapter(listaOrdini, this)
        recyclerViewOrdini.adapter = ordiniAdapter
    }

    // DEFINIZIONE FUNZIONI NECESSARIE PER LEGGERE IL JSON
    object Utils {

        fun readJsonFromAssets(context: Context, fileName: String): String {
            return context.assets.open(fileName).bufferedReader().use { it.readText() }
        }

        fun parseJsonToModel(jsonString: String): ArrayList<Ordine> {
            val gson = Gson()
            val jsonObject = gson.fromJson(jsonString, JsonObject::class.java)
            val jsonArray = jsonObject.getAsJsonArray("ordini")
            return gson.fromJson(jsonArray, object : TypeToken<ArrayList<Ordine>>() {}.type)
        }
    }


    private fun popolaOrdini() {
        // Mostra la ProgressBar e nascondi la RecyclerView
        progressBar.visibility = View.VISIBLE
        binding.recyclerViewOrdini.visibility = View.GONE

        val jsonString = Utils.readJsonFromAssets(requireActivity(), "ordini.json")
        listaOrdini.clear()
        listaOrdini.addAll(Utils.parseJsonToModel(jsonString))
        ordiniAdapter.notifyDataSetChanged()

        // Ritarda il caricamento della lista per 2 secondi
        val timeOut: Long = 2000
        Handler(Looper.getMainLooper()).postDelayed({
            // Nascondi la ProgressBar e mostra il RecyclerView
            progressBar.visibility = View.GONE
            binding.recyclerViewOrdini.visibility = View.VISIBLE
            // Imposta l'adapter alla RecyclerView
            setupRecyclerViewOrdini()
        }, timeOut)
    }

    private fun setupBarraDiRicercaOrdini() {
        // Ottieni riferimenti agli elementi della barra di ricerca inclusa
        val spinnerCustom = bindingRicerca.spinnerCustom
        val searchViewCustom = bindingRicerca.searchViewCustom

        // Definisci le sottocategorie
        val categorie = arrayOf("Elettronica", "Arredamento", "Sport", "Svago", "Benessere", "Cucina")

        // Richiama la funzione di utilità per configurare la barra di ricerca
        setupBarraRicerca(requireActivity(), spinnerCustom, searchViewCustom, categorie,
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
        Log.d("MieiOrdiniFragment", "Filtering category list. Search text: $searchText, Selected category: $selectedCategory")

        // Filtra la lista degli ordini in base al testo di ricerca e alla categoria selezionata
        val filteredList = if (searchText.isNotBlank()) {
            // Se è stato immesso del testo nella SearchView, filtra in base al testo
            listaOrdini.filter { ordine ->
                ordine.oggettoOrdinato.nomeProdotto.toLowerCase(Locale.ROOT).contains(searchText.toLowerCase(
                    Locale.ROOT))
            }.toMutableList()
        } else if (selectedCategory == "Tutto") {
            // Se è stata selezionata la voce "Tutto", mostra tutti gli elementi della lista
            listaOrdini.toMutableList()
        } else {
            // Filtra in base alla categoria selezionata
            listaOrdini.filter { ordine ->
                ordine.oggettoOrdinato.categoriaProdotto.equals(selectedCategory, ignoreCase = true)
            }.toMutableList()
        }

        // Aggiorna la RecyclerView con la lista filtrata
        ordiniAdapter.setFilteredListOrdini(filteredList)

        // Verifica se la lista filtrata è vuota e mostra un Toast se necessario
        if (filteredList.isEmpty()) {
            Log.d("MieiOrdiniFragment", "Filtered list is empty.")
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
            Toast.makeText(requireContext(), "Nessun risultato trovato", Toast.LENGTH_SHORT).show()
            toastShown = true // Imposta il flag per indicare che il Toast è stato mostrato
        }
    }



    private fun saveOrdersToJson() {
        val json = Gson().toJson(listaOrdini)
        requireContext().openFileOutput("ordini.json", Context.MODE_PRIVATE).use {
            it.write(json.toByteArray())
        }
        Log.d("MieiOrdiniFragment", "Lista degli ordini salvata correttamente nel file JSON")
    }


    // Avvia l'Activity Dettagli dell'ordine per mostrare i dettagli dell'ordine selezionato passando l'oggetto cliccato all'activity dettagli
    override fun onItemClick(ordine: Ordine) {
        val intent = Intent(requireContext(), DettagliOrdini::class.java)
        intent.putExtra("ordine_selezionato", ordine)
        startActivity(intent)
    }


    private fun removeOrderFromJson(ordine: Ordine) {
        val jsonString = Utils.readJsonFromAssets(requireActivity(), "ordini.json")
        val ordiniJson = Utils.parseJsonToModel(jsonString)
        ordiniJson.remove(ordine)
        val updatedJson = Gson().toJson(ordiniJson) // Converti la lista aggiornata in formato JSON
        requireContext().openFileOutput("ordini.json", Context.MODE_PRIVATE).use {
            it.write(updatedJson.toByteArray())
        }
        Log.d("MieiOrdiniFragment", "Ordine rimosso dal file JSON")
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onResume() {
        super.onResume()
        Log.d("MieiOrdiniFragment", "onResume() chiamato")

        // Carica la lista degli ordini dal file JSON
        val jsonString = Utils.readJsonFromAssets(requireActivity(), "ordini.json")
        val ordiniJson = Utils.parseJsonToModel(jsonString)

        Log.d("MieiOrdiniFragment", "Lista degli ordini in memoria: $ordiniJson")
        Log.d("MieiOrdiniFragment", "Lista degli ordini nel file JSON: $jsonString")


        // Controlla se ci sono elementi diversi tra le due liste
        val ordiniAggiornati = listaOrdini.filterNot { ordiniJson.contains(it) }

        if (ordiniAggiornati.isNotEmpty()) {
            // Se ci sono elementi diversi, aggiorna la lista e notifica l'adapter
            listaOrdini.clear()
            listaOrdini.addAll(ordiniJson)
            ordiniAdapter.notifyDataSetChanged()
            Log.d("MieiOrdiniFragment", "La lista degli ordini è stata aggiornata dal file JSON.")
        } else {
            Log.d("MieiOrdiniFragment", "La lista degli ordini è già aggiornata.")
        }
    }


}