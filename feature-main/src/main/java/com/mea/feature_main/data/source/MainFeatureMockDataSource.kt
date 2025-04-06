package com.mea.feature_main.data.source

import com.mea.common_utils.data.Example
import com.mea.common_utils.data.Translation
import com.mea.common_utils.data.Word
import javax.inject.Inject

class MainFeatureMockDataSource @Inject constructor() {
    suspend fun getWords(): List<Word>? {
        return listOf(
            Word(
                word = "run",
                translations = listOf(
                    Translation(languageCode = "tr", text = "koşmak", notes = "Fiil olarak kullanılır"),
                    Translation(languageCode = "es", text = "correr")
                ),
                examples = listOf(
                    Example(
                        languageCode = "tr",
                        sentence = "Her sabah parkta koşarım.",
                        englishTranslation = "I run in the park every morning."
                    ),
                    Example(
                        languageCode = "es",
                        sentence = "Corro en el parque cada mañana.",
                        englishTranslation = "I run in the park every morning."
                    )
                ),
                partOfSpeech = "verb",
                level = "A1",
                isLearned = false,
                lastReviewDate = null,
                reviewCount = 0,
                pronunciation = "/rʌn/",
                synonyms = listOf("sprint", "jog"),
                antonyms = listOf("walk", "stand"),
                category = "Daily Activities",
                notes = "Used both literally and metaphorically."
            ),
            Word(
                word = "happy",
                translations = listOf(
                    Translation(languageCode = "tr", text = "mutlu"),
                    Translation(languageCode = "es", text = "feliz")
                ),
                examples = listOf(
                    Example(
                        languageCode = "tr",
                        sentence = "Yeni işi için çok mutlu.",
                        englishTranslation = "She is very happy about her new job."
                    ),
                    Example(
                        languageCode = "es",
                        sentence = "Está muy feliz por su nuevo trabajo.",
                        englishTranslation = "She is very happy about her new job."
                    )
                ),
                partOfSpeech = "adjective",
                level = "A2",
                isLearned = true,
                lastReviewDate = System.currentTimeMillis(),
                reviewCount = 3,
                pronunciation = "/ˈhæpi/",
                synonyms = listOf("joyful", "cheerful", "content"),
                antonyms = listOf("sad", "unhappy", "miserable"),
                category = "Emotions",
                notes = "Commonly used in everyday conversation."
            )
        )
    }
}