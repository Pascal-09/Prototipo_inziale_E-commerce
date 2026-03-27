package com.progetto.ecommerce.Fragments

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.progetto.ecommerce.Activities.CategoriaSvago.CategoriaSvago
import com.progetto.ecommerce.Activities.CategoriaArredamento.CategoriaArredamento
import com.progetto.ecommerce.Activities.CategoriaBenessere.CategoriaBenessere
import com.progetto.ecommerce.Activities.CategoriaCucina.CategoriaCucina
import com.progetto.ecommerce.Activities.CategoriaElettronica.CategoriaElettronica
import com.progetto.ecommerce.Activities.CategoriaSport.CategoriaSport
import com.progetto.ecommerce.databinding.FragmentHomeBinding

//prova di push2

class HomeFragment : Fragment() {

    //DEFINISCO OGGETTO BINDING DI INTERESSE
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    //IMPLEMENTO DENTRO ONCREATEVIEW LA LOGICA DEI BOTTONI PER FAR PARTIRE LE NUOVE ACTIVITY
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        // Chiamo la funzione per inizializzare la UI (inclusa la logica dei bottoni)
        initUIFragmentHome()
        return binding.root
    }

    private fun initUIFragmentHome() {
        binding.tesseraElettronica.setOnClickListener {
            val i = Intent(requireContext(), CategoriaElettronica::class.java)
            startActivity(i)
        }
        binding.tesseraArredamento.setOnClickListener {
            val i = Intent(requireContext(), CategoriaArredamento::class.java)
            startActivity(i)
        }

        binding.tesseraSport.setOnClickListener {
            val i = Intent(requireContext(), CategoriaSport::class.java)
            startActivity(i)
        }
        binding.tesseraSvago.setOnClickListener{
            val i = Intent(requireContext(), CategoriaSvago::class.java)
            startActivity(i)
        }
        binding.tesseraBenessere.setOnClickListener{
            val i = Intent(requireContext(), CategoriaBenessere::class.java)
            startActivity(i)
        }
        binding.tesseraCucina.setOnClickListener{
            val i = Intent(requireContext(), CategoriaCucina::class.java)
            startActivity(i)
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}