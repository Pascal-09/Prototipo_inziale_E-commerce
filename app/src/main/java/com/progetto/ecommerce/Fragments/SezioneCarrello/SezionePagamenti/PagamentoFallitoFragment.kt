package com.progetto.ecommerce.Fragments.SezioneCarrello.SezionePagamenti

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.progetto.ecommerce.R
import com.progetto.ecommerce.databinding.FragmentPagamentoFallitoBinding

class PagamentoFallitoFragment : Fragment() {
    private var _binding: FragmentPagamentoFallitoBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentPagamentoFallitoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnTornaAlCarrello.setOnClickListener{
            activity?.finish() // Chiude l'Activity corrente che ospita il fragment pagamentoFallito, tornando quindi all'activity principale HomePage e nel dettaglio nel suo fragmentCarrello
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}