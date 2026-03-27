package com.progetto.ecommerce.Activities.CategoriaBenessere

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.progetto.ecommerce.DataClasses.Articolo

import com.progetto.ecommerce.databinding.ElemRvCategoriaBinding

class BenessereAdapter (private var listaBenessere: List<Articolo>) : RecyclerView.Adapter<BenessereAdapter.BenessereViewHolder>() {
    private var onClickListener: OnClickListener?=null

    class BenessereViewHolder(binding: ElemRvCategoriaBinding) : RecyclerView.ViewHolder(binding.root){
        val immagineArticoloView = binding.imgArticolo
        val nomeArticoloView = binding.tvnomeArticolo
        val stelleArticoloView = binding.stelleArticolo
        val numRecArticoloView = binding.tvNumRecensioniArticolo
        val prezzoArticoloView = binding.tvprezzoArticolo
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BenessereViewHolder {
        val view = ElemRvCategoriaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BenessereViewHolder(view)
    }

    override fun getItemCount(): Int {
        return listaBenessere.size
    }

    override fun onBindViewHolder(holder: BenessereViewHolder, position: Int){
        val currentItem = listaBenessere[position]

        Glide.with(holder.itemView.context).asBitmap()
            .load(currentItem.imgUrl)
            .into(holder.immagineArticoloView)

        holder.nomeArticoloView.text = currentItem.nomeProdotto
        holder.stelleArticoloView.rating = currentItem.valutazioneStelle
        holder.numRecArticoloView.text = currentItem.numeroRecensioni.toString()+" Recensioni"
        holder.prezzoArticoloView.text = "€ ${currentItem.prezzo}"
        holder.itemView.setOnClickListener{
            if(onClickListener!=null){
                onClickListener!!.onClick(position, currentItem)
            }
        }
    }

    fun setOnClickListener(onClickListener: OnClickListener){
        this.onClickListener = onClickListener
    }

    interface OnClickListener{
        fun onClick(position: Int, articoloBenessere: Articolo)
    }

    fun setFilteredListBenessere(listaBenessere: List<Articolo>){
        this.listaBenessere = listaBenessere
        notifyDataSetChanged()
    }
}