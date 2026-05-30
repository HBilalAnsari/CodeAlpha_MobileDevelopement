package com.example.codealphaproject1

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class FlashcardActivity : AppCompatActivity() {

    private lateinit var dbHelper: FlashcardDBHelper
    private var cards: List<FlashCard> = emptyList()
    private var currentIndex = 0
    private var answerVisible = false

    private lateinit var questionText: TextView
    private lateinit var answerText: TextView
    private lateinit var answerLabel: TextView
    private lateinit var cardCounterText: TextView
    private lateinit var flashcardContainer: View
    private lateinit var emptyStateText: TextView
    private lateinit var showAnswerBtn: MaterialButton
    private lateinit var previousBtn: MaterialButton
    private lateinit var nextBtn: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_flashcard)

        dbHelper = FlashcardDBHelper(this)
        bindViews()
        setupToolbar()
        setupListeners()
        loadCards()
    }

    private fun bindViews() {
        questionText = findViewById(R.id.questionText)
        answerText = findViewById(R.id.answerText)
        answerLabel = findViewById(R.id.answerLabel)
        cardCounterText = findViewById(R.id.cardCounterText)
        flashcardContainer = findViewById(R.id.flashcardContainer)
        emptyStateText = findViewById(R.id.emptyStateText)
        showAnswerBtn = findViewById(R.id.showAnswerBtn)
        previousBtn = findViewById(R.id.previousBtn)
        nextBtn = findViewById(R.id.nextBtn)
    }

    private fun setupToolbar() {
        findViewById<MaterialToolbar>(R.id.toolbar).setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupListeners() {
        showAnswerBtn.setOnClickListener { toggleAnswer() }
        previousBtn.setOnClickListener { navigate(-1) }
        nextBtn.setOnClickListener { navigate(1) }
        findViewById<MaterialButton>(R.id.manageCardsBtn).setOnClickListener {
            showManageDialog()
        }
    }

    private fun loadCards() {
        cards = dbHelper.getAllCards()
        if (cards.isEmpty()) {
            currentIndex = 0
            showEmptyState()
        } else {
            if (currentIndex >= cards.size) currentIndex = cards.size - 1
            showCardState()
            displayCurrentCard()
        }
    }

    private fun showEmptyState() {
        flashcardContainer.visibility = View.GONE
        emptyStateText.visibility = View.VISIBLE
        cardCounterText.visibility = View.GONE
        showAnswerBtn.isEnabled = false
        previousBtn.isEnabled = false
        nextBtn.isEnabled = false
    }

    private fun showCardState() {
        flashcardContainer.visibility = View.VISIBLE
        emptyStateText.visibility = View.GONE
        cardCounterText.visibility = View.VISIBLE
        showAnswerBtn.isEnabled = true
        previousBtn.isEnabled = cards.size > 1
        nextBtn.isEnabled = cards.size > 1
    }

    private fun displayCurrentCard() {
        if (cards.isEmpty()) return
        val card = cards[currentIndex]
        questionText.text = card.question
        answerText.text = card.answer
        cardCounterText.text = getString(R.string.card_counter, currentIndex + 1, cards.size)
        hideAnswer()
    }

    private fun toggleAnswer() {
        if (answerVisible) hideAnswer() else showAnswer()
    }

    private fun showAnswer() {
        answerVisible = true
        answerLabel.visibility = View.VISIBLE
        answerText.visibility = View.VISIBLE
        showAnswerBtn.text = getString(R.string.hide_answer)
    }

    private fun hideAnswer() {
        answerVisible = false
        answerLabel.visibility = View.GONE
        answerText.visibility = View.GONE
        showAnswerBtn.text = getString(R.string.show_answer)
    }

    private fun navigate(direction: Int) {
        if (cards.isEmpty()) return
        currentIndex = (currentIndex + direction + cards.size) % cards.size
        displayCurrentCard()
    }

    private fun showManageDialog() {
        val options = arrayOf(
            getString(R.string.add_card),
            getString(R.string.edit_card),
            getString(R.string.delete_card)
        )
        AlertDialog.Builder(this)
            .setTitle(R.string.manage_cards)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showCardFormDialog(isEdit = false)
                    1 -> {
                        if (cards.isEmpty()) {
                            Toast.makeText(this, R.string.no_cards, Toast.LENGTH_SHORT).show()
                        } else {
                            showCardFormDialog(isEdit = true)
                        }
                    }
                    2 -> {
                        if (cards.isEmpty()) {
                            Toast.makeText(this, R.string.no_cards, Toast.LENGTH_SHORT).show()
                        } else {
                            confirmDelete()
                        }
                    }
                }
            }
            .show()
    }

    private fun showCardFormDialog(isEdit: Boolean) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_flashcard_form, null)
        val questionInput = dialogView.findViewById<TextInputEditText>(R.id.dialogQuestionInput)
        val answerInput = dialogView.findViewById<TextInputEditText>(R.id.dialogAnswerInput)

        if (isEdit && cards.isNotEmpty()) {
            val card = cards[currentIndex]
            questionInput.setText(card.question)
            answerInput.setText(card.answer)
        }

        AlertDialog.Builder(this)
            .setTitle(if (isEdit) R.string.edit_card else R.string.add_card)
            .setView(dialogView)
            .setPositiveButton(R.string.save) { _, _ ->
                val question = questionInput.text?.toString()?.trim().orEmpty()
                val answer = answerInput.text?.toString()?.trim().orEmpty()
                if (question.isEmpty() || answer.isEmpty()) {
                    Toast.makeText(this, R.string.fill_both_fields, Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                if (isEdit) {
                    val card = cards[currentIndex]
                    dbHelper.updateCard(card.id, question, answer)
                    Toast.makeText(this, R.string.card_updated, Toast.LENGTH_SHORT).show()
                } else {
                    dbHelper.insertCard(question, answer)
                    Toast.makeText(this, R.string.card_added, Toast.LENGTH_SHORT).show()
                    currentIndex = cards.size
                }
                loadCards()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun confirmDelete() {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_card)
            .setMessage(R.string.delete_confirm)
            .setPositiveButton(R.string.delete) { _, _ ->
                val card = cards[currentIndex]
                dbHelper.deleteCard(card.id)
                Toast.makeText(this, R.string.card_deleted, Toast.LENGTH_SHORT).show()
                if (currentIndex > 0) currentIndex--
                loadCards()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}
