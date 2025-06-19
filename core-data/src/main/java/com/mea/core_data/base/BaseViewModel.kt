package com.mea.core_data.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

abstract class BaseViewModel : ViewModel() {
    private val _fullscreenLoaderState = MutableLiveData<Boolean>(false)
    val fullscreenLoaderState: LiveData<Boolean> get() = _fullscreenLoaderState

    fun showLoader() {
        _fullscreenLoaderState.value = true
    }

    fun hideLoader() {
        _fullscreenLoaderState.value = false
    }
}