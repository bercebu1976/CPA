package com.example.pokerleague.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.pokerleague.data.model.Player
import com.example.pokerleague.data.model.Tournament
import com.example.pokerleague.data.model.TournamentResult

@Database(
    entities = [Player::class, Tournament::class, TournamentResult::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun playerDao(): PlayerDao
    abstract fun tournamentDao(): TournamentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "poker_league_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
