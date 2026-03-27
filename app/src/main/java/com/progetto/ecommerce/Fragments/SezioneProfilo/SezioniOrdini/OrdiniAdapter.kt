package com.progetto.ecommerce.Fragments.SezioneProfilo.SezioniOrdini

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.progetto.ecommerce.DataClasses.Ordine
import com.progetto.ecommerce.databinding.ElemRvOrdiniBinding


class OrdiniAdapter (private var listaOrdini: MutableList<Ordine>, private val onItemClickListener: OnItemClickListener) : RecyclerView.Adapter<OrdiniAdapter.OrdiniViewHolder>(){

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrdiniViewHolder {
        val binding = ElemRvOrdiniBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrdiniViewHolder(binding, onItemClickListener)
    }

    override fun onBindViewHolder(holder: OrdiniViewHolder, position: Int) {
        val ordine = listaOrdini[position]
        holder.bind(ordine)
    }

    override fun getItemCount(): Int {
        return listaOrdini.size
    }


    class OrdiniViewHolder(
        private val binding: ElemRvOrdiniBinding,
        private val onItemClickListener: OnItemClickListener
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(ordine: Ordine) {
            Glide.with(itemView.context).asBitmap()
                .load(ordine.oggettoOrdinato.imgUrl)
                .into(binding.imgOrdine)
            binding.tvNomeOrdine.text = ordine.oggettoOrdinato.nomeProdotto
            binding.tvStatusOrdine.text = ordine.statusSpedizione
            binding.tvIndirizzoSpedizione.text = ordine.indirizzoOrdine
            binding.tvQuantitaOrdine.text = "Quantità: " + ordine.qtaSingoloProdotto.toString()
            binding.tvCorriere.text = "Spedito da " + ordine.corriereOrdine
            binding.root.setOnClickListener {
                onItemClickListener.onItemClick(ordine)
            }
        }
    }

    interface OnItemClickListener {
        fun onItemClick(ordine: Ordine)
    }


    fun setFilteredListOrdini(listaOrdini: MutableList<Ordine>){
        this.listaOrdini = listaOrdini
        notifyDataSetChanged()
    }
}