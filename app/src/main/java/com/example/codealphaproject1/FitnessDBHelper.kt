package com.example.codealphaproject1

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class FitnessDBHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val dayLabelFormat = SimpleDateFormat("EEE", Locale.getDefault())

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_NAME (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_DATE TEXT NOT NULL,
                $COLUMN_ACTIVITY TEXT NOT NULL,
                $COLUMN_DURATION INTEGER NOT NULL,
                $COLUMN_CALORIES INTEGER NOT NULL,
                $COLUMN_STEPS INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun insertEntry(
        activityType: String,
        durationMinutes: Int,
        calories: Int,
        steps: Int,
        date: String = today()
    ): Long {
        val values = ContentValues().apply {
            put(COLUMN_DATE, date)
            put(COLUMN_ACTIVITY, activityType)
            put(COLUMN_DURATION, durationMinutes)
            put(COLUMN_CALORIES, calories)
            put(COLUMN_STEPS, steps)
        }
        return writableDatabase.insert(TABLE_NAME, null, values)
    }

    fun getSummaryForDate(date: String): DailySummary {
        var steps = 0
        var calories = 0
        var minutes = 0
        readableDatabase.rawQuery(
            """
            SELECT SUM($COLUMN_STEPS), SUM($COLUMN_CALORIES), SUM($COLUMN_DURATION)
            FROM $TABLE_NAME WHERE $COLUMN_DATE = ?
            """.trimIndent(),
            arrayOf(date)
        ).use { cursor ->
            if (cursor.moveToFirst()) {
                steps = cursor.getInt(0)
                calories = cursor.getInt(1)
                minutes = cursor.getInt(2)
            }
        }
        return DailySummary(steps, calories, minutes)
    }

    fun getWeeklySummaries(): List<Pair<String, DailySummary>> {
        val calendar = Calendar.getInstance()
        val results = mutableListOf<Pair<String, DailySummary>>()
        repeat(7) { offset ->
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -6 + offset)
            val date = dateFormat.format(calendar.time)
            val label = dayLabelFormat.format(calendar.time)
            results.add(label to getSummaryForDate(date))
        }
        return results
    }

    fun today(): String = dateFormat.format(Date())

    companion object {
        private const val DATABASE_NAME = "fitness_db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_NAME = "fitness_logs"
        private const val COLUMN_ID = "_id"
        private const val COLUMN_DATE = "log_date"
        private const val COLUMN_ACTIVITY = "activity_type"
        private const val COLUMN_DURATION = "duration_minutes"
        private const val COLUMN_CALORIES = "calories"
        private const val COLUMN_STEPS = "steps"

        const val GOAL_STEPS = 10_000
        const val GOAL_CALORIES = 500
        const val GOAL_MINUTES = 60
    }
}
