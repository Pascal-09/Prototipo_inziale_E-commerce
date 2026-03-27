package com.progetto.ecommerce.RoomDBMS.RoomPreferiti

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.progetto.ecommerce.DataClasses.Articolo

@Dao
interface ArticoloDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(articolo: Articolo)

    @Query("SELECT * FROM articoli WHERE isPreferito = 1")
    fun getPreferiti(): LiveData<List<Articolo>>

    @Update
    suspend fun update(articolo: Articolo)
}