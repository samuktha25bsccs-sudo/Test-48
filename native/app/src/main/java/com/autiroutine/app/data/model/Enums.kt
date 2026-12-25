package com.autiroutine.app.data.model

enum class RoutinePeriod(val label: String, val icon: String, val order: Int) {
    MORNING("Morning", "🌅", 0),
    AFTERNOON("Afternoon", "☀️", 1),
    EVENING("Evening", "🌇", 2),
    NIGHT("Night", "🌙", 3);

    companion object {
        fun from(value: String): RoutinePeriod = entries.firstOrNull { it.name == value } ?: MORNING
    }
}

enum class ActivityCategory(val label: String, val icon: String) {
    ALL("All", "✨"),
    FOOD("Food", "🍎"),
    SCHOOL("School", "📚"),
    PLAY("Play", "🧸"),
    HYGIENE("Hygiene", "🧼"),
    SLEEP("Sleep", "🌙");

    companion object {
        fun classify(iconKey: String, title: String, description: String = ""): ActivityCategory {
            val text = "$title $description".lowercase()
            return when {
                iconKey == PictureIconKey.EAT.name ||
                    listOf("eat", "breakfast", "lunch", "dinner", "snack", "food", "water", "drink", "meal").any { it in text } -> FOOD
                iconKey == PictureIconKey.STUDY.name ||
                    listOf("school", "study", "homework", "read", "book", "bag", "backpack", "class", "learn").any { it in text } -> SCHOOL
                iconKey == PictureIconKey.PLAY.name ||
                    listOf("play", "toy", "game", "park", "swing", "outdoor", "draw", "art", "music", "break", "tidy").any { it in text } -> PLAY
                iconKey == PictureIconKey.BRUSH_TEETH.name ||
                    iconKey == PictureIconKey.BATH.name ||
                    iconKey == PictureIconKey.DRESS.name ||
                    listOf("brush", "teeth", "bath", "wash", "soap", "hand", "toilet", "potty", "shower", "dress", "clothes", "pajama").any { it in text } -> HYGIENE
                iconKey == PictureIconKey.SLEEP.name ||
                    iconKey == PictureIconKey.WAKE_UP.name ||
                    listOf("sleep", "bed", "wake", "nap", "night", "rest", "story", "lights", "screen").any { it in text } -> SLEEP
                else -> ALL
            }
        }
    }
}

enum class PictureIconKey(val label: String, val glyph: String, val tint: String) {
    WAKE_UP("Waking Up", "⏰", "#FFF3C4"),
    BRUSH_TEETH("Brushing Teeth", "🪥", "#DCEEFF"),
    BATH("Bathing", "🛁", "#D4F0F7"),
    EAT("Eating", "🍽️", "#FFF0D6"),
    DRESS("Dressing", "👕", "#E8DEFF"),
    STUDY("Studying", "📚", "#DCEEFF"),
    PLAY("Playing", "🧸", "#D8F5E8"),
    SLEEP("Sleeping", "😴", "#E8DEFF"),
    CUSTOM("My Picture", "⭐", "#FFF3C4");

    companion object {
        fun from(value: String): PictureIconKey = entries.firstOrNull { it.name == value } ?: CUSTOM
    }
}

enum class NeedKey(val label: String, val glyph: String, val color: String) {
    FOOD("Food", "🍎", "#FFF0D6"),
    WATER("Water", "💧", "#DCEEFF"),
    BREAK("Break", "🧘", "#D8F5E8"),
    HELP("Help", "🆘", "#FFE3E3"),
    TOILET("Toilet", "🚽", "#E8DEFF"),
    PLAY("Play", "🧸", "#FFF3C4")
}

object StepCodec {
    private const val STEP_SEP = "||"
    private const val FIELD_SEP = ":::"

    fun encode(steps: List<StepItem>): String =
        steps.joinToString(STEP_SEP) { "${it.glyph}$FIELD_SEP${it.text}" }

    fun decode(raw: String): List<StepItem> {
        if (raw.isBlank()) return emptyList()
        return raw.split(STEP_SEP).mapNotNull { part ->
            val bits = part.split(FIELD_SEP, limit = 2)
            when {
                bits.size == 2 -> StepItem(bits[0].trim().ifBlank { "✅" }, bits[1].trim())
                part.isNotBlank() -> StepItem("✅", part.trim())
                else -> null
            }
        }
    }
}

data class StepItem(val glyph: String = "✅", val text: String)
