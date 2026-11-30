package hu.android.f1.data

import android.arch.persistence.room.Dao
import android.arch.persistence.room.Delete
import android.arch.persistence.room.Insert
import android.arch.persistence.room.Query
import android.arch.persistence.room.Update

@Dao
interface RaceDAO {

    @Query("SELECT * FROM race ORDER BY date")
    fun findAllByDate(): List<Race>

    @Query("SELECT * FROM race ORDER BY name")
    fun findAllByName(): List<Race>

    @Query("SELECT * FROM race WHERE watched = 0 ORDER BY date")
    fun findNotWatchedByDate(): List<Race>

    @Query("SELECT * FROM race WHERE watched = 0 ORDER BY name")
    fun findNotWatchedByName(): List<Race>

    @Insert
    fun insertRace(race: Race): Long

    @Delete
    fun deleteRace(race: Race)

    @Update
    fun updateRace(race: Race)

    @Query("DELETE FROM race")
    fun deleteAll()
}
