package com.progetto.ecommerce.FunzioniUtili

import android.R
import android.content.Context
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.SearchView
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity

fun setupBarraRicerca (
    context: Context,
    spinner: Spinner,
    searchView: SearchView,
    subCategories: Array<String>,
    onSearchTextChanged: (String) -> Unit,
    onSpinnerItemSelected: (String) -> Unit
) {
    // Aggiungi la voce "Tutto" all'inizio delle sottocategorie
    val tutteLeCategorie = arrayOf("Tutto") + subCategories

    // Configura lo spinner con le sottocategorie, includendo "Tutto"
    val spinnerAdapter = ArrayAdapter(context, R.layout.simple_spinner_item, tutteLeCategorie)
    spinner.adapter = spinnerAdapter

    // Imposta la selezione dello spinner su "Tutto"
    spinner.setSelection(0)

    // Imposta il listener per il cambio di selezione nello spinner
    spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {

        override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
            // Se viene selezionata la voce "Tutto", mostra tutti gli elementi nella lista
            if(position == 0){
                onSpinnerItemSelected("Tutto")
            } else {
                // Altrimenti, filtra la lista in base alla sottocategoria selezionata
                val selectedSubCategory = subCategories[position - 1] // Sottrai 1 per compensare l'aggiunta di "Tutto" alla lista
                onSpinnerItemSelected(selectedSubCategory)
            }

            // Esegui il filtro anche quando viene selezionata una sottocategoria
            val searchText = searchView.query.toString()
            onSearchTextChanged(searchText)
        }
        override fun onNothingSelected(parent: AdapterView<*>?) {
            // Altrimenti non fare nulla
        }
    }

    // Configura la SearchView
    searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
        override fun onQueryTextSubmit(query: String): Boolean {
            return false
        }
        override fun onQueryTextChange(newText: String): Boolean {
            onSearchTextChanged(newText)
            return true
        }
    })
}