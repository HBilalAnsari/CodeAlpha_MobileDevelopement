package com.example.codealphaproject1

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.card.MaterialCardView

class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.homeTitle)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, 0)
            insets
        }

        findViewById<MaterialCardView>(R.id.cardFlashcards).setOnClickListener {
            startActivity(Intent(this, FlashcardActivity::class.java))
        }
        findViewById<MaterialCardView>(R.id.cardQuotes).setOnClickListener {
            startActivity(Intent(this, QuoteGeneratorActivity::class.java))
        }
        findViewById<MaterialCardView>(R.id.cardFitness).setOnClickListener {
            startActivity(Intent(this, FitnessTrackerActivity::class.java))
        }
        findViewById<MaterialCardView>(R.id.cardLanguage).setOnClickListener {
            startActivity(Intent(this, LanguageLearningActivity::class.java))
        }
    }
}
