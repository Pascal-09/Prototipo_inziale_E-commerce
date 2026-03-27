package com.progetto.ecommerce.Activities.Profilazione

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.progetto.ecommerce.Retrofit
import com.progetto.ecommerce.databinding.ActivityRecuperaPswBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RecuperaPsw : AppCompatActivity() {
    //FUORI DALLA ONCREATE DEFINISCO LE VARIABILI DI INTERESSE

    private lateinit var binding: ActivityRecuperaPswBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //definisco binding
        binding = ActivityRecuperaPswBinding.inflate(layoutInflater)
        setContentView(binding.root)
        //Inizializza la UI per schermata Login
        initUIRecuperaPsw()
    }

    private fun initUIRecuperaPsw() {

        binding.forgotPswTastoIndietro.setOnClickListener{
            //Torno indietro alla schermata di Login
            val i = Intent(this, Login::class.java)
            startActivity(i)
            finish() //per terminare l'attività corrente e rimuoverla dallo stack
        }

        binding.btnGeneraPswDiRecupero.setOnClickListener {
            val mail = binding.etEmailForgotPassword.text.toString()
            val username = binding.etUsernameForgotPassword.text.toString()

            if (mail.isBlank() ||  username.isBlank()){
                showToast("Assicurati di aver compilato tutti i campi!")
            } else {
                checkMailPerRecupero(username, mail)
            }
            /* Richiamo una funziona che controlla se l'email immessa coincide con quella presente nel dbms,
            Se coincide, verrà generata una psw temporanea e il campo psw per l'utente con quella mail verrà aggiornato ne db */

        }
    }

    private fun checkMailPerRecupero(userInserito: String, mailInserita: String) {
        val json = JsonObject().apply {
            addProperty("username", userInserito)
            addProperty("email", mailInserita)
        }

        Retrofit(applicationContext).retrofit.check_user_and_email(json).enqueue(object : Callback<JsonObject> {
            override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                if (response.isSuccessful) {
                    val resp = response.body()
                    if (resp != null) {
                        when {
                            resp.has("warning") && resp.get("warning").asString == "User not found." -> {
                                showToast("Utente non trovato!")
                                azzeraCampi()
                            }
                            resp.has("error") && resp.get("error").asString == "User already exists." -> {
                                val pswDiRecupero = generateRandomPsw()
                                updatePsw(userInserito, mailInserita, pswDiRecupero)
                                binding.tvDescNuovaPsw!!.visibility = View.VISIBLE
                                binding.tvNuovaPsw!!.text = pswDiRecupero
                                binding.tvNuovaPsw!!.visibility = View.VISIBLE
                            }
                            resp.has("error") -> {
                                showToast(resp.get("error").asString)
                            }
                        }
                    } else {
                        showToast("Errore durante la verifica dell'utente.")
                    }
                } else {
                    showToast("Errore durante la verifica dell'utente.")
                }
            }

            override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                showToast("Errore di connessione")
                Log.i("Failure", t.toString())
            }
        })
    }

    private fun updatePsw(userInserito: String, mailInserita: String, pswDiRecupero: String) {
        val json = JsonObject().apply {
            addProperty("username", userInserito)
            addProperty("email", mailInserita)
            addProperty("pswRecupero", pswDiRecupero)
        }

        Retrofit(applicationContext).retrofit.update_userPsw(json).enqueue(object : Callback<JsonObject> {
            override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                val res = response.body()
                if (res != null && res.has("status")) {
                    showToast("Password ripristinata con successo!")
                } else {
                    showToast("Errore durante l'aggiornamento della password.")
                }
            }

            override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                showToast("Errore di connessione")
                Log.i("Failure", t.toString())
            }
        })
    }

    private fun generateRandomPsw(): String{
        // Viene generata una password casuale basata su 8 caratteri, utilizzando una combinazione di lettere minuscole, lettere maiuscole, numeri e caratteri speciali.
        val lowercaseChars = ('a'..'z') //crea un range che va da 'a' a 'z' e lo assegna alla variabile lowercaseChars
        val uppercaseChars = ('A'..'Z') //crea un range che va da 'A' a 'Z' e lo assegna alla variabile uppercaseChars.
        val digits = ('0'..'9')         //crea un range che va da '0' a '9' e lo assegna alla variabile digits.
        val specialChars = "!@?#" //crea un range che va da '!' a '#' e lo assegna alla variabile specialChars .

        val allChars = lowercaseChars + uppercaseChars + digits + specialChars // concatena tutti i caratteri in un unico insieme di caratteri rappresentato dalla variabile allChars.

        // utilizziamo un ciclo for che itera 8 volte e aggiunge un carattere casuale dalla lista allChars ad ogni iterazione. Alla fine, otteniamo una stringa di 8 caratteri che soddisfa i requisiti 
        val password = buildString {
            for (i in 1..8) {
                append(allChars.random())
            }
        }
        return password
    }

    
    
    
    private fun azzeraCampi() {
        binding.etEmailForgotPassword.setText("")
        binding.etUsernameForgotPassword.setText("")
    }


    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}