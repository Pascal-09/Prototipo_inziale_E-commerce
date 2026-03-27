package com.progetto.ecommerce.Fragments.SezionePreferiti

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.progetto.ecommerce.DataClasses.Articolo
import com.progetto.ecommerce.databinding.ElemRvPreferitiBinding


class PreferitiAdapter(private val onRemoveItemClickListener: OnRemoveItemClickListener, private val onItemClickListener: OnItemClickListener) : RecyclerView.Adapter<PreferitiAdapter.PreferitiViewHolder>(){

    private var articoli: MutableList<Articolo> = mutableListOf()

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PreferitiViewHolder {
        val binding = ElemRvPreferitiBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PreferitiViewHolder(binding, onRemoveItemClickListener, onItemClickListener)
    }

    override fun onBindViewHolder(holder: PreferitiViewHolder, position: Int) {
        val articolo = articoli[position]
        holder.bind(articolo)
    }

    override fun getItemCount(): Int {
        return articoli.size
    }

    fun setArticoli(newArticoli: List<Articolo>){
        //// Svuota la lista articoli prima di aggiungere nuovi elementi con addAll(newArticoli) -> Questo garantisce che la lista contenga solo gli elementi forniti come nuovi dati, EVITANDO DUPLICAZIONI.
        // Se non svuotiamo la lista prima di aggiungere i nuovi articoli aggiornati, potremmo finire con una lista che contiene sia gli articoli rimossi che quelli nuovi. Questo accade perché addAll() aggiunge gli elementi forniti alla fine della lista, senza rimuovere i vecchi elementi.
        // Quindi, con il passaggio di svuotamento della lista (articoli.clear()), ci assicuriamo che la lista contenga solo gli elementi forniti dalla nuova lista, evitando la presenza di vecchi dati o duplicazioni
        articoli.clear()
        articoli.addAll(newArticoli)
        notifyDataSetChanged()
    }

    class PreferitiViewHolder (private val binding: ElemRvPreferitiBinding, private val onRemoveItemClickListener: OnRemoveItemClickListener, private val onItemClickListener: OnItemClickListener) :
        RecyclerView.ViewHolder(binding.root){
        fun bind(articolo: Articolo){
            Glide.with(itemView.context) // Per scaricare le immagini dagli URL
                .load(articolo.imgUrl)
                .into(binding.imgOggettoPreferito)
            binding.tvnomeOggettoPreferito.text = articolo.nomeProdotto
            binding.stellePreferito.rating = articolo.valutazioneStelle
            binding.tvprezzoPreferito.text = articolo.prezzo.toString()
            binding.tvNumRecensioniPreferito.text = articolo.numeroRecensioni.toString()+ " Recensioni"
            binding.btnRimuoviPreferito.setOnClickListener {
                onRemoveItemClickListener.onRemoveItemClick(articolo)
            }

            binding.root.setOnClickListener{
                onItemClickListener.onItemClick(articolo)
            }
        }
    }

    interface OnItemClickListener {
        fun onItemClick(articolo: Articolo)
    }
    interface OnRemoveItemClickListener {
        fun onRemoveItemClick(articolo: Articolo)
    }
}
