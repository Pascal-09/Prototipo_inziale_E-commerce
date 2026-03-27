package com.progetto.ecommerce.Activities.CategoriaCucina

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.progetto.ecommerce.DataClasses.Articolo

import com.progetto.ecommerce.databinding.ElemRvCategoriaBinding

class CucinaAdapter (private var listaCucina: List<Articolo>) : RecyclerView.Adapter<CucinaAdapter.CucinaViewHolder>() {
    private var onClickListener: OnClickListener? = null

    class CucinaViewHolder(binding: ElemRvCategoriaBinding) : RecyclerView.ViewHolder(binding.root){
        val immagineArticoloView = binding.imgArticolo
        val nomeArticoloView = binding.tvnomeArticolo
        val stelleArticoloView = binding.stelleArticolo
        val numRecArticoloView = binding.tvNumRecensioniArticolo
        val prezzoArticoloView = binding.tvprezzoArticolo
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CucinaViewHolder {
        val view = ElemRvCategoriaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CucinaViewHolder(view)
    }

    override fun getItemCount(): Int {
        return listaCucina.size
    }


    override fun onBindViewHolder(holder: CucinaViewHolder, position: Int) {
        val currentItem = listaCucina[position]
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
        fun onClick(position: Int, articoloCucina: Articolo)
    }
    fun setFilteredListCucina(listaCucina: List<Articolo>){
        this.listaCucina = listaCucina
        notifyDataSetChanged()
    }
}