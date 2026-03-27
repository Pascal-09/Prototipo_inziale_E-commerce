package com.progetto.ecommerce.Fragments.SezioneCarrello.SezionePagamenti

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.progetto.ecommerce.Activities.HomePage
import com.progetto.ecommerce.R
import com.progetto.ecommerce.databinding.FragmentPagamentoAvvenutoBinding

class PagamentoAvvenutoFragment : Fragment() {
    private var _binding: FragmentPagamentoAvvenutoBinding?= null
    private val binding get() = _binding!!


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentPagamentoAvvenutoBinding.inflate(inflater,container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnTornaAdHome.setOnClickListener{
            val i = Intent(requireContext(), HomePage::class.java)
            startActivity(i)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}