package com.example.darkmode

import android.util.Log

/**
 * Fake API service that simulates a network call.
 * In real app, this would be Retrofit/OkHttp call.
 */
object FakeApiService {

    private const val TAG = "FakeApiService"

    /**
     * Simulates fetching users from a remote server.
     * Notice: This is called only ONCE despite screen rotations,
     * because ViewModel's init{} is only called once.
     */
    fun fetchUsers(): List<String> {
        Log.d(TAG, "============================================")
        Log.d(TAG, "API CALLED - Fetching users from server...")
        Log.d(TAG, "============================================")

        // Simulate network delay
        Thread.sleep(1500)

        return listOf(
            "Alice (from API)",
            "Bob (from API)",
            "Charlie (from API)",
            "Diana (from API)"
        )
    }
}
