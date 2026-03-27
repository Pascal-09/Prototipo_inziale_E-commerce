package com.progetto.ecommerce.Fragments.SezioneCarrello

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.progetto.ecommerce.DataClasses.ArticoloInCarrello
import com.progetto.ecommerce.R
import com.progetto.ecommerce.DataClasses.Carrello
import com.progetto.ecommerce.databinding.ElemRvFragmentCarrelloBinding

class CarrelloAdapter (private val onCarrelloItemClickListener: OnCarrelloItemClickListener) : RecyclerView.Adapter<CarrelloAdapter.CarrelloViewHolder>(){

    private var articoliCarrello: MutableList<ArticoloInCarrello> = mutableListOf()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarrelloViewHolder {
        val binding = ElemRvFragmentCarrelloBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CarrelloViewHolder(binding, onCarrelloItemClickListener)
    }

    override fun onBindViewHolder(holder: CarrelloViewHolder, position: Int) {
        val articoloInCarrello = articoliCarrello[position]
        holder.bind(articoloInCarrello)
    }

    override fun getItemCount(): Int {
        return articoliCarrello.size
    }

    fun setCarrello(newArticoli: List<ArticoloInCarrello>) {
        articoliCarrello.clear()
        articoliCarrello.addAll(newArticoli)
        notifyDataSetChanged()
    }

    class CarrelloViewHolder(private val binding: ElemRvFragmentCarrelloBinding, private val onCarrelloItemClickListener: OnCarrelloItemClickListener) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(articoloInCarrello: ArticoloInCarrello) {
            val formatoPrezzo = binding.root.context.getString(R.string.formato_prezzo) //Recupero il formato dalle risorse strings

            binding.tvNomeProdottoElemCarrello.text = articoloInCarrello.articolo.nomeProdotto
            binding.tvQuantitaProdotto.text = articoloInCarrello.quantita.toString()
            binding.tvPrezzoFissoProdotto.text = String.format(formatoPrezzo, articoloInCarrello.articolo.prezzo * articoloInCarrello.quantita)

            Glide.with(binding.root.context)
                .load(articoloInCarrello.articolo.imgUrl)
                .into(binding.imgElemCarrello)

            binding.btnRimuoviDalCarrello.setOnClickListener {
                onCarrelloItemClickListener.onRemoveItemClick(articoloInCarrello)
            }

            binding.btnAumentaQuantita.setOnClickListener {
                articoloInCarrello.quantita++
                onCarrelloItemClickListener.onUpdateItemClick(articoloInCarrello)
                updateViews(articoloInCarrello)
            }

            binding.btnDiminuisciQuantita.setOnClickListener {
                if (articoloInCarrello.quantita > 1) {
                    articoloInCarrello.quantita--
                    onCarrelloItemClickListener.onUpdateItemClick(articoloInCarrello)
                    updateViews(articoloInCarrello)
                } else {
                    onCarrelloItemClickListener.onRemoveItemClick(articoloInCarrello)
                }
            }
        }

        private fun updateViews(articoloInCarrello: ArticoloInCarrello) {
            binding.tvQuantitaProdotto.text = articoloInCarrello.quantita.toString()
            binding.tvPrezzoFissoProdotto.text = (articoloInCarrello.articolo.prezzo * articoloInCarrello.quantita).toString()
            (binding.root.parent as RecyclerView).adapter?.notifyItemChanged(adapterPosition)
        }
    }

    interface OnCarrelloItemClickListener {
        fun onRemoveItemClick(articoloInCarrello: ArticoloInCarrello)
        fun onUpdateItemClick(articoloInCarrello: ArticoloInCarrello)
    }
}