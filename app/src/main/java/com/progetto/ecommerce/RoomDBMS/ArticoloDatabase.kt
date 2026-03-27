package com.progetto.ecommerce.RoomDBMS

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.progetto.ecommerce.FunzioniUtili.ArticoloConverters
import com.progetto.ecommerce.FunzioniUtili.ArticoloInCarrelloConverters

import com.progetto.ecommerce.FunzioniUtili.CarrelloConverters
import com.progetto.ecommerce.DataClasses.Articolo
import com.progetto.ecommerce.DataClasses.ArticoloInCarrello
import com.progetto.ecommerce.DataClasses.Carrello
import com.progetto.ecommerce.RoomDBMS.RoomCarrello.CarrelloDao
import com.progetto.ecommerce.RoomDBMS.RoomPreferiti.ArticoloDao

@Database(entities = [Articolo::class, Carrello::class, ArticoloInCarrello::class], version = 1, exportSchema = false)
@TypeConverters(CarrelloConverters::class, ArticoloInCarrelloConverters::class, ArticoloConverters::class)
abstract class ArticoloDatabase : RoomDatabase() {
    abstract fun articoloDao(): ArticoloDao
    abstract fun carrelloDao(): CarrelloDao
    companion object{
        @Volatile
        private var INSTANCE: ArticoloDatabase? = null

        fun getDatabase(context: Context): ArticoloDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ArticoloDatabase::class.java,
                    "articoli_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}