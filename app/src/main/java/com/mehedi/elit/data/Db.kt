package com.mehedi.elit.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

/**
 * Room stores only user data (bookmarks, notes, attempts, sessions, imported
 * PDFs, flashcard state). The bundled learning content itself is parsed from the
 * bundled assets/content.json on each launch — simpler and compile-safer than
 * seeding 800+ rows, and content updates ship with the APK.
 */

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String, // "type:refId"
    val type: String, // topic | page | mcq | flashcard | pdfpage
    val refId: String,
    val title: String,
    val createdAt: Long
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: String, // refId, e.g. "topic:romantic", "page:90", "personal:<ts>"
    val refId: String,
    val title: String,
    val body: String,
    val updatedAt: Long
)

@Entity(tableName = "attempts")
data class AttemptEntity(
    @PrimaryKey(autoGenerate = true) val rowId: Long = 0,
    val questionId: String,
    val topicId: String,
    val selected: Int,
    val correct: Boolean,
    val mode: String,
    val ts: Long
)

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val rowId: Long = 0,
    val mode: String,
    val topicId: String,
    val total: Int,
    val correct: Int,
    val ts: Long
)

@Entity(tableName = "pdf_docs")
data class PdfDocEntity(
    @PrimaryKey val uriString: String,
    val name: String,
    val pageCount: Int,
    val lastPage: Int,
    val addedAt: Long
)

@Entity(tableName = "flash_state")
data class FlashStateEntity(
    @PrimaryKey val cardId: String,
    val known: Boolean,
    val updatedAt: Long
)

@Dao
interface ElitDao {

    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun bookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(b: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmark(id: String)

    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun notes(): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(n: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNote(id: String)

    @Query("SELECT * FROM attempts ORDER BY ts ASC")
    fun attempts(): Flow<List<AttemptEntity>>

    @Insert
    suspend fun insertAttempts(list: List<AttemptEntity>)

    @Query("SELECT * FROM sessions ORDER BY ts DESC")
    fun sessions(): Flow<List<SessionEntity>>

    @Insert
    suspend fun insertSession(s: SessionEntity)

    @Query("SELECT * FROM pdf_docs ORDER BY addedAt DESC")
    fun pdfDocs(): Flow<List<PdfDocEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPdfDoc(d: PdfDocEntity)

    @Query("UPDATE pdf_docs SET lastPage = :page WHERE uriString = :uri")
    suspend fun updatePdfPage(uri: String, page: Int)

    @Query("DELETE FROM pdf_docs WHERE uriString = :uri")
    suspend fun deletePdfDoc(uri: String)

    @Query("SELECT * FROM flash_state")
    fun flashState(): Flow<List<FlashStateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlashState(s: FlashStateEntity)

    @Query("DELETE FROM attempts")
    suspend fun clearAttempts()

    @Query("DELETE FROM sessions")
    suspend fun clearSessions()
}

@Database(
    entities = [
        BookmarkEntity::class,
        NoteEntity::class,
        AttemptEntity::class,
        SessionEntity::class,
        PdfDocEntity::class,
        FlashStateEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ElitDatabase : RoomDatabase() {
    abstract fun dao(): ElitDao

    companion object {
        @Volatile
        private var instance: ElitDatabase? = null

        fun get(context: Context): ElitDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ElitDatabase::class.java,
                    "elit.db"
                ).fallbackToDestructiveMigration().build().also { instance = it }
            }
    }
}
