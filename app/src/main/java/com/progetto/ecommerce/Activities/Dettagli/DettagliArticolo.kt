package com.progetto.ecommerce.Activities.Dettagli

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.progetto.ecommerce.Activities.CategoriaArredamento.CategoriaArredamento
import com.progetto.ecommerce.Activities.CategoriaBenessere.CategoriaBenessere
import com.progetto.ecommerce.Activities.CategoriaCucina.CategoriaCucina
import com.progetto.ecommerce.Activities.CategoriaElettronica.CategoriaElettronica
import com.progetto.ecommerce.Activities.CategoriaSport.CategoriaSport
import com.progetto.ecommerce.Activities.CategoriaSvago.CategoriaSvago
import com.progetto.ecommerce.DataClasses.Articolo
import com.progetto.ecommerce.DataClasses.ArticoloInCarrello
import com.progetto.ecommerce.ViewModels.CarrelloViewModel
import com.progetto.ecommerce.ViewModels.ArticoloViewModel
import com.progetto.ecommerce.databinding.ActivityDettagliArticoloBinding

class DettagliArticolo : AppCompatActivity() {

    private lateinit var binding: ActivityDettagliArticoloBinding
    private lateinit var categoria: String
    private val articoloViewModel: ArticoloViewModel by viewModels()
    private val carrelloViewModel: CarrelloViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDettagliArticoloBinding.inflate(layoutInflater)
        setContentView(binding.root)


        val articolo: Articolo? = when {
            intent.hasExtra("articolo_elettronica_selezionato") -> {
                intent.getParcelableExtra("articolo_elettronica_selezionato")
            }
            intent.hasExtra("articolo_arredamento_selezionato") -> {
                intent.getParcelableExtra("articolo_arredamento_selezionato")
            }
            intent.hasExtra("articolo_svago_selezionato")->{
                intent.getParcelableExtra("articolo_svago_selezionato")
            }
            intent.hasExtra("articolo_benessere_selezionato")->{
                intent.getParcelableExtra("articolo_benessere_selezionato")
            }
            intent.hasExtra("articolo_cucina_selezionato")->{
                intent.getParcelableExtra("articolo_cucina_selezionato")
            }
            intent.hasExtra("articolo_sport_selezionato")->{
                intent.getParcelableExtra("articolo_sport_selezionato")
            }
            intent.hasExtra("articolo_preferito")->{
                intent.getParcelableExtra("articolo_preferito")
            }
            else -> null
        }

        articolo?.let {
            categoria = intent.getStringExtra("categoria") ?: "" // Recupera la categoria dall'Intent
            // Se un articolo è stato recuperato con successo dall'Intent, i suoi dettagli vengono visualizzati nell'UI. Q
            when (it.categoriaProdotto) {
                "Elettronica" -> {

                    Glide.with(this).load(it.imgUrl).into(binding.imgDettagli)
                    binding.tvnomeDettagli.text = it.nomeProdotto
                    binding.stelleDettagli.rating = it.valutazioneStelle
                    binding.tvNumRecensioniDettagli.text= it.numeroRecensioni.toString() +" Recensioni"
                    binding.tvprezzoDettagli.text = "€ ${it.prezzo}" //Aggiunto per visualizzare simbolo euro
                    binding.descrDettagli.text = it.descrizioneProdotto
                }

                "Arredamento" -> {
                    Glide.with(this).load(it.imgUrl).into(binding.imgDettagli)
                    binding.tvnomeDettagli.text = it.nomeProdotto
                    binding.stelleDettagli.rating = it.valutazioneStelle
                    binding.tvNumRecensioniDettagli.text= it.numeroRecensioni.toString() +" Recensioni"
                    binding.tvprezzoDettagli.text = "€ ${it.prezzo}" //Aggiunto per visualizzare simbolo euro
                    binding.descrDettagli.text = it.descrizioneProdotto
                }
                "Svago" -> {
                    Glide.with(this).load(it.imgUrl).into(binding.imgDettagli)
                    binding.tvnomeDettagli.text = it.nomeProdotto
                    binding.stelleDettagli.rating = it.valutazioneStelle
                    binding.tvNumRecensioniDettagli.text= it.numeroRecensioni.toString() +" Recensioni"
                    binding.tvprezzoDettagli.text = "€ ${it.prezzo}" //Aggiunto per visualizzare simbolo euro
                    binding.descrDettagli.text = it.descrizioneProdotto
                }
                "Benessere" -> {
                    Glide.with(this).load(it.imgUrl).into(binding.imgDettagli)
                    binding.tvnomeDettagli.text = it.nomeProdotto
                    binding.stelleDettagli.rating = it.valutazioneStelle
                    binding.tvNumRecensioniDettagli.text= it.numeroRecensioni.toString() +" Recensioni"
                    binding.tvprezzoDettagli.text = "€ ${it.prezzo}" //Aggiunto per visualizzare simbolo euro
                    binding.descrDettagli.text = it.descrizioneProdotto
                }
                "Cucina" -> {
                    Glide.with(this).load(it.imgUrl).into(binding.imgDettagli)
                    binding.tvnomeDettagli.text = it.nomeProdotto
                    binding.stelleDettagli.rating = it.valutazioneStelle
                    binding.tvNumRecensioniDettagli.text= it.numeroRecensioni.toString() +" Recensioni"
                    binding.tvprezzoDettagli.text = "€ ${it.prezzo}" //Aggiunto per visualizzare simbolo euro
                    binding.descrDettagli.text = it.descrizioneProdotto
                }
                "Sport" -> {
                    Glide.with(this).load(it.imgUrl).into(binding.imgDettagli)
                    binding.tvnomeDettagli.text = it.nomeProdotto
                    binding.stelleDettagli.rating = it.valutazioneStelle
                    binding.tvNumRecensioniDettagli.text= it.numeroRecensioni.toString() +" Recensioni"
                    binding.tvprezzoDettagli.text = "€ ${it.prezzo}" //Aggiunto per visualizzare simbolo euro
                    binding.descrDettagli.text = it.descrizioneProdotto
                }
                "Preferiti" -> {
                    Glide.with(this).load(it.imgUrl).into(binding.imgDettagli)
                    binding.tvnomeDettagli.text = it.nomeProdotto
                    binding.stelleDettagli.rating = it.valutazioneStelle
                    binding.tvNumRecensioniDettagli.text= it.numeroRecensioni.toString() +" Recensioni"
                    binding.tvprezzoDettagli.text = "€ ${it.prezzo}" //Aggiunto per visualizzare simbolo euro
                    binding.descrDettagli.text = it.descrizioneProdotto
                }
                else -> {
                    // Puoi gestire eventuali altre categorie qui
                }
            }
            initUIDettagli(it)
        }
    } //FINE ONCREATE

    private fun initUIDettagli(articolo: Articolo) {
        binding.btnAggiungiPreferito.isChecked = articolo.isPreferito

        binding.btnAggiungiPreferito.setOnCheckedChangeListener {_, isChecked ->
            articolo.isPreferito = isChecked
            val articoloEntity = Articolo(
                articolo.idProdotto,
                articolo.imgUrl,
                articolo.nomeProdotto,
                articolo.prezzo,
                articolo.descrizioneProdotto,
                articolo.categoriaProdotto,
                articolo.sottocategoriaProdotto,
                articolo.venditoreProdotto,
                articolo.numeroRecensioni,
                isChecked,
                articolo.valutazioneStelle
            )
            // Inserisci o aggiorna l'articolo
            if (isChecked) {
                articoloViewModel.insert(articoloEntity)
            } else {
                articoloViewModel.update(articoloEntity)
            }
            val message = if (isChecked) "Aggiunto ai preferiti" else "Rimosso dai preferiti"
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

        }

        binding.btnAggiungiAlCarrello.setOnClickListener{
            val quantita =1
            val articoloInCarrello = ArticoloInCarrello(id=0,articolo=articolo,quantita = quantita) // Inizializza la quantità a 1 per impostazione predefinita
            val articoloGiaNelCarrello = carrelloViewModel.elementiCarrello.value?.find { it.articolo == articolo }
           if (articoloGiaNelCarrello !=null){
               // Se l'articolo è già presente nel carrello, incrementa la quantità
               articoloGiaNelCarrello.quantita++
               carrelloViewModel.updateCart(articoloGiaNelCarrello)
               val message = "Hai già aggiunto questo elemento al carrello, quantità incrementata"
               Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
           } else {
               // Se l'articolo non è presente nel carrello, inseriscilo con quantità 1
               carrelloViewModel.insertCart(articoloInCarrello)
           }
            val message = "oggetto aggiunto al carrello"
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }



        binding.tastoIndietroALista.setOnClickListener{
            // Torna alla lista corretta in base alla categoria dell'articolo
            when (categoria) {
                "Elettronica" -> {
                    val i = Intent(this, CategoriaElettronica::class.java)
                    startActivity(i)
                    finish()
                }
                "Arredamento" -> {
                    val i = Intent(this, CategoriaArredamento::class.java)
                    startActivity(i)
                    finish()
                }
                "Svago" -> {
                    val i = Intent(this, CategoriaSvago::class.java)
                    startActivity(i)
                    finish()
                }
                "Benessere"-> {
                    val i = Intent(this, CategoriaBenessere::class.java)
                    startActivity(i)
                    finish()
                }
                "Cucina"->{
                    val i = Intent(this, CategoriaCucina::class.java)
                    startActivity(i)
                    finish()
                }
                "Sport"->{
                    val i = Intent(this, CategoriaSport::class.java)
                    startActivity(i)
                    finish()
                }
                "Preferiti" -> {
                    // Chiudi l'Activity dei dettagli e torna al Fragment dei preferiti
                    finish()
                }
            }
        }
    }
}