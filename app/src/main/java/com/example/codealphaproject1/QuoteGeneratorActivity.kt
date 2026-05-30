package com.example.codealphaproject1

import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton

class QuoteGeneratorActivity : AppCompatActivity() {

    private lateinit var quoteText: TextView
    private lateinit var authorText: TextView
    private var currentQuote: Quote? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_quote_generator)

        quoteText = findViewById(R.id.quoteText)
        authorText = findViewById(R.id.authorText)

        findViewById<MaterialToolbar>(R.id.toolbar).setNavigationOnClickListener {
            finish()
        }

        findViewById<MaterialButton>(R.id.newQuoteBtn).setOnClickListener {
            displayRandomQuote()
        }

        displayRandomQuote()
    }

    private fun displayRandomQuote() {
        val quote = QuoteRepository.getRandomQuote(currentQuote)
        currentQuote = quote
        quoteText.text = quote.text
        authorText.text = getString(R.string.quote_author_format, quote.author)
    }
}
