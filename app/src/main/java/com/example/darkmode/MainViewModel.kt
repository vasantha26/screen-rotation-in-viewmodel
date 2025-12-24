package com.example.darkmode

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * ViewModel that survives configuration changes (screen rotation).
 *
 * KEY POINTS:
 * - init{} is called only ONCE when ViewModel is first created
 * - onCleared() is called only when Activity is permanently finished
 * - During screen rotation, this ViewModel instance is REUSED
 */
class MainViewModel : ViewModel() {

    companion object {
        private const val TAG = "MainViewModel"
    }

    private val _users = MutableLiveData<List<String>>()
    val users: LiveData<List<String>> = _users

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    init {
        Log.d(TAG, "========================================")
        Log.d(TAG, ">>> ViewModel CREATED - init{} called")
        Log.d(TAG, ">>> ViewModel hashCode: ${this.hashCode()}")
        Log.d(TAG, "========================================")

        // API is called here - only runs ONCE
        loadUsersFromApi()
    }

    private fun loadUsersFromApi() {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.postValue(true)

            // This API call happens only ONCE
            val result = FakeApiService.fetchUsers()

            _users.postValue(result)
            _isLoading.postValue(false)
        }
    }

    override fun onCleared() {
        super.onCleared()
        Log.d(TAG, "========================================")
        Log.d(TAG, ">>> ViewModel DESTROYED - onCleared()")
        Log.d(TAG, ">>> This happens when Activity finishes")
        Log.d(TAG, "========================================")
    }
}
