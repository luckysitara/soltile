package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {

    @Query("SELECT * FROM song_records")
    fun getAllSongRecords(): Flow<List<SongRecord>>

    @Query("SELECT * FROM song_records WHERE songId = :songId")
    fun getSongRecord(songId: String): Flow<SongRecord?>

    @Query("SELECT * FROM song_records WHERE songId = :songId")
    suspend fun getSongRecordSync(songId: String): SongRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateSongRecord(record: SongRecord)

    @Query("SELECT * FROM user_stats WHERE id = 1")
    fun getUserStats(): Flow<UserStats?>

    @Query("SELECT * FROM user_stats WHERE id = 1")
    suspend fun getUserStatsSync(): UserStats?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUserStats(stats: UserStats)

    @Query("SELECT * FROM unlocked_skins")
    fun getUnlockedSkins(): Flow<List<UnlockedSkin>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUnlockedSkin(skin: UnlockedSkin)

    @Query("SELECT * FROM unlocked_instruments")
    fun getUnlockedInstruments(): Flow<List<UnlockedInstrument>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUnlockedInstrument(instrument: UnlockedInstrument)

    @Query("SELECT * FROM achievements")
    fun getAllAchievements(): Flow<List<Achievement>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievements(achievements: List<Achievement>)

    @Update
    suspend fun updateAchievement(achievement: Achievement)

    @Query("SELECT * FROM custom_songs ORDER BY importedAt DESC")
    fun getAllCustomSongs(): Flow<List<CustomSongEntity>>

    @Query("SELECT * FROM custom_songs WHERE id = :id")
    suspend fun getCustomSongById(id: String): CustomSongEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomSong(song: CustomSongEntity)

    @Query("DELETE FROM custom_songs WHERE id = :id")
    suspend fun deleteCustomSong(id: String)
}
