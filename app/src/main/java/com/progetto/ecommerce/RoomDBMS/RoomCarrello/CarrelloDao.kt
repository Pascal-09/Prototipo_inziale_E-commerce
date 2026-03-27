package com.progetto.ecommerce.RoomDBMS.RoomCarrello

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.progetto.ecommerce.DataClasses.ArticoloInCarrello
import com.progetto.ecommerce.DataClasses.Carrello


@Dao
interface CarrelloDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserisciNellArticoliInCarrello(articoloInCarrello: ArticoloInCarrello)

    @Query("SELECT * FROM articoli_in_carrello")
    fun getAllArticoliInCarrello(): LiveData<List<ArticoloInCarrello>>

    @Update
    suspend fun aggiornaArticoloInCarrello(articoloInCarrello: ArticoloInCarrello)

    @Delete
    suspend fun rimuoviDallArticoliInCarrello(articoloInCarrello: ArticoloInCarrello)

    @Query("DELETE FROM articoli_in_carrello")
    suspend fun svuotaArticoliInCarrello()
}
