package com.example.codealphaproject1

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class FlashcardDBHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_NAME (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_QUESTION TEXT NOT NULL,
                $COLUMN_ANSWER TEXT NOT NULL
            )
            """.trimIndent()
        )
        seedDefaultCards(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    private fun seedDefaultCards(db: SQLiteDatabase) {
        val defaults = listOf(
            "What is the capital of France?" to "Paris",
            "What is the largest planet in our solar system?" to "Jupiter",
            "Who painted the Mona Lisa?" to "Leonardo da Vinci",
            "What is the chemical symbol for gold?" to "Au",
            "What is 7 × 8?" to "56"
        )
        defaults.forEach { (question, answer) ->
            insertCard(db, question, answer)
        }
    }

    fun getAllCards(): List<FlashCard> {
        val cards = mutableListOf<FlashCard>()
        readableDatabase.query(
            TABLE_NAME,
            arrayOf(COLUMN_ID, COLUMN_QUESTION, COLUMN_ANSWER),
            null, null, null, null,
            "$COLUMN_ID ASC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                cards.add(
                    FlashCard(
                        id = cursor.getInt(0),
                        question = cursor.getString(1),
                        answer = cursor.getString(2)
                    )
                )
            }
        }
        return cards
    }

    fun insertCard(question: String, answer: String): Long {
        return insertCard(writableDatabase, question, answer)
    }

    private fun insertCard(db: SQLiteDatabase, question: String, answer: String): Long {
        val values = ContentValues().apply {
            put(COLUMN_QUESTION, question)
            put(COLUMN_ANSWER, answer)
        }
        return db.insert(TABLE_NAME, null, values)
    }

    fun updateCard(id: Int, question: String, answer: String): Int {
        val values = ContentValues().apply {
            put(COLUMN_QUESTION, question)
            put(COLUMN_ANSWER, answer)
        }
        return writableDatabase.update(
            TABLE_NAME,
            values,
            "$COLUMN_ID = ?",
            arrayOf(id.toString())
        )
    }

    fun deleteCard(id: Int): Int {
        return writableDatabase.delete(
            TABLE_NAME,
            "$COLUMN_ID = ?",
            arrayOf(id.toString())
        )
    }

    companion object {
        private const val DATABASE_NAME = "flashcard_db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_NAME = "flashcards"
        private const val COLUMN_ID = "_id"
        private const val COLUMN_QUESTION = "question"
        private const val COLUMN_ANSWER = "answer"
    }
}
