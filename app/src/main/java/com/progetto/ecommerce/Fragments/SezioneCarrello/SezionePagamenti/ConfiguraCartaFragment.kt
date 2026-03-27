package com.progetto.ecommerce.Fragments.SezioneCarrello.SezionePagamenti

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.progetto.ecommerce.R
import com.progetto.ecommerce.databinding.FragmentConfiguraCartaBinding


class ConfiguraCartaFragment : Fragment() {

    private var _binding: FragmentConfiguraCartaBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentConfiguraCartaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSalvaCarta.setOnClickListener {
            val numeroCarta = binding.etNumeroCarta.text.toString().trim()
            val intestatarioCarta = binding.etNomeIntestatario.text.toString().trim()
            val scadenzaCarta = binding.etDataScadenzaCarta.text.toString().trim()
            val cvvCarta = binding.etCVV.text.toString().trim()


            Log.d("ConfiguraCartaFragment", "Numero Carta: $numeroCarta, Intestatario: $intestatarioCarta, Scadenza: $scadenzaCarta, CVV: $cvvCarta")

            val controlloCarta = checkDatiCarta(numeroCarta, intestatarioCarta, scadenzaCarta, cvvCarta)
            if (controlloCarta) {
                val sharedPreferences = requireActivity().getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
                val editor = sharedPreferences.edit()
                editor.putString("numeroCarta", numeroCarta)
                editor.apply()
                showToast("Carta registrata con successo!")
            }
        }

        binding.btnTornaAlCarrello.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    private fun checkDatiCarta(numCarta: String, intestatario: String, scadenza: String, cvv: String): Boolean {
        Log.d("ConfiguraCartaFragment", "checkDatiCarta - Numero Carta: $numCarta, Intestatario: $intestatario, Scadenza: $scadenza, CVV: $cvv")

        // Controllo se i campi sono vuoti
        if (intestatario.isBlank() || numCarta.isBlank() || scadenza.isBlank() || cvv.isBlank()) {
            showToast("Assicurati di aver compilato tutti i campi")
            return false
        }
        // Controllo la lunghezza dei campi
        if (numCarta.length != 16 || scadenza.length != 5 || cvv.length != 3) {
            showToast("Assicurati che la lunghezza dei dati sia corretta")
            return false
        }

        // Controllo data scadenza (formato MM/AA)
        val (mese, anno) = scadenza.split("/") //split è una funzione che divide una stringa in un array di sottostringhe basandosi sul carattere /, . Il risultato è un elenco di sottostringhe del tipo [mese, anno]
        if (mese.toInt() !in 1..12 || anno.toInt() !in 24..35) { // Se il mese non è compreso tra 1 e 12 oppure l'anno  non è compreso tra 24 e 30 (cioè tra il 2024 ed il 2035) allora la data di scadenza non è valida e viene mostrato un messaggio di errore
            showToast("Inserisci una data di scadenza valida nel formato MM/AA")
            return false
        }
        return true // Se i controlli precedenti non vengono soddisfatti, allora il formato dei campi è corretto
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}