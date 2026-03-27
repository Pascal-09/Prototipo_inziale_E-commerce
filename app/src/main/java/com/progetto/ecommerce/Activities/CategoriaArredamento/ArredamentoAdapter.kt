package com.progetto.ecommerce.Activities.CategoriaArredamento

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.progetto.ecommerce.DataClasses.Articolo
import com.progetto.ecommerce.databinding.ElemRvCategoriaBinding

class ArredamentoAdapter (private var listaArredamento: List<Articolo>) : RecyclerView.Adapter<ArredamentoAdapter.ArredamentoViewHolder> () {

    private var onClickListener: OnClickListener? = null

    class ArredamentoViewHolder(binding: ElemRvCategoriaBinding) : RecyclerView.ViewHolder(binding.root) {

        /*Assegno un nome arbitrario alle view che occorrono nel layout xml che definisce gli elementi della recyclerView
        per una categoria e chiamo su binding i corrispondenti id delle view che occorrono in suddetto layout xml*/

        val immagineArticoloView = binding.imgArticolo
        val nomeArticoloView = binding.tvnomeArticolo
        val stelleArticoloView = binding.stelleArticolo
        val numRecArticoloView = binding.tvNumRecensioniArticolo
        val prezzoArticoloView = binding.tvprezzoArticolo
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ArredamentoViewHolder {
        val view = ElemRvCategoriaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ArredamentoViewHolder(view)
    }

    override fun getItemCount(): Int {
        return listaArredamento.size
    }

    override fun onBindViewHolder(holder: ArredamentoViewHolder, position: Int) {
        val currentItem = listaArredamento[position]

        Glide.with(holder.itemView.context).asBitmap()
            .load(currentItem.imgUrl)
            .into(holder.immagineArticoloView)
        holder.nomeArticoloView.text = currentItem.nomeProdotto
        holder.stelleArticoloView.rating = currentItem.valutazioneStelle
        holder.numRecArticoloView.text = currentItem.numeroRecensioni.toString() +" Recensioni"
        holder.prezzoArticoloView.text = "€ ${currentItem.prezzo}" //Aggiunto per visualizzare simbolo euro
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
        fun onClick(position: Int, articoloArredamento: Articolo)
    }

    fun setFilteredListElettro(listaElettronica: List<Articolo>){
        this.listaArredamento = listaElettronica
        notifyDataSetChanged()
    }
}