package com.example.codealphaproject1

data class Quote(val text: String, val author: String)

object QuoteRepository {
    private val quotes = listOf(
        Quote("The only way to do great work is to love what you do.", "Steve Jobs"),
        Quote("Innovation distinguishes between a leader and a follower.", "Steve Jobs"),
        Quote("Life is what happens when you're busy making other plans.", "John Lennon"),
        Quote("The future belongs to those who believe in the beauty of their dreams.", "Eleanor Roosevelt"),
        Quote("It is during our darkest moments that we must focus to see the light.", "Aristotle"),
        Quote("The only impossible journey is the one you never begin.", "Tony Robbins"),
        Quote("Success is not final, failure is not fatal: it is the courage to continue that counts.", "Winston Churchill"),
        Quote("Believe you can and you're halfway there.", "Theodore Roosevelt"),
        Quote("The best time to plant a tree was 20 years ago. The second best time is now.", "Chinese Proverb"),
        Quote("Your time is limited, so don't waste it living someone else's life.", "Steve Jobs"),
        Quote("Whether you think you can or you think you can't, you're right.", "Henry Ford"),
        Quote("The only limit to our realization of tomorrow is our doubts of today.", "Franklin D. Roosevelt"),
        Quote("Do not go where the path may lead, go instead where there is no path and leave a trail.", "Ralph Waldo Emerson"),
        Quote("In the middle of every difficulty lies opportunity.", "Albert Einstein"),
        Quote("It always seems impossible until it's done.", "Nelson Mandela"),
        Quote("What you get by achieving your goals is not as important as what you become.", "Zig Ziglar"),
        Quote("Strive not to be a success, but rather to be of value.", "Albert Einstein"),
        Quote("The mind is everything. What you think you become.", "Buddha"),
        Quote("An unexamined life is not worth living.", "Socrates"),
        Quote("Happiness is not something ready made. It comes from your own actions.", "Dalai Lama"),
        Quote("Spread love everywhere you go. Let no one ever come to you without leaving happier.", "Mother Teresa"),
        Quote("Tell me and I forget. Teach me and I remember. Involve me and I learn.", "Benjamin Franklin"),
        Quote("The best revenge is massive success.", "Frank Sinatra"),
        Quote("I have not failed. I've just found 10,000 ways that won't work.", "Thomas Edison"),
        Quote("A person who never made a mistake never tried anything new.", "Albert Einstein")
    )

    fun getRandomQuote(exclude: Quote? = null): Quote {
        val pool = if (exclude != null && quotes.size > 1) {
            quotes.filter { it != exclude }
        } else {
            quotes
        }
        return pool.random()
    }
}
