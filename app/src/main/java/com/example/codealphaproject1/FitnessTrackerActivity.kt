package com.example.codealphaproject1

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.min

class FitnessTrackerActivity : AppCompatActivity() {

    private lateinit var dbHelper: FitnessDBHelper
    private lateinit var stepsValueText: TextView
    private lateinit var caloriesValueText: TextView
    private lateinit var workoutValueText: TextView
    private lateinit var stepsProgress: ProgressBar
    private lateinit var caloriesProgress: ProgressBar
    private lateinit var workoutProgress: ProgressBar
    private lateinit var weeklyChartContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_fitness_tracker)

        dbHelper = FitnessDBHelper(this)
        bindViews()
        setupToolbar()
        findViewById<MaterialButton>(R.id.logActivityBtn).setOnClickListener {
            showLogDialog()
        }
        refreshDashboard()
    }

    private fun bindViews() {
        stepsValueText = findViewById(R.id.stepsValueText)
        caloriesValueText = findViewById(R.id.caloriesValueText)
        workoutValueText = findViewById(R.id.workoutValueText)
        stepsProgress = findViewById(R.id.stepsProgress)
        caloriesProgress = findViewById(R.id.caloriesProgress)
        workoutProgress = findViewById(R.id.workoutProgress)
        weeklyChartContainer = findViewById(R.id.weeklyChartContainer)
    }

    private fun setupToolbar() {
        findViewById<MaterialToolbar>(R.id.toolbar).setNavigationOnClickListener {
            finish()
        }
    }

    private fun refreshDashboard() {
        val today = dbHelper.getSummaryForDate(dbHelper.today())
        updateTodaySummary(today)
        updateWeeklyChart()
    }

    private fun updateTodaySummary(summary: DailySummary) {
        val formatter = NumberFormat.getNumberInstance(Locale.getDefault())

        stepsValueText.text = getString(
            R.string.steps_format,
            formatter.format(summary.totalSteps)
        )
        caloriesValueText.text = getString(
            R.string.calories_format,
            summary.totalCalories
        )
        workoutValueText.text = getString(
            R.string.workout_format,
            summary.totalMinutes
        )

        stepsProgress.progress = progressPercent(summary.totalSteps, FitnessDBHelper.GOAL_STEPS)
        caloriesProgress.progress = progressPercent(summary.totalCalories, FitnessDBHelper.GOAL_CALORIES)
        workoutProgress.progress = progressPercent(summary.totalMinutes, FitnessDBHelper.GOAL_MINUTES)
    }

    private fun updateWeeklyChart() {
        weeklyChartContainer.removeAllViews()
        val inflater = LayoutInflater.from(this)
        val weeklyData = dbHelper.getWeeklySummaries()

        weeklyData.forEach { (day, summary) ->
            val itemView = inflater.inflate(R.layout.item_weekly_bar, weeklyChartContainer, false)
            itemView.findViewById<TextView>(R.id.dayLabel).text = day
            itemView.findViewById<ProgressBar>(R.id.dayProgress).progress =
                progressPercent(summary.totalSteps, FitnessDBHelper.GOAL_STEPS)
            itemView.findViewById<TextView>(R.id.dayStepsText).text =
                NumberFormat.getNumberInstance(Locale.getDefault()).format(summary.totalSteps)
            weeklyChartContainer.addView(itemView)
        }
    }

    private fun progressPercent(value: Int, goal: Int): Int {
        if (goal <= 0) return 0
        return min(100, (value * 100) / goal)
    }

    private fun showLogDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_log_fitness, null)
        val activityInput = dialogView.findViewById<TextInputEditText>(R.id.activityTypeInput)
        val durationInput = dialogView.findViewById<TextInputEditText>(R.id.durationInput)
        val caloriesInput = dialogView.findViewById<TextInputEditText>(R.id.caloriesInput)
        val stepsInput = dialogView.findViewById<TextInputEditText>(R.id.stepsInput)

        AlertDialog.Builder(this)
            .setTitle(R.string.log_activity)
            .setView(dialogView)
            .setPositiveButton(R.string.save) { _, _ ->
                val activity = activityInput.text?.toString()?.trim().orEmpty()
                val duration = durationInput.text?.toString()?.toIntOrNull()
                val calories = caloriesInput.text?.toString()?.toIntOrNull()
                val steps = stepsInput.text?.toString()?.toIntOrNull()

                if (activity.isEmpty() || duration == null || calories == null || steps == null) {
                    Toast.makeText(this, R.string.enter_valid_data, Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                dbHelper.insertEntry(activity, duration, calories, steps)
                Toast.makeText(this, R.string.log_saved, Toast.LENGTH_SHORT).show()
                refreshDashboard()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}
