package com.progetto.ecommerce.Activities.CategoriaSport

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.progetto.ecommerce.DataClasses.Articolo

import com.progetto.ecommerce.databinding.ElemRvCategoriaBinding

class SportAdapter(private var listaSport: List<Articolo>) : RecyclerView.Adapter<SportAdapter.SportViewHolder>(){
    private var onClickListener: OnClickListener ?= null //può essere null e viene settata inizialmente a null

    class SportViewHolder(binding: ElemRvCategoriaBinding) :RecyclerView.ViewHolder(binding.root){

        val immagineArticoloView = binding.imgArticolo
        val nomeArticoloView = binding.tvnomeArticolo
        val stelleArticoloView = binding.stelleArticolo
        val numRecArticoloView = binding.tvNumRecensioniArticolo
        val prezzoArticoloView = binding.tvprezzoArticolo
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SportViewHolder {
        val view = ElemRvCategoriaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SportViewHolder(view)
    }
    override fun getItemCount(): Int {
        return listaSport.size
    }

    override fun onBindViewHolder(holder: SportViewHolder, position: Int) {
        val currentItem = listaSport[position]

        Glide.with(holder.itemView.context).asBitmap()
            .load(currentItem.imgUrl)
            .into(holder.immagineArticoloView)

        holder.nomeArticoloView.text = currentItem.nomeProdotto
        holder.stelleArticoloView.rating = currentItem.valutazioneStelle
        holder.numRecArticoloView.text = currentItem.numeroRecensioni.toString()+" Recensioni"
        holder.prezzoArticoloView.text = "€ ${currentItem.prezzo}"
        holder.itemView.setOnClickListener{
            if (onClickListener!=null){
                onClickListener!!.onClick(position, currentItem)
            }
        }
    }

    fun setOnClickListener(onClickListener: OnClickListener){
        this.onClickListener = onClickListener
    }

    interface OnClickListener{
        fun onClick(position: Int, articoloSport: Articolo)
    }

    fun setFilteredListSport(listaSport: List<Articolo>){
        this.listaSport = listaSport
        notifyDataSetChanged()
    }

}