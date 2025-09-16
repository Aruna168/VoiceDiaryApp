package com.lexidiary.app.nlp

class PeopleTagger {
    // Very simple proper-name heuristic; replace with ML Kit NER if available
    fun extractPeople(text: String): List<String> {
        val words = text.split(" ", "\n", "\t", ",", ".", "!", "?")
        val names = mutableSetOf<String>()
        var i = 0
        while (i < words.size) {
            val w = words[i].trim()
            if (w.matches(Regex("[A-Z][a-z]+"))) {
                val next = words.getOrNull(i + 1)?.trim()
                if (next != null && next.matches(Regex("[A-Z][a-z]+"))) {
                    names.add("$w $next")
                    i += 2
                    continue
                } else {
                    names.add(w)
                }
            }
            i += 1
        }
        return names.toList()
    }
}



