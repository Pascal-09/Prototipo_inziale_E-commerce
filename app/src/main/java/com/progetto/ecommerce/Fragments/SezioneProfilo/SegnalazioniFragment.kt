package com.progetto.ecommerce.Fragments.SezioneProfilo

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.progetto.ecommerce.R
import com.progetto.ecommerce.databinding.FragmentSegnalazioniBinding

class SegnalazioniFragment : Fragment() {
    //Definisco le variabili di interesse
    private var _binding: FragmentSegnalazioniBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    //IMPLEMENTO DENTRO ONCREATEVIEW LA LOGICA DEI BOTTONI
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        _binding = FragmentSegnalazioniBinding.inflate(inflater, container, false)
        // Chiamo la funzione per inizializzare la UI (inclusa la logica dei bottoni)
        initUIFragmentSegnalazioni()
        return binding.root
    }

    private fun initUIFragmentSegnalazioni() {

        /* Per ogni elemento cliccabile che occorre nella schermata di visualizzazione informazioni Profilo
          definisco su quell'oggetto cliccabile un setOnClickListener per definirne il comportamento:
       */
        binding.segnalazioniTastoIndietro.setOnClickListener{
            // TORNO INDIETRO DAL FRAGMENT SEGNALAZIONI AL FRAGMENT PROFILO (rimuovendo l'ultimo fragment (ossia Segnalazioni) aggiunto al backstack)
            parentFragmentManager.popBackStack()
        }
        binding.btnInviaSegnalazione.setOnClickListener{

            Toast.makeText(requireContext(), "La segnalazione è stata inoltrata con successo", Toast.LENGTH_SHORT).show()
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}