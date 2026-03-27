package com.progetto.ecommerce
import android.content.Context
import com.example.progetto.APIService
import com.progetto.ecommerce.Interceptors.*
import dagger.Provides
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Inject
import javax.inject.Singleton

class Retrofit @Inject constructor(context: Context) {

    private val mContext = context

    @Singleton
    @Provides
    fun initConnection(): Retrofit {
        val clientCookie: OkHttpClient
        val builder = OkHttpClient.Builder()
            .addInterceptor(AddCookiesInterceptors(mContext))
            .addInterceptor(ReceivedCookiesInterceptor(mContext))
        clientCookie = builder.build()


        return Retrofit.Builder()
            .baseUrl("http://192.168.1.104:9000/pwm/")
            .addConverterFactory(GsonConverterFactory.create())
            .client(clientCookie)
            .build()
    }

    val retrofit by lazy {
        this.initConnection().create(APIService::class.java)
    }
}