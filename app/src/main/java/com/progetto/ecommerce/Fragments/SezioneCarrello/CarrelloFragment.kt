package com.progetto.ecommerce.Fragments.SezioneCarrello

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.progetto.ecommerce.DataClasses.ArticoloInCarrello
import com.progetto.ecommerce.DataClasses.Carrello

import com.progetto.ecommerce.Fragments.SezioneCarrello.SezionePagamenti.ConfiguraCartaFragment
import com.progetto.ecommerce.Fragments.SezioneCarrello.SezionePagamenti.Pagamento
import com.progetto.ecommerce.R
import com.progetto.ecommerce.ViewModels.CarrelloViewModel
import com.progetto.ecommerce.databinding.FragmentCarrelloBinding

class CarrelloFragment : Fragment(), CarrelloAdapter.OnCarrelloItemClickListener {
    private var _binding: FragmentCarrelloBinding? = null
    private val binding get() = _binding!!
    private lateinit var carrelloAdapter: CarrelloAdapter
    private val carrelloViewModel: CarrelloViewModel by viewModels()
    private lateinit var managerchild: FragmentManager //aggiunta per gestire i fragment figli


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        managerchild = parentFragmentManager
        _binding = FragmentCarrelloBinding.inflate(inflater, container, false)
        return binding.root
    }



    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        super.onViewCreated(view, savedInstanceState)
        carrelloAdapter = CarrelloAdapter(this)

        //Mi assicuro che la recyclerView non sia nulla
        binding.recyclerViewCarrello.apply{
            layoutManager = LinearLayoutManager(context)
            adapter = carrelloAdapter
        }

        // Osservo i dati del viewModel e se articoli è non nullo, il blocco let viene eseguito
        carrelloViewModel.elementiCarrello.observe(viewLifecycleOwner) { articoli ->
            articoli?.let {
                carrelloAdapter.setCarrello(articoli) // Aggiorna l'interfaccia utente con la lista aggiornata degli articoli nel carrello
                // Log for debugging
                println("Elementi nel carrello aggiornati: $articoli")
            }
        }

        // Osserva il totale dell'ordine e aggiorna la TextView corrispondente
        carrelloViewModel.totaleCarrello.observe(viewLifecycleOwner) { totale ->
            binding.tvValoreTotale.text = getString(R.string.formato_prezzo, totale)
            aggiornaRiepilogoOrdineSeNecessario()
        }
        // Osserva il parziale dell'ordine e aggiorna la Textview corrispondente
        carrelloViewModel.parzialeCarrello.observe(viewLifecycleOwner){parziale->
            binding.tvValoreParziale.text = getString(R.string.formato_prezzo, parziale)
            aggiornaRiepilogoOrdineSeNecessario()
        }

        binding.imgGoToPayMethod.setOnClickListener {
            configuraCarta()
        }

        binding.imgGoToAddress.setOnClickListener{
            configuraIndirizzo()
        }

        binding.btnOrdinaOra.setOnClickListener{
            pagaAdesso()
        }

        binding.btnSvuotaCarrello.setOnClickListener{
            carrelloViewModel.svuotaCarrello()
            showToast("Elementi rimossi dal carrello")
        }

        binding.btnRimuoviInfo.setOnClickListener{
            //Svuota il campo "numeroCarta" e "indirizzo "dalle SharedPreferences
            val sharedPreferences = activity?.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
            val editor = sharedPreferences?.edit()
            editor?.clear()
            editor?.apply()
            // Svuota le textView ripristinando il testo iniziale
            binding.tvCarta.text ="Carta"
            binding.tvIndirizzo.text ="Indirizzo"
            showToast("Informazioni rimosse")
        }
    }



    private fun configuraCarta(){
        val fragment = ConfiguraCartaFragment()
        managerchild.beginTransaction()
            .replace(R.id.frame_layout_per_fragment, fragment)
            .setReorderingAllowed(true)
            .addToBackStack(null) //aggiungi al backstack
            .commit()
    }

    private fun configuraIndirizzo(){
        val fragment = ConfiguraIndirizzoFragment()
        managerchild.beginTransaction()
            .replace(R.id.frame_layout_per_fragment, fragment)
            .setReorderingAllowed(true)
            .addToBackStack(null)
            .commit()
    }


    private fun pagaAdesso(){

        val tvCarta = binding.tvCarta.text.toString()
        val valoreTotale = binding.tvValoreTotale.text.toString().removePrefix("€").toDoubleOrNull() ?: 0.0 //questa istruzione recupera il valore totale da un widget di testo, rimuove il prefisso "€" e converte il risultato in un valore Double, assegnandolo alla variabile valoreTotale. Se la conversione non è possibile, viene assegnato il valore 0.0.
        val elementiCarrello = carrelloViewModel.elementiCarrello.value // Dato che elementiCarrello è di tipo LiveData, per ottenere la lista di Carrello, estraggo prima il suo valore corrente tramite value
        val tvIndirizzo = binding.tvIndirizzo.text.toString()

        if(carrelloViewModel.elementiCarrello.value.isNullOrEmpty()){ // Se il carrello è vuoto non puoi pagare
            showToast("Devi prima aggiungere un elemento al carrello!")
        } else if ((tvCarta == "Carta") || (tvCarta == "")){ // Se non è stato registrato un metodo di pagamento (è impostato al valore di default o è nullo) non puoi pagare
            showToast("Devi prima configurare un metodo di pagamento")
        } else if (tvIndirizzo == "Indirizzo" || (tvIndirizzo == "")) {// Se non è stato registrato un indirizzo (è impostato al valore di default o è nullo) non puoi pagare
            showToast("Devi prima inserire un indirizzo di spedizione")
        } else {
            // Crea un oggetto Carrello
            val carrello = elementiCarrello?.let {
                Carrello(
                    idCarrello = "carrello_1",
                    listaProdotti = it
                )
            }

            val i = Intent(requireContext(), Pagamento::class.java)
            i.putExtra("valoreTotale", valoreTotale) //passo l'importo del carrello da defalcare al credito della carta
            i.putExtra("carrello", carrello)// Passo la lista di elementi del carrello come array di oggetti Carrello
            startActivity(i)
        }
    }

    private fun aggiornaRiepilogoOrdineSeNecessario() {
        if (carrelloViewModel.elementiCarrello.value.isNullOrEmpty()){
            // Se la lista di elementi nel carrello è vuota o nulla, il riepilogo ordine viene resettato a 0
            binding.tvValoreParziale.text = getString(R.string.formato_prezzo,0.0)
            binding.tvValoreTotale.text = getString(R.string.formato_prezzo,0.0)
            binding.tvValoreSpedizione.text = getString(R.string.formato_prezzo, 0.0) // Altrimenti La spedizione altrimenti rimarrebbe fissa a 10
        }
    }

    override fun onRemoveItemClick(articoloCarrello: ArticoloInCarrello) {
        // Rimuovi l'articolo dal carrello definendo il metodo astratto del carrelloAdapter richiamando il metodo di rimozione del viewModel
        carrelloViewModel.removeCart(articoloCarrello)
    }

    override fun onUpdateItemClick(articoloCarrello: ArticoloInCarrello) {
        // Aggiorna l'elemento nel carrello definendo il metodo astratto del carrelloAdapter richiamando il metodo di aggiornamento del viewModel
        carrelloViewModel.updateCart(articoloCarrello)
    }


    // Recupero dalle sharedPreferences il Numero della carta inserito nella sezione configuraCarta e l'indirizzo di spedizione
    override fun onResume() {
        super.onResume()
        val sharedPreferences = activity?.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val numeroCarta = sharedPreferences?.getString("numeroCarta", null)
        val indirizzoSpedizione = sharedPreferences?.getString("indirizzoSped", null)

        // Se almeno uno dei due campi recuperati dalle preferenze non è nullo, allora puoi settare le textView
        if (!numeroCarta.isNullOrEmpty() || !indirizzoSpedizione.isNullOrEmpty()) {
            binding.tvCarta.text = numeroCarta
            binding.tvIndirizzo.text = indirizzoSpedizione
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}