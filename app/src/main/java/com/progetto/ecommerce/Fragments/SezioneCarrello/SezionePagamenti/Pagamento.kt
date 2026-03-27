package com.progetto.ecommerce.Fragments.SezioneCarrello.SezionePagamenti

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.progetto.ecommerce.R

import com.progetto.ecommerce.DataClasses.Carrello
import com.progetto.ecommerce.Retrofit
import com.progetto.ecommerce.ViewModels.CarrelloViewModel
import com.progetto.ecommerce.databinding.ActivityPagamentoBinding
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.random.Random

class Pagamento : AppCompatActivity() {
    private lateinit var binding: ActivityPagamentoBinding
    private var creditoCarta = 900.0 // Credito fisso della carta per la simulazione
    private val carrelloViewModel: CarrelloViewModel by viewModels()

    private val localDate = LocalDateTime.now()
    private val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")
    private val todayString = formatter.format(localDate)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPagamentoBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)

        //Recupero dall'intent il totale del carrello e gli elementi del carrello
        val valoreTotale = intent.getDoubleExtra("valoreTotale", 0.0)
        val carrello: Carrello? = intent.getParcelableExtra("carrello") // Rec


        // Prima di iniziare il pagamento, verifico se la lista di elementi del carrello è stata correttamente passata tramite Intent.
        // Se la lista non è nulla, si procede con il pagamento, seè nulla, viene mostrato un msg di errore.

        if(carrello!= null) {
            binding.progressBarPagamento.visibility = View.VISIBLE // La progressBar è visibile

            Handler(Looper.getMainLooper()).postDelayed({
                binding.progressBarPagamento.visibility = View.GONE
                if (valoreTotale <= creditoCarta) {
                    binding.tvPagamento.visibility = View.GONE // Il testo Attendi Caricamento non è piu' visibile
                    creditoCarta -= valoreTotale
                    carrelloViewModel.svuotaCarrello() //-> una volta completato l'acquisto, il carrello viene svuotato
                    effettuaOrdine(this,carrello) //-> chiamata retrofit e passo l'oggetto carrello
                    sostituisciFragment(PagamentoAvvenutoFragment())
                } else {
                    binding.tvPagamento.visibility = View.GONE // Il testo Attendi Caricamento non è piu' visibile
                    sostituisciFragment(PagamentoFallitoFragment())
                }
            }, 3000) // Simula un ritardo di 3 secondi per il pagamento

        } else {
            showToast("Errore nel recupero degli elementi del carrello")
            finish() // Chiudi l'Activity corrente
        }
    }

    private fun sostituisciFragment(fragment: Fragment){
        val fragmentManager = supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.replace(R.id.frame_layout_per_fragmentPagamento, fragment)
        fragmentTransaction.commit()
    }

    private fun effettuaOrdine(context: Context, carrello: Carrello){

        // Recupero le info necessarie per creare un ordine
        val indirizzoOrdine = getIndirizzoSalvato(context) // Recupera l'indirizzo di spedizione dalle SharedPreferences tramite apposita funzione
        val corrieri = arrayOf("DHL", "UPS", "FedEx", "TNT", "GLS") // definisco un array di corrieri

        for (prodotto in carrello.listaProdotti){  // Itera attraverso ogni articolo all'interno del carrello
            val idOrdine = Random.nextInt(10000, 99999) //la chiave primaria non può essere una stringa, quindi salviamo solo il numero
            // Prepara i dettagli dell'oggetto per l'invio al server

            val requestBody = JSONObject().apply {
                put("idOrdine", idOrdine)
                put("dataConsegna", calcolaDataSpedizione())
                put("indirizzoOrdine", indirizzoOrdine)
                put("dataAcquisto", todayString)// Imposta la data di acquisto nel formato anno-mese-giorno
                put("corriere", corrieri.random())
                put("qtaOggetti", prodotto.quantita)
                Log.i("test", prodotto.quantita.toString())
                put("statusSpedizione", "Ordinato")
                put("id", prodotto.articolo.idProdotto)
                put("prezzoTotProdotto", prodotto.articolo.prezzo)
            }

            val gson = Gson()
            val req: JsonObject = gson.fromJson(requestBody.toString(), JsonObject::class.java)

            Retrofit(context).retrofit.create_shipping(req).enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    if(response.isSuccessful){
                        val res = response.body()
                        if(res!=null) {
                            if(res.get("error") == null)
                                Toast.makeText(context,"Ordine effettuato con successo", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context,"Errore durante l'ordine", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                override fun onFailure(call: Call<JsonObject>?, t: Throwable?) {
                    showToast("Errore di connessione")
                }
            })
        }
    }

    private fun calcolaDataSpedizione(): String {
        val localDate = LocalDate.now()
        val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")
        val newDate = localDate.plusDays(4)

        return formatter.format(newDate)
    }

    private fun getIndirizzoSalvato(context: Context): String? {
        // Recupero l'indirizzo dalle sharedPreferences salvate

        val sharedPreferences = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        return sharedPreferences?.getString("indirizzoSped", null)
    }

    private fun getIdAcquirente(context: Context): Int? {
        val sharedPreferences = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        return sharedPreferences?.getInt("user_id", 0)
    }


    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}