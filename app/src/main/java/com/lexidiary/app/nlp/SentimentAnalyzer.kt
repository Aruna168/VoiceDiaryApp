package com.lexidiary.app.nlp

class SentimentAnalyzer {
    private val positiveWords = setOf(
        "happy", "joy", "great", "good", "excited", "love", "wonderful", "awesome", "amazing"
    )
    private val negativeWords = setOf(
        "sad", "bad", "terrible", "awful", "hate", "angry", "upset", "depressed"
    )

    fun classify(text: String): String? {
        val tokens = text.lowercase().split(" ", ",", ".", "!", "?", ";", ":").filter { it.isNotBlank() }
        val positives = tokens.count { it in positiveWords }
        val negatives = tokens.count { it in negativeWords }
        return when {
            positives == 0 && negatives == 0 -> null
            positives > negatives && positives - negatives >= 1 -> if (tokens.contains("excited")) "Excited" else "Happy"
            negatives > positives && negatives - positives >= 2 -> if (tokens.contains("angry")) "Angry" else "Sad"
            else -> null
        }
    }
}


