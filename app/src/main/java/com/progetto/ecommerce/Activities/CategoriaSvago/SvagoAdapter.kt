package com.progetto.ecommerce.Activities.CategoriaSvago

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.progetto.ecommerce.DataClasses.Articolo
import com.progetto.ecommerce.databinding.ElemRvCategoriaBinding

class SvagoAdapter(private var listaSvago: List<Articolo>) : RecyclerView.Adapter<SvagoAdapter.SvagoViewHolder>(){
    private var onClickListener: OnClickListener?= null

    class SvagoViewHolder(binding: ElemRvCategoriaBinding) : RecyclerView.ViewHolder(binding.root){
        val immagineArticoloView = binding.imgArticolo
        val nomeArticoloView = binding.tvnomeArticolo
        val stelleArticoloView = binding.stelleArticolo
        val numRecArticoloView = binding.tvNumRecensioniArticolo
        val prezzoArticoloView = binding.tvprezzoArticolo
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SvagoViewHolder {
        val view = ElemRvCategoriaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SvagoViewHolder(view)
    }

    override fun getItemCount(): Int {
        return listaSvago.size
    }


    override fun onBindViewHolder(holder: SvagoViewHolder, position: Int) {
        val currentItem = listaSvago[position]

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

    fun setOnclickListener(onClickListener: OnClickListener){
        this.onClickListener = onClickListener
    }

    interface OnClickListener{
        fun onClick(position: Int, articoloSvago: Articolo)
    }

    fun setFilteredListSvago(listaSvago: List<Articolo>){
        this.listaSvago = listaSvago
        notifyDataSetChanged()
    }
}