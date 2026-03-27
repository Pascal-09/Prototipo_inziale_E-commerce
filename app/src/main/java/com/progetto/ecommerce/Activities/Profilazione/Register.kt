package com.progetto.ecommerce.Activities.Profilazione

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.progetto.ecommerce.Retrofit
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.progetto.ecommerce.databinding.ActivityRegisterBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
class Register : AppCompatActivity() {
    //FUORI DALLA ONCREATE DEFINISCO LE VARIABILI DI INTERESSE

    private lateinit var binding: ActivityRegisterBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //definisco binding
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //Inizializza la UI per Registrazione Account
        initUIRegister()
    }

    private fun initUIRegister() {
        /*Per ogni elemento cliccabile che occorre nella schermata di Registrazione
          definisco su quell'oggetto cliccabile un setOnClickListener per definirne il comportamento:
          Si osservi che per accedere (cliccare) agli elementi della schermata di Registrazione, e quindi definirne il comportamento (per esempio far partire una nuova activity),
          occorre richiamare I NOMI DELLE VIEW PER COME SONO STATI DEFINITI NEL LAYOUT (E NON I RISPETTIVI ID) e su di essi il metodo setOnClickListener*/

        binding.registerTastoIndietro.setOnClickListener{
            //Torno indietro alla schermata di Login
            val i = Intent(this, Login::class.java)
            startActivity(i)
            finish() //per terminare l'attività corrente (registrazione) e rimuoverla dallo stack
        }

        binding.registerBtnCreaAccount.setOnClickListener{
            val name = binding.registerEtNomeCompleto.text.toString()
            val username = binding.registerEtUsername.text.toString()
            val email = binding.registerEtEmail.text.toString()
            val address = binding.registerEtIndirizzoDiSpedizione?.text.toString()
            val numTelefono = binding.registerEtTelefono.text.toString()
            val pass = binding.registerEtPassword.text.toString()
            val pass2 = binding.registerEtPasswordConfirm.text.toString()

            binding.accettaTerminiCheckbox.setOnClickListener {
                binding.accettaTerminiCheckbox.setTextColor(ColorStateList.valueOf(Color.BLACK))
            }

            val emailPattern = Regex("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}\$")
            if(!email.matches(emailPattern))
            {
                Toast.makeText(this, "Formato email non valido!", Toast.LENGTH_SHORT).show()
                binding.registerEtEmail.setText("")
            }

            val passwordPattern = Regex("^(?=.*[0-9])(?=.*[A-Z])(?=.*[!@#\$%^&*()-_=+\\\\|\\[{\\]};:'\",<.>/?]).{8,}$")


            // Richiama funzione che fa una query per l'inserimento di un account nel dbms
            if(pass == pass2)
            {
                if (pass.matches(passwordPattern))
                {
                    if(binding.accettaTerminiCheckbox.isChecked)
                        createAccount(name, username, email, numTelefono, address, pass)
                    else
                    {
                        Toast.makeText(this, "Devi accettare i termini di servizio!", Toast.LENGTH_SHORT).show()
                        binding.accettaTerminiCheckbox.setTextColor(ColorStateList.valueOf(Color.RED))
                    }
                }
                else
                {
                    Toast.makeText(this,"Almeno 8 caratteri, una maiuscola, un carattere speciale, un numero.", Toast.LENGTH_SHORT).show()
                    binding.registerEtPassword.setText("")
                    binding.registerEtPasswordConfirm.setText("")
                }
            }
            else
            {
                Toast.makeText(this, "Errore! Le password non corrispondono", Toast.LENGTH_SHORT).show()
                binding.registerEtPasswordConfirm.setText("")
                binding.registerEtPassword.setText("")
            }
        }
    }

    //Definisco la funzione che permetterà la creazione dell'account
   private fun createAccount(name: String, username : String, email: String, numTelefono: String, address: String, password : String)
   {
       val gson = Gson()
       val string = "{\"username\": ${username}, \n \"email\": ${email}, \n \"nome\": ${name}, \n" +
               "\"numTelefono\": ${numTelefono}, \n" +
               "\"password\": ${password}, \n" + "\"indirizzo\": ${address}}"
       val json = gson.fromJson(string, JsonObject::class.java)

       Log.i("test", json.toString())

       Retrofit(applicationContext).retrofit.check_user(json).enqueue(
           object : Callback<JsonObject>
           {
               override fun onResponse(call: Call<JsonObject>?, response: Response<JsonObject>?) {
                   if(response!!.isSuccessful)
                   {
                       val resp = response.body()
                       val code = resp.get("error")
                       if(code != null)
                       {
                           Log.i("Error", code.toString())
                           Toast.makeText(applicationContext, code.toString(), Toast.LENGTH_SHORT).show()
                           azzeraCampi()
                       }

                       else if(resp.get("warning").toString() != "")
                       {
                           Retrofit(applicationContext).retrofit.create_user(json).enqueue(
                               object : Callback<JsonObject>
                               {
                                   override fun onResponse(call: Call<JsonObject>?, response: Response<JsonObject>?)
                                   {
                                       if(response!!.isSuccessful)
                                       {
                                           val field = response.body()
                                           Log.i("Success", "User: ${field.get("id")} - ${field.get("username")}")
                                           Toast.makeText(applicationContext, "L'account è stato creato con successo!", Toast.LENGTH_SHORT).show()
                                       }
                                   }

                                   override fun onFailure(call: Call<JsonObject>?, t: Throwable?)
                                   {
                                       Log.e("Error", "Something went terribly wrong!")
                                   }

                               }
                           )
                       }
                       else
                       {
                           Log.i("Error2", "i have no idea what's going on!")
                       }
                   }
               }
               override fun onFailure(call: Call<JsonObject>?, t: Throwable?) {
                   Log.i("Failure", t.toString())
               }
           }
       )
   }

    private fun azzeraCampi() //ovvio
    {
        binding.registerEtUsername.setText("")
        binding.registerEtPassword.setText("")
        binding.registerEtPasswordConfirm.setText("")
        binding.registerEtEmail.setText("")
        binding.registerEtNomeCompleto.setText("")
        binding.registerEtTelefono.setText("")
        binding.registerEtIndirizzoDiSpedizione?.setText("")
    }
}