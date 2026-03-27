package com.progetto.ecommerce.Fragments.SezioneCarrello
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.progetto.ecommerce.Activities.GeoLocalizzazione
import com.progetto.ecommerce.databinding.FragmentConfiguraIndirizzoBinding


class ConfiguraIndirizzoFragment : Fragment() {

    private var _binding: FragmentConfiguraIndirizzoBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentConfiguraIndirizzoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSalvaIndirizzo.setOnClickListener {
            val via = binding.etVia.text.toString().trim()
            val citta = binding.etCitta.text.toString().trim()
            val controlloIndirizzo = controllaDatiIndirizzo(via, citta)

            if (controlloIndirizzo) {
                salvaViaNellePreferenze(via)
                mostraToast("Indirizzo registrato con successo!")
            }
        }

        binding.btnBackToCarrello.setOnClickListener {
            parentFragmentManager.popBackStack()  // Ritorna al fragment precedente
        }

        binding.btnScegliPosizione.setOnClickListener {
            val i = Intent(requireContext(), GeoLocalizzazione::class.java)
            startActivity(i)
        }
    }

    private fun controllaDatiIndirizzo(via: String, citta: String): Boolean {
        if (via.isBlank() || citta.isBlank()) {
            mostraToast("Assicurati di aver compilato tutti i campi")
            return false
        }
        return true
    }

    private fun mostraToast(messaggio: String) {
        Toast.makeText(requireContext(), messaggio, Toast.LENGTH_SHORT).show()
    }

    // Quando il fragment viene ricreato, recupero dalle sharedPreferences l'indirizzo ottenuto dalla posizione corrente ed imposto gli editText
    override fun onResume() {
        super.onResume()
        val sharedPreferences = requireActivity().getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val posizioneCorrente = sharedPreferences?.getString("indirizzoCorrente", null)

        // Se l'indirizzo corrente non è nullo, allora posso configurare gli editText
        if (!posizioneCorrente.isNullOrEmpty()){
            // L'indirizzo recuperato tramite sharedPreferences dalla geoLocalizzazione deve essere formattato correttamente per popolare i singoli editText del fragment
            // Da questo indirizzo devo estrarre le informazioni necessarie per popolare gli editText

            // Step 1: Splitto la stringa attraverso virgole
            val parts = posizioneCorrente.split(",") // Via Pippo Pluto, 5, 90234 Roma RO

            // Step 2: Extraggo le parti di interesse
            val via = parts[0].trim() // "Via Pippo Pluto"
            val numeroCivico = parts[1].trim() // "5"

            // Concateno le stringhe di indice 0 ed 1
            val viaConcatenata = via + " " + numeroCivico
            val cittaCorrente = parts[2].trim() // "CA 94043"

            // Step 3: Estraggo il CAP dallo stato cap
            //val capCorrente = statoCapCorrente[1] // "94043"

            // Stampa la posizione rilevata
            //showToast("La tua posizione è: $posizioneCorrente")
            // Step 4: Popolo i campi degli editText
            binding.etVia.setText(viaConcatenata)
            binding.etCitta.setText(cittaCorrente)

            // Step 5: Salvo la via estratta dalla posizione corrente nelle sharedPreferences
            salvaViaNellePreferenze(viaConcatenata)
        }
    }

    private fun salvaViaNellePreferenze(via: String) {
        val sharedPreferences = requireActivity().getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putString("indirizzoSped", via) // Salva la via, sia essa inserita manualmente o rilevata attraverso la posizione
        editor.apply()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}