package com.signspeak.app.ui.screens

class SentenceBuilder {

    private val words = mutableListOf<String>()

    fun addWord(word: String) {
        val cleanWord = word.trim()

        if (cleanWord.isNotEmpty()) {
            words.add(cleanWord)
        }
    }

    fun deleteLastWord() {
        if (words.isNotEmpty()) {
            words.removeAt(words.lastIndex)
        }
    }

    fun clear() {
        words.clear()
    }

    fun getSentence(): String {
        return words.joinToString(" ")
    }
}
