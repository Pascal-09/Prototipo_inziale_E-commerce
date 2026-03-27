package com.progetto.ecommerce.Fragments

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.progetto.ecommerce.databinding.FragmentMioProfiloBinding
import com.progetto.ecommerce.Retrofit
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MioProfiloFragment : Fragment() {

    private var _binding: FragmentMioProfiloBinding ? = null
    private val binding get() = _binding!!
    private val handler = android.os.Handler()



    //VARIABILI DI MEMORIZZAZIONE
    private lateinit var oldNome: String
    private lateinit var oldUsername: String
    private lateinit var oldEmail: String
    private lateinit var oldTelefono: String
    private lateinit var oldIndirizzo: String


    override fun onCreateView(
            inflater: LayoutInflater, container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentMioProfiloBinding.inflate(inflater, container, false)
        //Inizialmente i campi di modifica non sono editabili (solo tramite il click sui pulsanti lo diventano)
        setNotEditable()

        initUIFragmentMioProfilo()

        // Recupera i dati e setta la textVew con i dati recuperati dal server
        getInfoUtente(requireContext())

        return binding.root
    }

    // CHIAMATA RETROFIT PER RECUPERO DATI

    private fun getInfoUtente(context: Context) {

        // Chiamata Retrofit per recuperare i dati dell'utente

        Retrofit(context).retrofit.get_user_by_id().enqueue(object : Callback<JsonObject> {
            override fun onResponse(call: Call<JsonObject>?, response: Response<JsonObject>?) {
                val res = response?.body()
                Log.i("chiamato metodo", res.toString())
                if (res != null) {
                    if (res.get("success") != null) {
                        binding.mioProfiloEtNomeCompleto.setText(res.get("nome").asString)
                        binding.mioProfiloEtUsername.setText(res.get("username").asString)
                        binding.mioProfiloEtTelefono.setText(res.get("numTelefono").asString)
                        binding.mioProfiloEtIndirizzoDiSpedizione.setText(res.get("indirizzo").asString)
                        binding.mioProfiloEtEmail.setText(res.get("email").asString)

                    }
                } else {
                    // Gestisci la risposta non riuscita
                    showToastAndLog("Errore durante il recupero dei dati dell'utente")
                }
            }

            override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                // Gestisci il fallimento della chiamata Retrofit
                showToastAndLog("Errore di connessione")
            }
        })
    }


    private fun initUIFragmentMioProfilo() {

        binding.mioProfiloTastoIndietro.setOnClickListener {
            // TORNO INDIETRO DAL FRAGMENT MIO PROFILO AL FRAGMENT PROFILO (rimuovendo l'ultimo fragment (ossia MioProfilo) aggiunto al backstack)
            parentFragmentManager.popBackStack()
        }

        binding.btnModificaNomeCompleto.setOnClickListener {
            binding.mioProfiloEtNomeCompleto.isEnabled = true // Abilita l'input per l'EditText del nome completo
            oldNome = binding.mioProfiloEtNomeCompleto.text.toString() // Memorizza il valore correnet del campo NomeCompleto
            modificaCampo(binding.mioProfiloEtNomeCompleto, oldNome, 0, "nome") { newNome->
                showToast("Nome aggiornato")
            }
        }

        // Pulsante per modifica userName
        binding.btnModificaUsername.setOnClickListener {
            binding.mioProfiloEtUsername.isEnabled = true
            oldUsername = binding.mioProfiloEtUsername.text.toString()
            modificaCampo(binding.mioProfiloEtUsername, oldUsername, 1, "username"){newUsername->
                showToast("Username aggiornato")
            }
        }

        // Pulsante per modifica telefono
        binding.btnModificaTelefono.setOnClickListener {
            binding.mioProfiloEtTelefono.isEnabled = true
            oldTelefono = binding.mioProfiloEtTelefono.text.toString()
            modificaCampo(binding.mioProfiloEtTelefono, oldTelefono, 2, "telefono"){newTelefono->
                showToast("Telefono aggiornato")

            }
        }

        // Pulsante per modifica indirizzo di spedizione
        binding.btnModificaIndirizzoDiSpedizione.setOnClickListener{
            binding.mioProfiloEtIndirizzoDiSpedizione.isEnabled = true
            oldIndirizzo = binding.mioProfiloEtIndirizzoDiSpedizione.text.toString()
            modificaCampo(binding.mioProfiloEtIndirizzoDiSpedizione, oldIndirizzo, 3, "indirizzo"){newIndirizzo ->
                showToast("Indirizzo aggiornato")

            }
        }

        // Pulsante per modifica mail
        binding.btnModificaEmail.setOnClickListener {
            binding.mioProfiloEtEmail.isEnabled = true
            oldEmail = binding.mioProfiloEtEmail.text.toString()
            modificaCampo(binding.mioProfiloEtEmail, oldEmail, 4, "email")
            {newEmail->
                val emailPattern = Regex("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}\$")
                if(!newEmail.matches(emailPattern))
                    showToast("Formato email non valido!")
                else showToast("Email aggiornata")
            }
        }

        // Pulsante per salvare modifica alla Psw
        binding.btnModificaPassword.setOnClickListener {
            val nuovaPsw = binding.mioProfiloEtModificaPassword.text.toString()
            val confermaPsw = binding.mioProfiloEtConfermaPassword.text.toString()
            if (controlloPsw(nuovaPsw, confermaPsw)) {
                modificaCampo(binding.mioProfiloEtModificaPassword, nuovaPsw, 5, "psw"){newPsw->
                    // Aggiorna la password nel db tramite query
                    showToast("La password è stata aggiornata con successo")
                }

                //updateInfo("psw", nuovaPsw, 5)
            } else {
                // Non fare nulla altrimenti
            }
        }
    }
    // Funzione per aggiornare un singolo campo dell'utente sul server


    // CHIAMATA RETROFIT PER AGGIORNARE I DATI MODIFICATI

     private fun updateInfo(context: Context, field: String, value: String, requestTipo: Int) {
        // Chiamata Retrofit per aggiornare i dati dell'utente
         Log.i("prova","provola")
         val gson = Gson()
         var string = "{\"${field}\": \"${value}\", \n \"requestTipo\": ${requestTipo}}"

         try{
             val json = gson.fromJson(string, JsonObject::class.java)

             Retrofit(context).retrofit.update_user(json).enqueue(object : Callback<JsonObject> {
                 override fun onResponse(call: Call<JsonObject>?, response: Response<JsonObject>?) {
                     val res = response?.body()
                     if (res != null) {
                         if (res.get("status") != null) {
                             showToastAndLog("Informazioni aggiornate con successo")
                         }
                         else if (res.get("session_error") != null) {
                             showToastAndLog("Utente disconnesso")
                         } else {
                             showToastAndLog("Errore durante l'aggiornamento delle informazioni")
                         }
                     }
                 }
                 override fun onFailure(call: Call<JsonObject>?, t: Throwable?) {
                     showToastAndLog("Errore di connessione")
                 }
             })

         } catch (e : Exception)
         {
             Log.i("Error", e.toString())
         }
    }


    // Questa funzione controlla se una password e la sua conferma corrispondono e se la password soddisfa alcuni criteri di validità
    fun controlloPsw(password: String, confirmPassword: String): Boolean {
        if (password.isBlank() || confirmPassword.isBlank()) {
            showToast("Almeno uno dei campi è vuoto!")
            return false
        }

        if (password != confirmPassword) {
            showToast("Le password non coincidono")
            return false
        }

        val passwordPattern = Regex("^(?=.*[0-9])(?=.*[A-Z])(?=.*[!@#\$%^&*()-_=+\\\\|\\[{\\]};:'\",<.>/?]).{8,}$")

        if (!password.matches(passwordPattern)) {
            showToast("Almeno 8 caratteri, una maiuscola, un carattere speciale, un numero.")
            return false
        }
        return true
    }


    // Questa funzione mostra una finestra di dialogo dopo 2 secondi dal momento in cui viene rilevata ua modifica su un editText per confermare o meno la modifica.
    private fun modificaCampo(editText: EditText, valorePrecedente: String,  idCampo:Int, nomeCampo: String, conferma: (String) -> Unit) {
        showToast("Modifica abilitata")

        val ritardoDialog = 2000L // 2 sec
        var valoreCorrente = valorePrecedente

        editText.addTextChangedListener { editable ->
            val nuovoValore = editable.toString()
            if (nuovoValore != valoreCorrente) {
                handler.removeCallbacksAndMessages(null)
                handler.postDelayed({
                    AlertDialog.Builder(requireContext())
                            .setTitle("Conferma modifica")
                            .setMessage("Sei sicuro di voler confermare la modifica?")
                            .setPositiveButton("Sì") { _, _ ->
                                conferma(nuovoValore)
                                valoreCorrente = nuovoValore
                                editText.isEnabled = false // Disabilita l'EditText dopo la conferma
                                updateInfo(requireContext(), nomeCampo, valoreCorrente, idCampo)

                                // Salva il nuovo indirizzo nelle SharedPreferences
                                if (editText.id == binding.mioProfiloEtIndirizzoDiSpedizione.id) {
                                    val sharedPreferences = requireActivity().getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
                                    val editor = sharedPreferences.edit()
                                    editor.putString("indirizzoMioProfilo", nuovoValore)
                                    editor.apply()
                                }
                            }
                            .setNegativeButton("No") { _, _ ->
                                editText.setText(valoreCorrente)
                                editText.isEnabled = false // Disabilita l'EditText se la modifica è annullata
                            }
                            .show()
                }, ritardoDialog)
            }
        }
    }


    //Inizialmente i campi di modifica non sono editabili (solo tramite il click sui pulsanti lo diventano)
    private fun setNotEditable(){
        binding.mioProfiloEtNomeCompleto.isEnabled = false
        binding.mioProfiloEtUsername.isEnabled = false
        binding.mioProfiloEtEmail.isEnabled = false
        binding.mioProfiloEtTelefono.isEnabled = false
        binding.mioProfiloEtIndirizzoDiSpedizione.isEnabled = false
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    private fun showToastAndLog(message: String)
    {
        Log.e("Status", message)
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    //metodo che distrugge la view
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}