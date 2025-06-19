package com.mea.feature_main.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.bumptech.glide.Glide
import com.mea.core_data.base.BaseViewModel
import com.mea.core_data.data.UserData
import com.mea.core_data.data.UserManager
import com.mea.core_data.data.model.Word
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    userManager: UserManager
) : BaseViewModel() {

    private var _userData = MutableLiveData<UserData?>()
    val userData: LiveData<UserData?> = _userData

    init {
        userManager.getUserData()?.let {
            _userData.value = it
        }
    }

}