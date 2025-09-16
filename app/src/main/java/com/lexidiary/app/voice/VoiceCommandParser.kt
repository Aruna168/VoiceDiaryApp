package com.lexidiary.app.voice

import java.time.LocalDateTime

data class ParsedCommand(
    val type: Type,
    val reminderTime: LocalDateTime?,
    val reminderText: String?
) {
    enum class Type { ADD_REMINDER, NONE }
}

object VoiceCommandParser {
    fun parse(text: String): ParsedCommand {
        val lower = text.lowercase()
        if (!lower.contains("reminder")) return ParsedCommand(ParsedCommand.Type.NONE, null, null)
        var time: LocalDateTime? = null
        val now = LocalDateTime.now()
        val tomorrow = now.plusDays(1)
        if (lower.contains("tomorrow")) {
            val tokens = lower.split(" ")
            val timeToken = tokens.firstOrNull { it.matches(Regex("^([0-1]?\\d|2[0-3])(:(?:[0-5]\\d))?(am|pm)?$")) }
            if (timeToken != null) {
                val match = Regex("^([0-1]?\\d|2[0-3])(:(?:[0-5]\\d))?(am|pm)?$").find(timeToken)
                val hourStr = match?.groups?.get(1)?.value ?: "9"
                val minuteStr = match?.groups?.get(2)?.value?.removePrefix(":") ?: "00"
                val ampm = match?.groups?.get(3)?.value
                var hour = hourStr.toInt()
                if (ampm == "pm" && hour < 12) hour += 12
                if (ampm == "am" && hour == 12) hour = 0
                time = tomorrow.withHour(hour).withMinute(minuteStr.toInt()).withSecond(0).withNano(0)
            } else {
                time = tomorrow.withHour(9).withMinute(0).withSecond(0).withNano(0)
            }
        }
        val forIdx = lower.indexOf("for ")
        val textPart = if (forIdx >= 0) text.substring(forIdx + 4).trim() else null
        return ParsedCommand(ParsedCommand.Type.ADD_REMINDER, time, textPart)
    }
}



