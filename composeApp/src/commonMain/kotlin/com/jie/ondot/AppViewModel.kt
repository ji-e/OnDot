package com.jie.ondot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jie.ondot.usecase.CheckVersionUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AppViewModel(
    private val checkVersionUseCase: CheckVersionUseCase
) : ViewModel() {

    private val _versionState = MutableStateFlow<CheckVersionUseCase.VersionResult>(CheckVersionUseCase.VersionResult.UpToDate)
    val versionState = _versionState.asStateFlow()

    init {
        checkVersion()
    }

    private fun checkVersion() {
        viewModelScope.launch {
            _versionState.value = checkVersionUseCase()
        }
    }
}
