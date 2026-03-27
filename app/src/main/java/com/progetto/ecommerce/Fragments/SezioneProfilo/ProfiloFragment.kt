package com.progetto.ecommerce.Fragments.SezioneProfilo

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.FragmentManager
import com.progetto.ecommerce.Retrofit
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.gson.JsonObject
import com.progetto.ecommerce.Activities.Profilazione.Login
import com.progetto.ecommerce.Fragments.MioProfiloFragment
import com.progetto.ecommerce.Fragments.SezioneProfilo.SezioniOrdini.MieiOrdiniFragment
import com.progetto.ecommerce.R
import com.progetto.ecommerce.databinding.FragmentProfiloBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ProfiloFragment : Fragment() {

    //DEFINISCO OGGETTO BINDING DI INTERESSE
    private var _binding: FragmentProfiloBinding? = null
    private val binding get() = _binding!!

    private lateinit var managerchild: FragmentManager //aggiunta per gestire i fragment figli del fragment Profilo
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    //IMPLEMENTO DENTRO ONCREATEVIEW LA LOGICA DEI BOTTONI PER FAR PARTIRE LE NUOVE ACTIVITY
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentProfiloBinding.inflate(inflater, container, false)
        managerchild = parentFragmentManager
        // Chiamo la funzione per inizializzare la UI (inclusa la logica dei bottoni)
        initUIFragmentProfilo()
        return binding.root
    }

    /*
    parentFragmentManager:
        Utilizzato all'interno di un Fragment per ottenere il FragmentManager del Fragment genitore.
        È utile per gestire la navigazione tra i Fragment figli di quel Fragment.
        È appropriato quando si desidera mantenere il Fragment responsabile della gestione dei suoi Fragment figli.
    */

    private fun initUIFragmentProfilo() {

        binding.buttonMioProfilo.setOnClickListener{
            //FACCIO PARTIRE IL NUOVO FRAGMENT "MIO PROFILO" DAL FRAGMENT CORRENTE "PROFILO"

            val fragment = MioProfiloFragment()
            managerchild.beginTransaction()
                .replace(R.id.frame_layout_per_fragment, fragment)
                .setReorderingAllowed(true)
                .addToBackStack(null) //aggiungi al backstack
                .commit()
        }

        binding.buttonMieiOrdini.setOnClickListener{
            val fragment = MieiOrdiniFragment()
            managerchild.beginTransaction()
                    .replace(R.id.frame_layout_per_fragment,fragment)
                    .setReorderingAllowed(true)
                    .addToBackStack(null) //aggiungi al backstack
                    .commit()
        }

        binding.buttonSegnalazioni.setOnClickListener{
            //FACCIO PARTIRE IL NUOVO FRAGMENT "SEGNALAZIONI" DAL FRAGMENT CORRENTE "PROFILO"

            val fragment = SegnalazioniFragment()
            managerchild.beginTransaction()
                .replace(R.id.frame_layout_per_fragment,fragment)
                .setReorderingAllowed(true)
                .addToBackStack(null) //aggiungi al backstack
                .commit()
        }


        binding.buttonLogout.setOnClickListener{

            /* AVVIO L'ACTIVITY CHE RIPORTA ALLA SCHERMATA DI LOGIN MOSTRANDO UN MESSAGGIO DI AVVENUTA USCITA CON SUCCESO E DOVREI TERMINARE LO STATO DELL'UTENTE LOGGATO FORSE TRAMITE QUERY?
             */
            logout()
            Toast.makeText(requireContext(), "Il Logout è stato effettuato con successo", Toast.LENGTH_SHORT).show()
            val i = Intent(requireContext(), Login::class.java)
            startActivity(i)
            requireActivity().finish() // termino l'activity corrente  all'interno della quale è contenuto il Profilofragment (ossia l'activity HomePage)

        }

        binding.buttonCancellaProfilo?.setOnClickListener{

            /* AVVIO L'ACTIVITY CHE RIPORTA ALLA SCHERMATA DI LOGIN MOSTRANDO UN MESSAGGIO DI AVVENUTA USCITA CON SUCCESO E DOVREI TERMINARE LO STATO DELL'UTENTE LOGGATO FORSE TRAMITE QUERY?
             */
            showAlertDialog(requireView())
            val i = Intent(requireContext(), Login::class.java)
            startActivity(i)
            requireActivity().finish() // termino l'activity corrente  all'interno della quale è contenuto il Profilofragment (ossia l'activity HomePage)

        }
    }

    private fun showAlertDialog(view: View) { //mostra una finestra di dialogo per la cancellazione dell'utente
        val string = "Sei sicuro di voler eliminare il tuo account? Tutti i dati andranno persi!"
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Attenzione!")
            .setMessage(string)
            .setNegativeButton("Annulla"){
                                     dialog, which -> }
            .setPositiveButton("Ok"){
                                     dialog, which -> deleteAccount()}
            .show()
    }

    private fun deleteAccount() {
        Retrofit(requireContext()).retrofit.delete_user().enqueue(
            object : Callback<JsonObject>
            {
                override fun onResponse(call: Call<JsonObject>?, response: Response<JsonObject>?) {
                    if(response!!.isSuccessful){
                        val message = response.body().toString()
                        Log.i("Success", message)
                        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                        logout()
                    }
                }
                override fun onFailure(call: Call<JsonObject>?, t: Throwable?) {
                    Log.e("Error", t.toString())
                }
            }
        )
    }

    fun logout() {
        azzeraSharedPreferences() // funzione aggiunta per resettare le impostazioni dell'app al logout dell'utente
        Retrofit(requireContext()).retrofit.logout().enqueue(
            object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>?, response: Response<JsonObject>?) {
                    if (response?.isSuccessful == true) {
                        // Logout avvenuto con successo
                        Log.i("Logout", "User logged out successfully")
                    } else {
                        // Gestisci la risposta non riuscita
                        Log.e("Logout", "Failed to logout. Response code: ${response?.code()}")
                    }
                }

                override fun onFailure(call: Call<JsonObject>?, t: Throwable?) {
                    // Gestisci il fallimento della chiamata Retrofit
                    Log.e("Logout", "Error during logout", t)
                }
            }
        )
    }


    // Questo metodo permette di azzerare le preferenze salvata cancellando tutte le chiavi e i valori memorizzati.
    // Utile per eseguire un logout completo e reimpostare le impostazioni dell'app.
    fun azzeraSharedPreferences(){
        val sharedPreferences = requireActivity().getSharedPreferences("app_prefs", Context.MODE_PRIVATE) // Si usa requireActivity per ottenere il Context dell'activiy che ospita il fragment
        val editor = sharedPreferences.edit()
        editor.clear()
        editor.apply()
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}