package at.doubleyou.paketshop

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class ParcelRecord(
    val id: Long,
    val code: String,
    val carrier: String,
    val symbology: String,
    val createdAt: Long
)

class ParcelStore(context: Context) : SQLiteOpenHelper(context, "paketshop-local.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE parcels (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                code TEXT NOT NULL UNIQUE,
                carrier TEXT NOT NULL,
                symbology TEXT NOT NULL,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Versioned migrations must be added here; never drop parcel data automatically.
    }

    fun add(code: String, carrier: String, symbology: String): Boolean {
        val values = ContentValues().apply {
            put("code", code)
            put("carrier", carrier)
            put("symbology", symbology)
            put("created_at", System.currentTimeMillis())
        }
        return writableDatabase.insertWithOnConflict(
            "parcels",
            null,
            values,
            SQLiteDatabase.CONFLICT_IGNORE
        ) != -1L
    }

    fun all(): List<ParcelRecord> {
        val result = mutableListOf<ParcelRecord>()
        readableDatabase.query(
            "parcels",
            arrayOf("id", "code", "carrier", "symbology", "created_at"),
            null,
            null,
            null,
            null,
            "id DESC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result += ParcelRecord(
                    id = cursor.getLong(0),
                    code = cursor.getString(1),
                    carrier = cursor.getString(2),
                    symbology = cursor.getString(3),
                    createdAt = cursor.getLong(4)
                )
            }
        }
        return result
    }
}
