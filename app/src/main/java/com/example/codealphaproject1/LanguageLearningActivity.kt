package com.example.codealphaproject1

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LanguageLearningActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var dbHelper: LanguageDBHelper
    private var textToSpeech: TextToSpeech? = null

    private val languages = listOf("Spanish", "French", "German")
    private var selectedLanguage = "Spanish"
    private var selectedCategory = LanguageDBHelper.CAT_VOCABULARY

    private var lessonWords: List<LanguageWord> = emptyList()
    private var lessonIndex = 0
    private var translationVisible = false

    private var quizWords: List<LanguageWord> = emptyList()
    private var quizIndex = 0
    private var quizScore = 0
    private var quizAnswered = false
    private var currentCorrectAnswer = ""

    private lateinit var learnPanel: View
    private lateinit var quizPanel: View
    private lateinit var progressCard: View
    private lateinit var wordText: TextView
    private lateinit var translationText: TextView
    private lateinit var pronunciationText: TextView
    private lateinit var translationLabel: TextView
    private lateinit var lessonCounterText: TextView
    private lateinit var showTranslationBtn: MaterialButton
    private lateinit var quizQuestionText: TextView
    private lateinit var quizOptionsGroup: RadioGroup
    private lateinit var quizScoreText: TextView
    private lateinit var submitAnswerBtn: MaterialButton
    private lateinit var nextQuestionBtn: MaterialButton
    private lateinit var progressWordsText: TextView
    private lateinit var progressQuizText: TextView
    private lateinit var progressAttemptsText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_language_learning)

        dbHelper = LanguageDBHelper(this)
        textToSpeech = TextToSpeech(this, this)
        bindViews()
        setupToolbar()
        setupLanguageSpinner()
        setupCategoryChips()
        setupModeToggle()
        setupLearnListeners()
        setupQuizListeners()
        loadLesson()
        updateProgress()
    }

    private fun bindViews() {
        learnPanel = findViewById(R.id.learnPanel)
        quizPanel = findViewById(R.id.quizPanel)
        progressCard = findViewById(R.id.progressCard)
        wordText = findViewById(R.id.wordText)
        translationText = findViewById(R.id.translationText)
        pronunciationText = findViewById(R.id.pronunciationText)
        translationLabel = findViewById(R.id.translationLabel)
        lessonCounterText = findViewById(R.id.lessonCounterText)
        showTranslationBtn = findViewById(R.id.showTranslationBtn)
        quizQuestionText = findViewById(R.id.quizQuestionText)
        quizOptionsGroup = findViewById(R.id.quizOptionsGroup)
        quizScoreText = findViewById(R.id.quizScoreText)
        submitAnswerBtn = findViewById(R.id.submitAnswerBtn)
        nextQuestionBtn = findViewById(R.id.nextQuestionBtn)
        progressWordsText = findViewById(R.id.progressWordsText)
        progressQuizText = findViewById(R.id.progressQuizText)
        progressAttemptsText = findViewById(R.id.progressAttemptsText)
    }

    private fun setupToolbar() {
        findViewById<MaterialToolbar>(R.id.toolbar).setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupLanguageSpinner() {
        val spinner = findViewById<Spinner>(R.id.languageSpinner)
        spinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            languages
        )
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedLanguage = languages[position]
                onLanguageOrCategoryChanged()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    private fun setupCategoryChips() {
        val chipGroup = findViewById<ChipGroup>(R.id.categoryChipGroup)
        chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            if (checkedIds.isEmpty()) return@setOnCheckedStateChangeListener
            selectedCategory = when (checkedIds.first()) {
                R.id.chipGrammar -> LanguageDBHelper.CAT_GRAMMAR
                R.id.chipPhrases -> LanguageDBHelper.CAT_PHRASES
                else -> LanguageDBHelper.CAT_VOCABULARY
            }
            onLanguageOrCategoryChanged()
        }
        findViewById<Chip>(R.id.chipVocabulary).isChecked = true
    }

    private fun setupModeToggle() {
        findViewById<MaterialButtonToggleGroup>(R.id.modeToggleGroup)
            .addOnButtonCheckedListener { _, checkedId, isChecked ->
                if (!isChecked) return@addOnButtonCheckedListener
                val isQuiz = checkedId == R.id.btnQuizMode
                learnPanel.visibility = if (isQuiz) View.GONE else View.VISIBLE
                quizPanel.visibility = if (isQuiz) View.VISIBLE else View.GONE
                if (isQuiz) startQuiz()
            }
    }

    private fun setupLearnListeners() {
        showTranslationBtn.setOnClickListener { toggleTranslation() }
        findViewById<MaterialButton>(R.id.lessonPrevBtn).setOnClickListener { navigateLesson(-1) }
        findViewById<MaterialButton>(R.id.lessonNextBtn).setOnClickListener { navigateLesson(1) }
        findViewById<MaterialButton>(R.id.speakBtn).setOnClickListener { speakCurrentWord() }
    }

    private fun setupQuizListeners() {
        submitAnswerBtn.setOnClickListener { checkQuizAnswer() }
        nextQuestionBtn.setOnClickListener { advanceQuiz() }
    }

    private fun onLanguageOrCategoryChanged() {
        lessonIndex = 0
        loadLesson()
        updateProgress()
        if (quizPanel.visibility == View.VISIBLE) startQuiz()
    }

    private fun loadLesson() {
        lessonWords = dbHelper.getWords(selectedLanguage, selectedCategory)
        if (lessonIndex >= lessonWords.size) lessonIndex = 0
        displayLessonWord()
    }

    private fun displayLessonWord() {
        if (lessonWords.isEmpty()) {
            wordText.text = getString(R.string.no_words)
            lessonCounterText.text = ""
            hideTranslation()
            return
        }
        val word = lessonWords[lessonIndex]
        wordText.text = word.word
        translationText.text = word.translation
        pronunciationText.text = getString(R.string.pronunciation_format, word.pronunciation)
        lessonCounterText.text = getString(
            R.string.word_counter,
            lessonIndex + 1,
            lessonWords.size
        )
        hideTranslation()
    }

    private fun toggleTranslation() {
        if (translationVisible) hideTranslation() else showTranslation()
    }

    private fun showTranslation() {
        translationVisible = true
        translationLabel.visibility = View.VISIBLE
        translationText.visibility = View.VISIBLE
        pronunciationText.visibility = View.VISIBLE
        showTranslationBtn.text = getString(R.string.hide_translation)
    }

    private fun hideTranslation() {
        translationVisible = false
        translationLabel.visibility = View.GONE
        translationText.visibility = View.GONE
        pronunciationText.visibility = View.GONE
        showTranslationBtn.text = getString(R.string.show_translation)
    }

    private fun navigateLesson(direction: Int) {
        if (lessonWords.isEmpty()) return
        lessonIndex = (lessonIndex + direction + lessonWords.size) % lessonWords.size
        displayLessonWord()
    }

    private fun speakCurrentWord() {
        if (lessonWords.isEmpty()) return
        val word = lessonWords[lessonIndex].word
        val locale = when (selectedLanguage) {
            "French" -> Locale.forLanguageTag("fr")
            "German" -> Locale.forLanguageTag("de")
            else -> Locale.forLanguageTag("es")
        }
        textToSpeech?.language = locale
        textToSpeech?.speak(word, TextToSpeech.QUEUE_FLUSH, null, "word_${lessonIndex}")
    }

    private fun startQuiz() {
        quizWords = dbHelper.getWords(selectedLanguage, selectedCategory).shuffled()
        if (quizWords.size < 4) {
            Toast.makeText(this, R.string.not_enough_words, Toast.LENGTH_SHORT).show()
            findViewById<MaterialButton>(R.id.btnLearnMode).performClick()
            return
        }
        quizWords = quizWords.take(minOf(5, quizWords.size))
        quizIndex = 0
        quizScore = 0
        quizAnswered = false
        updateQuizScore()
        showQuizQuestion()
    }

    private fun showQuizQuestion() {
        if (quizIndex >= quizWords.size) {
            finishQuiz()
            return
        }
        quizAnswered = false
        submitAnswerBtn.visibility = View.VISIBLE
        nextQuestionBtn.visibility = View.GONE
        quizOptionsGroup.clearCheck()

        val current = quizWords[quizIndex]
        currentCorrectAnswer = current.translation
        quizQuestionText.text = getString(R.string.quiz_question_format, current.word)

        val wrongAnswers = dbHelper.getWords(selectedLanguage, selectedCategory)
            .filter { it.id != current.id }
            .map { it.translation }
            .shuffled()
            .take(3)

        val options = (wrongAnswers + current.translation).shuffled()
        quizOptionsGroup.removeAllViews()
        options.forEach { option ->
            val radio = RadioButton(this).apply {
                text = option
                textSize = 16f
                setPadding(8, 16, 8, 16)
            }
            quizOptionsGroup.addView(radio)
        }
    }

    private fun checkQuizAnswer() {
        if (quizAnswered) return
        val selectedId = quizOptionsGroup.checkedRadioButtonId
        if (selectedId == -1) {
            Toast.makeText(this, R.string.select_answer, Toast.LENGTH_SHORT).show()
            return
        }
        quizAnswered = true
        val selected = findViewById<RadioButton>(selectedId).text.toString()
        if (selected == currentCorrectAnswer) {
            quizScore++
            Toast.makeText(this, R.string.correct_answer, Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(
                this,
                getString(R.string.wrong_answer, currentCorrectAnswer),
                Toast.LENGTH_SHORT
            ).show()
        }
        updateQuizScore()
        submitAnswerBtn.visibility = View.GONE
        nextQuestionBtn.visibility = View.VISIBLE
    }

    private fun advanceQuiz() {
        quizIndex++
        if (quizIndex >= quizWords.size) {
            finishQuiz()
        } else {
            showQuizQuestion()
        }
    }

    private fun finishQuiz() {
        val total = quizWords.size
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        dbHelper.saveQuizResult(selectedLanguage, selectedCategory, quizScore, total, date)
        updateProgress()

        AlertDialog.Builder(this)
            .setTitle(R.string.quiz_complete)
            .setMessage(getString(R.string.quiz_result_format, quizScore, total))
            .setPositiveButton(R.string.try_again) { _, _ -> startQuiz() }
            .setNegativeButton(R.string.back_to_learn) { _, _ ->
                findViewById<MaterialButton>(R.id.btnLearnMode).performClick()
            }
            .setCancelable(false)
            .show()
    }

    private fun updateQuizScore() {
        val total = quizWords.size.coerceAtLeast(1)
        quizScoreText.text = getString(R.string.quiz_score_format, quizScore, total)
    }

    private fun updateProgress() {
        val wordCount = dbHelper.getWordCount(selectedLanguage)
        progressWordsText.text = getString(R.string.progress_words, wordCount, selectedLanguage)
        val best = dbHelper.getBestQuizScore(selectedLanguage, selectedCategory)
        progressQuizText.text = if (best != null) {
            getString(R.string.progress_best_quiz, best.score, best.total, selectedCategory)
        } else {
            getString(R.string.progress_no_quiz, selectedCategory)
        }
        progressAttemptsText.text = getString(
            R.string.progress_attempts,
            dbHelper.getQuizAttempts(selectedLanguage)
        )
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            textToSpeech = null
        }
    }

    override fun onDestroy() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        super.onDestroy()
    }
}
