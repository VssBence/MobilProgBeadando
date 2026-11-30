package hu.android.f1.data

import android.arch.persistence.room.ColumnInfo
import android.arch.persistence.room.Entity
import android.arch.persistence.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "race")
data class Race(@PrimaryKey(autoGenerate = true) var raceId: Long?,
                @ColumnInfo(name = "name") var name: String,
                @ColumnInfo(name = "country") var country: String,
                @ColumnInfo(name = "date") var date: String,
                @ColumnInfo(name = "winner") var winner: String,
                @ColumnInfo(name = "watched") var watched: Boolean
) : Serializable
