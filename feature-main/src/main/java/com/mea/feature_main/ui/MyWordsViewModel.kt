package com.mea.feature_main.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.mea.core_data.base.BaseViewModel
import com.mea.core_data.data.model.Word
import com.mea.feature_main.domain.usecase.GetWordsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MyWordsViewModel @Inject constructor(
    private val getWordsUseCase: GetWordsUseCase,
) : BaseViewModel() {

    private val _words = MutableLiveData<List<Word>>()
    val words: LiveData<List<Word>> = _words

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private var currentPage = 0
    private var isLastPage = false
    private var searchJob: Job? = null
    private var currentQuery = ""

    init {
        loadInitialWords()
    }

    private fun loadInitialWords() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                getWordsUseCase.invoke()
                val result = getWordsUseCase.invoke() ?: emptyList()
                _words.value = result
                currentPage = 0
                isLastPage = result.size < PAGE_SIZE
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadMoreWords() {
        if (_isLoading.value == true || isLastPage) return

        viewModelScope.launch {
            _isLoading.value = true
            try {
                val nextPage = currentPage + 1
                //val result = wordRepository.getWords(nextPage, PAGE_SIZE)
                val result = getWordsUseCase.invoke() ?: emptyList()

                if (result.isEmpty()) {
                    isLastPage = true
                } else {
                    val currentList = _words.value?.toMutableList() ?: mutableListOf()
                    currentList.addAll(result)
                    _words.value = currentList
                    currentPage = nextPage
                }
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun searchWords(query: String) {
        searchJob?.cancel()
        currentQuery = query

        searchJob = viewModelScope.launch {
            delay(300) // Debounce search
            _isLoading.value = true
            try {
                if (query.isEmpty()) {
                    loadInitialWords()
                } else {
                    //val result = wordRepository.searchWords(query)
                    val result = getWordsUseCase.invoke() ?: emptyList()
                    _words.value = result
                }
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    companion object {
        private const val PAGE_SIZE = 20
    }
} 