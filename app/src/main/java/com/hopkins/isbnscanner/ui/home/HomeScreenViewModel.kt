package com.hopkins.isbnscanner.ui.home

import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class HomeScreenViewModel @Inject constructor() : ViewModel() {
    private val _isbn = MutableStateFlow("")
    val isbn: StateFlow<String> = _isbn.asStateFlow()

    private val _isError = MutableStateFlow(false)
    val isError: StateFlow<Boolean> = _isError.asStateFlow()

    fun onIsbnChange(value: String) {
        _isbn.value = value
    }

    fun validateIsbn(): Boolean {
        val cleanedIsbn = _isbn.value
            .replace("-", "")
            .replace(" ", "")

        if (cleanedIsbn.length != 13 || !cleanedIsbn.all { it.isDigit() }) {
            _isError.value = true
            return false
        }

        var sum = 0

        for (i in cleanedIsbn.indices) {
            val digit = cleanedIsbn[i].digitToInt()

            sum += if (i % 2 == 0) {
                digit
            } else {
                digit * 3
            }
        }

        val isValid = sum % 10 == 0

        _isError.value = !isValid

        return isValid
    }
}