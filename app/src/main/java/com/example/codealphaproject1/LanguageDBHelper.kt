package com.example.codealphaproject1

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class LanguageDBHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_WORDS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_LANGUAGE TEXT NOT NULL,
                $COLUMN_CATEGORY TEXT NOT NULL,
                $COLUMN_WORD TEXT NOT NULL,
                $COLUMN_TRANSLATION TEXT NOT NULL,
                $COLUMN_PRONUNCIATION TEXT NOT NULL,
                $COLUMN_LESSON_DAY INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE $TABLE_QUIZ (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_LANGUAGE TEXT NOT NULL,
                $COLUMN_CATEGORY TEXT NOT NULL,
                $COLUMN_SCORE INTEGER NOT NULL,
                $COLUMN_TOTAL INTEGER NOT NULL,
                $COLUMN_DATE TEXT NOT NULL
            )
            """.trimIndent()
        )
        seedData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_WORDS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_QUIZ")
        onCreate(db)
    }

    private fun seedData(db: SQLiteDatabase) {
        val entries = listOf(
            // Spanish Vocabulary
            word("Spanish", CAT_VOCABULARY, "Hola", "Hello", "OH-lah", 1),
            word("Spanish", CAT_VOCABULARY, "Gracias", "Thank you", "GRAH-see-ahs", 1),
            word("Spanish", CAT_VOCABULARY, "Agua", "Water", "AH-gwah", 1),
            word("Spanish", CAT_VOCABULARY, "Casa", "House", "KAH-sah", 2),
            word("Spanish", CAT_VOCABULARY, "Libro", "Book", "LEE-broh", 2),
            word("Spanish", CAT_VOCABULARY, "Amigo", "Friend", "ah-MEE-goh", 2),
            // Spanish Grammar
            word("Spanish", CAT_GRAMMAR, "Yo soy", "I am", "yoh soy", 1),
            word("Spanish", CAT_GRAMMAR, "Tú eres", "You are", "too EH-res", 1),
            word("Spanish", CAT_GRAMMAR, "Él/Ella es", "He/She is", "el/eh-yah es", 2),
            word("Spanish", CAT_GRAMMAR, "Nosotros somos", "We are", "noh-SOH-tros SOH-mos", 2),
            // Spanish Phrases
            word("Spanish", CAT_PHRASES, "¿Cómo estás?", "How are you?", "KOH-moh es-TAHS", 1),
            word("Spanish", CAT_PHRASES, "Mucho gusto", "Nice to meet you", "MOO-choh GOOS-toh", 1),
            word("Spanish", CAT_PHRASES, "¿Dónde está...?", "Where is...?", "DOHN-deh es-TAH", 2),
            word("Spanish", CAT_PHRASES, "No entiendo", "I don't understand", "noh en-tee-EN-doh", 2),

            // French Vocabulary
            word("French", CAT_VOCABULARY, "Bonjour", "Hello", "bohn-ZHOOR", 1),
            word("French", CAT_VOCABULARY, "Merci", "Thank you", "mehr-SEE", 1),
            word("French", CAT_VOCABULARY, "Eau", "Water", "oh", 1),
            word("French", CAT_VOCABULARY, "Maison", "House", "may-ZOHN", 2),
            word("French", CAT_VOCABULARY, "Livre", "Book", "LEEV-ruh", 2),
            word("French", CAT_VOCABULARY, "Ami", "Friend", "ah-MEE", 2),
            // French Grammar
            word("French", CAT_GRAMMAR, "Je suis", "I am", "zhuh swee", 1),
            word("French", CAT_GRAMMAR, "Tu es", "You are", "too ay", 1),
            word("French", CAT_GRAMMAR, "Il/Elle est", "He/She is", "eel/ell ay", 2),
            word("French", CAT_GRAMMAR, "Nous sommes", "We are", "noo SOM", 2),
            // French Phrases
            word("French", CAT_PHRASES, "Comment allez-vous?", "How are you?", "koh-MAHN ah-lay-VOO", 1),
            word("French", CAT_PHRASES, "Enchanté", "Nice to meet you", "ahn-shahn-TAY", 1),
            word("French", CAT_PHRASES, "Où est...?", "Where is...?", "oo ay", 2),
            word("French", CAT_PHRASES, "Je ne comprends pas", "I don't understand", "zhuh nuh kohn-PRAHN pah", 2),

            // German Vocabulary
            word("German", CAT_VOCABULARY, "Hallo", "Hello", "HAH-loh", 1),
            word("German", CAT_VOCABULARY, "Danke", "Thank you", "DAHN-kuh", 1),
            word("German", CAT_VOCABULARY, "Wasser", "Water", "VAH-ser", 1),
            word("German", CAT_VOCABULARY, "Haus", "House", "hows", 2),
            word("German", CAT_VOCABULARY, "Buch", "Book", "bookh", 2),
            word("German", CAT_VOCABULARY, "Freund", "Friend", "froynt", 2),
            // German Grammar
            word("German", CAT_GRAMMAR, "Ich bin", "I am", "ikh bin", 1),
            word("German", CAT_GRAMMAR, "Du bist", "You are", "doo bist", 1),
            word("German", CAT_GRAMMAR, "Er/Sie ist", "He/She is", "air/zee ist", 2),
            word("German", CAT_GRAMMAR, "Wir sind", "We are", "veer zint", 2),
            // German Phrases
            word("German", CAT_PHRASES, "Wie geht es dir?", "How are you?", "vee gayt es deer", 1),
            word("German", CAT_PHRASES, "Freut mich", "Nice to meet you", "froyt mikh", 1),
            word("German", CAT_PHRASES, "Wo ist...?", "Where is...?", "voh ist", 2),
            word("German", CAT_PHRASES, "Ich verstehe nicht", "I don't understand", "ikh fer-SHTAY-uh nikht", 2)
        )
        entries.forEach { insertWord(db, it) }
    }

    private fun word(
        language: String,
        category: String,
        word: String,
        translation: String,
        pronunciation: String,
        lessonDay: Int
    ) = LanguageWord(0, language, category, word, translation, pronunciation, lessonDay)

    private fun insertWord(db: SQLiteDatabase, entry: LanguageWord) {
        val values = ContentValues().apply {
            put(COLUMN_LANGUAGE, entry.language)
            put(COLUMN_CATEGORY, entry.category)
            put(COLUMN_WORD, entry.word)
            put(COLUMN_TRANSLATION, entry.translation)
            put(COLUMN_PRONUNCIATION, entry.pronunciation)
            put(COLUMN_LESSON_DAY, entry.lessonDay)
        }
        db.insert(TABLE_WORDS, null, values)
    }

    fun getWords(language: String, category: String): List<LanguageWord> {
        val words = mutableListOf<LanguageWord>()
        readableDatabase.query(
            TABLE_WORDS,
            null,
            "$COLUMN_LANGUAGE = ? AND $COLUMN_CATEGORY = ?",
            arrayOf(language, category),
            null, null,
            "$COLUMN_LESSON_DAY ASC, $COLUMN_ID ASC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                words.add(cursor.toWord())
            }
        }
        return words
    }

    fun getDailyLesson(language: String, day: Int): List<LanguageWord> {
        val words = mutableListOf<LanguageWord>()
        readableDatabase.query(
            TABLE_WORDS,
            null,
            "$COLUMN_LANGUAGE = ? AND $COLUMN_LESSON_DAY = ?",
            arrayOf(language, day.toString()),
            null, null,
            "$COLUMN_CATEGORY ASC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                words.add(cursor.toWord())
            }
        }
        return words
    }

    fun getWordCount(language: String): Int {
        readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_WORDS WHERE $COLUMN_LANGUAGE = ?",
            arrayOf(language)
        ).use { cursor ->
            if (cursor.moveToFirst()) return cursor.getInt(0)
        }
        return 0
    }

    fun saveQuizResult(language: String, category: String, score: Int, total: Int, date: String) {
        val values = ContentValues().apply {
            put(COLUMN_LANGUAGE, language)
            put(COLUMN_CATEGORY, category)
            put(COLUMN_SCORE, score)
            put(COLUMN_TOTAL, total)
            put(COLUMN_DATE, date)
        }
        writableDatabase.insert(TABLE_QUIZ, null, values)
    }

    fun getBestQuizScore(language: String, category: String): QuizResult? {
        readableDatabase.rawQuery(
            """
            SELECT $COLUMN_SCORE, $COLUMN_TOTAL FROM $TABLE_QUIZ
            WHERE $COLUMN_LANGUAGE = ? AND $COLUMN_CATEGORY = ?
            ORDER BY ($COLUMN_SCORE * 1.0 / $COLUMN_TOTAL) DESC
            LIMIT 1
            """.trimIndent(),
            arrayOf(language, category)
        ).use { cursor ->
            if (cursor.moveToFirst()) {
                return QuizResult(cursor.getInt(0), cursor.getInt(1))
            }
        }
        return null
    }

    fun getQuizAttempts(language: String): Int {
        readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_QUIZ WHERE $COLUMN_LANGUAGE = ?",
            arrayOf(language)
        ).use { cursor ->
            if (cursor.moveToFirst()) return cursor.getInt(0)
        }
        return 0
    }

    private fun android.database.Cursor.toWord(): LanguageWord {
        return LanguageWord(
            id = getInt(getColumnIndexOrThrow(COLUMN_ID)),
            language = getString(getColumnIndexOrThrow(COLUMN_LANGUAGE)),
            category = getString(getColumnIndexOrThrow(COLUMN_CATEGORY)),
            word = getString(getColumnIndexOrThrow(COLUMN_WORD)),
            translation = getString(getColumnIndexOrThrow(COLUMN_TRANSLATION)),
            pronunciation = getString(getColumnIndexOrThrow(COLUMN_PRONUNCIATION)),
            lessonDay = getInt(getColumnIndexOrThrow(COLUMN_LESSON_DAY))
        )
    }

    companion object {
        const val CAT_VOCABULARY = "Vocabulary"
        const val CAT_GRAMMAR = "Grammar"
        const val CAT_PHRASES = "Phrases"

        private const val DATABASE_NAME = "language_db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_WORDS = "language_words"
        private const val TABLE_QUIZ = "quiz_results"
        private const val COLUMN_ID = "_id"
        private const val COLUMN_LANGUAGE = "language"
        private const val COLUMN_CATEGORY = "category"
        private const val COLUMN_WORD = "word"
        private const val COLUMN_TRANSLATION = "translation"
        private const val COLUMN_PRONUNCIATION = "pronunciation"
        private const val COLUMN_LESSON_DAY = "lesson_day"
        private const val COLUMN_SCORE = "score"
        private const val COLUMN_TOTAL = "total"
        private const val COLUMN_DATE = "quiz_date"
    }
}
