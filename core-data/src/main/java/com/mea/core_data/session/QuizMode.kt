package com.mea.core_data.session

/** The ways to be quizzed. [wire] is what the server expects in `mode`. */
enum class QuizMode(val wire: String) {
    /** English word shown, pick its Turkish meaning. */
    Meaning("meaning"),

    /** Example sentence with a blank, pick the English word that fits. */
    Cloze("cloze"),

    /** Word is spoken, pick its Turkish meaning. */
    Listening("listening");

    companion object {
        fun fromWire(value: String?): QuizMode = entries.firstOrNull { it.wire == value } ?: Meaning
    }
}
