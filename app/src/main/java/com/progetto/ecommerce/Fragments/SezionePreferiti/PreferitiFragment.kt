package com.progetto.ecommerce.Fragments.SezionePreferiti

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager

import com.progetto.ecommerce.Activities.Dettagli.DettagliArticolo

import com.progetto.ecommerce.DataClasses.Articolo

import com.progetto.ecommerce.ViewModels.ArticoloViewModel

import com.progetto.ecommerce.databinding.FragmentPreferitiBinding


class PreferitiFragment : Fragment(), PreferitiAdapter.OnItemClickListener,
    PreferitiAdapter.OnRemoveItemClickListener {

    private var _binding: FragmentPreferitiBinding? = null
    private val binding get() = _binding!!
    private val articoloViewModel: ArticoloViewModel by viewModels()
    private lateinit var preferitiAdapter: PreferitiAdapter



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPreferitiBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        super.onViewCreated(view, savedInstanceState)

        preferitiAdapter = PreferitiAdapter(this, this)

        //Mi assicuro che la recyclerView non sia nulla
        binding.preferitiListRecyclerView?.apply{
            layoutManager = LinearLayoutManager(context)
            adapter = preferitiAdapter
        }

        // Osservo i dati del viewModel e se articoli è non nullo, il blocco let viene eseguito
        articoloViewModel.preferiti.observe(viewLifecycleOwner) { articoli ->
            articoli?.let {
                preferitiAdapter.setArticoli(articoli) // Aggiorna l'interfaccia utente con la lista aggiornata degli articoli nei preferiti

                // Log for debugging
                println("Preferiti aggiornati: $articoli")
            }
        }
    }



    override fun onItemClick(articolo: Articolo) {
        // Avvia l'Activity Dettagli per mostrare i dettagli dell'articolo selezionato
        val intent = Intent(requireContext(), DettagliArticolo::class.java)
        intent.putExtra("articolo_preferito", articolo)
        intent.putExtra("categoria", "Preferiti")
        startActivity(intent)
    }

    override fun onRemoveItemClick(articolo: Articolo) {
        // Rimuovi l'articolo dalla lista dei preferiti
        articoloViewModel.update(articolo.copy(isPreferito = false))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}