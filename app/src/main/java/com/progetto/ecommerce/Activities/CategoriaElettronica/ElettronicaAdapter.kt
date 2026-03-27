package com.progetto.ecommerce.Activities.CategoriaElettronica

import android.view.LayoutInflater
import android.view.View.OnClickListener
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.progetto.ecommerce.DataClasses.Articolo
import com.progetto.ecommerce.databinding.ElemRvCategoriaBinding


//In questo caso uso una List di articolo perché avrò una collezione di elementi ordinati e immutabili.
// Gli elementi all'interno di una lista non possono essere modificati dopo che sono stati aggiunti. (Non ho bisongo di aggiungere o rimuovere elementi dopo la creazione della lista)

class ElettronicaAdapter (private var listaElettronica: List<Articolo>) : RecyclerView.Adapter<ElettronicaAdapter.ElettronicaViewHolder>() {
    private var onClickListener: OnClickListener? = null

    class ElettronicaViewHolder(binding: ElemRvCategoriaBinding) : RecyclerView.ViewHolder(binding.root){

        /*Assegno un nome arbitrario alle view che occorrono nel layout xml che definisce gli elementi della recyclerView
        per una categoria e chiamo su binding i corrispondenti id delle view che occorrono in suddetto layout xml*/

        val immagineArticoloView = binding.imgArticolo
        val nomeArticoloView = binding.tvnomeArticolo
        val stelleArticoloView = binding.stelleArticolo
        val numRecArticoloView = binding.tvNumRecensioniArticolo
        val prezzoArticoloView = binding.tvprezzoArticolo
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ElettronicaViewHolder {
        val view = ElemRvCategoriaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ElettronicaViewHolder(view)
    }

    override fun getItemCount(): Int {
        return listaElettronica.size
    }

    override fun onBindViewHolder(holder: ElettronicaViewHolder, position: Int) {
        val currentItem = listaElettronica[position]


        //Per scaricare le immagini dagli URL e visualizzarle nell'adapter, si deve utilizzare una libreria esterna come Glide
        Glide.with(holder.itemView.context).asBitmap()
            .load(currentItem.imgUrl)
            .into(holder.immagineArticoloView)

        holder.nomeArticoloView.text = currentItem.nomeProdotto
        holder.stelleArticoloView.rating = currentItem.valutazioneStelle
        holder.numRecArticoloView.text = currentItem.numeroRecensioni.toString() +" Recensioni"
        holder.prezzoArticoloView.text = "€ ${currentItem.prezzo}" //Aggiunto per visualizzare simbolo euro
        //Imposto il click listener sull'elemento della RecyclerView
        holder.itemView.setOnClickListener{
            if(onClickListener!=null){
                onClickListener!!.onClick(position, currentItem)
            }
        }
    }

    fun setOnclickListener(onClickListener: OnClickListener){
        this.onClickListener = onClickListener
    }

    interface OnClickListener{
        fun onClick(position: Int, articoloElettronica: Articolo)
    }
    fun setFilteredListElettro(listaElettronica: List<Articolo>){
        this.listaElettronica = listaElettronica
        notifyDataSetChanged()
    }
}