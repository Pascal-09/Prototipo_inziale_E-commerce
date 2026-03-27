package com.progetto.ecommerce.Activities.Profilazione
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.progetto.ecommerce.Activities.HomePage
import com.progetto.ecommerce.Retrofit
import com.progetto.ecommerce.databinding.ActivityLoginBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class Login : AppCompatActivity() {

    //FUORI DALLA ONCREATE DEFINISCO LE VARIABILI DI INTERESSE

    private lateinit var binding: ActivityLoginBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //definisco binding
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //Inizializza la UI per schermata Login
        initUILogin()

    }

    private fun initUILogin() {

        /*Per ogni elemento cliccabile che occorre nella schermata di Login
        definisco su quell'oggetto cliccabile un setOnClickListener per definirne il comportamento:
            -> Si osservi che per accedere (cliccare) agli elementi della schermata di Login, e quindi definirne il comportamento (per esempio far partire una nuova activity),
               occorre richiamare I NOMI DELLE VIEW PER COME SONO STATI DEFINITI NEL LAYOUT (E NON I RISPETTIVI ID) e su di essi il metodo setOnClickListener*/


        binding.btnAccedi.setOnClickListener{
            val email = binding.etEmailUsername?.text.toString()
            val psw = binding.etPassword.text.toString()
            /* Richiamo una funziona che controlla le credenziali immesse con quelle presenti nel dbms,
                Se esse sono esistono, verrà avviata la nuova activity direttamente dentro suddetta funzione */

            checkAccount(this,email, psw)

        }

        binding.tvRegistrati.setOnClickListener{
            //Avvio l'attività che permette di registrare un nuovo account al click sulla textview Registrati
            val i = Intent(this, Register::class.java)
            startActivity(i) //non termino l'activity Login corrente
        }

        binding.tvPswDimenticata.setOnClickListener{
            //Avvio l'attività che permette di recuperare la psw al click sulla textview Hai dimenticato la password?
            val i = Intent(this, RecuperaPsw::class.java)
            startActivity(i) //non termino l'activity Login corrente
        }

    }

    private fun checkAccount(context: Context, email: String, psw: String){
        val gson = Gson()
        val string = "{\"username\": ${email}, \n \"password\": ${psw}}"
        Log.i("prova", string)

        try
        {
            val json = gson.fromJson(string, JsonObject::class.java)

            Retrofit(context).retrofit.login(json).enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>?, response: Response<JsonObject>?) {
                    val tag = response?.body()
                    Log.i("tag", tag.toString())
                    if (tag != null) {
                        if (tag.get("passError") != null) {
                            binding.etPassword.setText("")
                            Toast.makeText(
                                applicationContext,
                                "Password errata!",
                                Toast.LENGTH_SHORT
                            )
                                .show()
                        } else if (tag.get("unameOrEmailError") != null) {
                            binding.etEmailUsername!!.setText("")
                            binding.etPassword.setText("")
                            Toast.makeText(
                                applicationContext,
                                "Credenziali errate!",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else if (tag.get("user_id") != null) {
                            val id = tag.get("user_id").asInt //L'id viene ottenuto come un Intero
                            val sharedPreferences = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
                            val editor = sharedPreferences.edit()
                            editor.putInt("user_id", id)
                            editor.apply()
                            Log.i("ok", tag.toString())

                            // all'interno di suddetta funzione vi sarà un'istruzione che in caso d successo dovrebbe essere la seguente:
                            val i = Intent(applicationContext, HomePage::class.java)
                            Log.i("prova ad entrare", "prova")
                            startActivity(i)
                            finish() //per terminare l'attività corrente (Login)
                        }
                    }
                }

                override fun onFailure(call: Call<JsonObject>?, t: Throwable?) {
                    Log.e("Error", t.toString())
                }
            })
        }
        catch (e : Exception)
        {
            Log.i("Error", e.toString())
        }
    }
}