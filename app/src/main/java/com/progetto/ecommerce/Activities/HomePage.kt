package com.progetto.ecommerce.Activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.progetto.ecommerce.Fragments.SezioneCarrello.CarrelloFragment
import com.progetto.ecommerce.Fragments.HomeFragment
import com.progetto.ecommerce.Fragments.SezionePreferiti.PreferitiFragment
import com.progetto.ecommerce.Fragments.SezioneProfilo.ProfiloFragment
import com.progetto.ecommerce.R
import com.progetto.ecommerce.databinding.ActivityHomePageBinding

class HomePage : AppCompatActivity() {
    //FUORI DALLA ONCREATE DEFINISCO LE VARIABILI DI INTERESSE
    private lateinit var binding: ActivityHomePageBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomePageBinding.inflate(layoutInflater)
        setContentView(binding.root)
        sostituisciFragment(HomeFragment())

        binding.barraNavInferiore.setOnItemSelectedListener {

            when (it.itemId){

                R.id.ic_homepage -> sostituisciFragment(HomeFragment())
                R.id.ic_profilo -> sostituisciFragment(ProfiloFragment())
                R.id.ic_carrello -> sostituisciFragment(CarrelloFragment())
                R.id.ic_preferiti -> sostituisciFragment(PreferitiFragment())
                else ->{
                }
            }

            true
        }

    }

    //prova di push

    private fun sostituisciFragment(fragment: Fragment){
        val fragmentManager = supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.replace(R.id.frame_layout_per_fragment, fragment)
        fragmentTransaction.commit()
    }
}
