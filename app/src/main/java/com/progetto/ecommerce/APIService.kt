package com.example.progetto

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Url



interface APIService {

    @GET("user/")
    fun get_user() : Call<JsonObject>

    @PUT("user/update")
    fun update_user(@Body json : JsonObject) : Call<JsonObject>

    @POST("login/")
    fun login(@Body json : JsonObject) : Call<JsonObject>

    @POST("logout/")
    fun logout() : Call<JsonObject>

    @DELETE("user/delete")
    fun delete_user() : Call<JsonObject>

    @PUT("user/")
fun create_user(@Body coso: JsonObject): Call<JsonObject>

    @POST("user/")
    fun check_user(@Body coso: JsonObject) : Call<JsonObject>

    @GET("items/{cat}")
    fun get_items_by_cat(@Path("cat") cat: String) : Call<JsonArray>


    @POST("shipping/")
    fun create_shipping(@Body coso: JsonObject) : Call<JsonObject>

    @GET("shipping/")
    fun fetch_shippings() : Call<JsonArray>

    @POST("shipping/update/")
    fun update_shipping_status(@Body coso : JsonObject) : Call<JsonObject>

    @DELETE("shipping/{id}")
    fun delete_shipping(@Path("id") id : Int) : Call<JsonObject>

    @GET
    fun image(@Url url: String) : Call <ResponseBody>




    // Funzione che effettua una chiamata retrofit per controllare se esiste un utente il cui userName e la cui email sono uguali a quelle inserite nei campi di testo.
    @POST("user/checkEmailAndUser")
    fun check_user_and_email(@Body coso: JsonObject) : Call<JsonObject>

    // Funzione che effettua una chiamata retrofit per aggiornare la psw dell'utente con quella nuova generata randomicamente dal sistema.
    @PUT("user/updatePsw")
    fun update_userPsw(@Body json : JsonObject) : Call<JsonObject>



}
