package com.progetto.ecommerce.Fragments.SezioneProfilo.SezioniOrdini

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.progetto.ecommerce.DataClasses.Ordine
import com.progetto.ecommerce.R
import com.progetto.ecommerce.databinding.ActivityDettagliOrdiniBinding
import java.util.Locale

class DettagliOrdini : AppCompatActivity() {

    private lateinit var binding: ActivityDettagliOrdiniBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDettagliOrdiniBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val ordine: Ordine? = intent.getParcelableExtra("ordine_selezionato")

        ordine?.let{
            binding.tvDettagliOrdineNomeProdotto.text = it.oggettoOrdinato.nomeProdotto
            Glide.with(this).load(it.oggettoOrdinato.imgUrl).into(binding.imgDettagliOrdine)
            binding.tvDettagliOrdineIdOrdine.text = it.idOrdine
            binding.tvDettagliOrdineQuantitaOggetti.text = it.qtaSingoloProdotto.toString()
            val prezzoTotOrdine = it.qtaSingoloProdotto * it.oggettoOrdinato.prezzo
            val prezzoFormattato = String.format(Locale.getDefault(), getString(R.string.formato_prezzo), prezzoTotOrdine)
            binding.tvDettagliOrdinePrezzoTotProdotto.text = prezzoFormattato
            binding.tvDettagliOrdineIndirizzoOrdine.text = it.indirizzoOrdine
            binding.tvDettagliOrdineDataAcquisto.text = it.dataAcquisto
            binding.tvDettagliOrdineVenditoreProdotto.text = it.oggettoOrdinato.venditoreProdotto
            binding.tvDettagliOrdineCorriereOrdine.text = it.corriereOrdine
            binding.tvDettagliOrdineDataConsegna.text = it.dataConsegna
            binding.tvDettagliOrdineStatusSpedizione.text = it.statusSpedizione
        }
        initUIDettagliOrdini()
    }

    private fun initUIDettagliOrdini() {

        binding.btnBackOrdini.setOnClickListener{
            finish() // Torno al fragment precedente.
        }

        binding.btnRitiraOrdine.setOnClickListener{
            Toast.makeText(this, "L'ordine è stato ritirato con successo!", Toast.LENGTH_SHORT).show()
            // Qui dovrebbe partire activity del QR
        }
        binding.btnRitiraOrdine.setOnClickListener{

            // Qui dovrebbe partire un metodo che controlla se lo status dell'ordine nel db è in consegna o meno;
            // dovrei prendere dal db la stringa dello status ed in base a questa far partire due opzioni:
                //-> se l'ordine è in consegna -> errore-> non puoi annullare un ordine già in consegna, aspetta che l'ordine sia consegnato.
                //-> se l'ordine è consegnato -> ordine annullato con successo! -> query al db che rimuove l'ordine di quell'utente dalla tabella
            Toast.makeText(this, "Farò qualcosa!", Toast.LENGTH_SHORT).show()
        }
    }
}