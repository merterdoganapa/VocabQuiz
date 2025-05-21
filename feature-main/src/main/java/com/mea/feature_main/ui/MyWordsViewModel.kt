package com.mea.feature_main.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.mea.core_data.base.BaseViewModel
import com.mea.core_data.data.UserManager
import com.mea.core_data.data.model.Word
import com.mea.feature_main.domain.usecase.GetMyWordsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MyWordsViewModel @Inject constructor(
    private val getMyWordsUseCase: GetMyWordsUseCase,
    private val userManager: UserManager
) : BaseViewModel() {

    private val _words = MutableLiveData<List<Word>>()
    val words: LiveData<List<Word>> = _words

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private var searchJob: Job? = null
    private var allWords: List<Word> = emptyList()

    init {
        loadWords()
    }

    private fun loadWords() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                allWords = getMyWordsUseCase.invoke(userManager.getUserData()?.userId ?: "") ?: emptyList()
                _words.value = allWords
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun searchWords(query: String) {
        searchJob?.cancel()

        searchJob = viewModelScope.launch {
            delay(300) // Debounce search
            _isLoading.value = true
            try {
                if (query.isEmpty()) {
                    _words.value = allWords
                } else {
                    val filteredList = allWords.filter { word ->
                        word.word.contains(query, ignoreCase = true)
//                                || word.meaning.contains(query, ignoreCase = true)
                    }
                    _words.value = filteredList
                }
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }
} 