package com.example.darkmode

import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider

/**
 * Activity that demonstrates ViewModel lifecycle during screen rotation.
 *
 * KEY POINTS:
 * - Activity is DESTROYED and RECREATED on each rotation (without configChanges)
 * - With configChanges="orientation|screenSize", Activity is NOT destroyed
 * - ViewModel instance is PRESERVED across rotations in both cases
 * - onConfigurationChanged() is called when configChanges is declared in manifest
 */
class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "MainActivity"
        // Static counter to track Activity instance number
        private var activityInstanceCount = 0
    }

    private val instanceNumber: Int
    private lateinit var viewModel: MainViewModel

    // Views
    private lateinit var tvActivityCount: TextView
    private lateinit var tvOrientation: TextView
    private lateinit var tvViewModelHash: TextView
    private lateinit var tvUsers: TextView
    private lateinit var progressBar: ProgressBar

    init {
        activityInstanceCount++
        instanceNumber = activityInstanceCount
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d(TAG, "========================================")
        Log.d(TAG, "onCreate() - Activity instance #$instanceNumber")
        Log.d(TAG, "Activity hashCode: ${this.hashCode()}")
        Log.d(TAG, "savedInstanceState is ${if (savedInstanceState == null) "NULL" else "NOT NULL"}")
        Log.d(TAG, "========================================")

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize views
        tvActivityCount = findViewById(R.id.tvActivityCount)
        tvOrientation = findViewById(R.id.tvOrientation)
        tvViewModelHash = findViewById(R.id.tvViewModelHash)
        tvUsers = findViewById(R.id.tvUsers)
        progressBar = findViewById(R.id.progressBar)

        // Get ViewModel - SAME instance survives rotation
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        Log.d(TAG, "ViewModel retrieved - hashCode: ${viewModel.hashCode()}")

        // Update UI
        tvActivityCount.text = "Activity Instance: #$instanceNumber"
        tvViewModelHash.text = "ViewModel hashCode: ${viewModel.hashCode()}"
        updateOrientationText()

        // Observe LiveData
        viewModel.users.observe(this) { users ->
            Log.d(TAG, "Users received: $users")
            tvUsers.text = users.joinToString("\n")
        }

        viewModel.isLoading.observe(this) { isLoading ->
            progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }

    /**
     * Called when configuration changes and activity handles it.
     * This is ONLY called when android:configChanges="orientation|screenSize"
     * is declared in AndroidManifest.xml.
     *
     * Without configChanges in manifest:
     * - Activity is destroyed and recreated
     * - onConfigurationChanged() is NOT called
     * - onCreate() is called again with savedInstanceState
     *
     * With configChanges in manifest:
     * - Activity is NOT destroyed
     * - onConfigurationChanged() IS called
     * - Same Activity instance handles the change
     */
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)

        val orientation = when (newConfig.orientation) {
            Configuration.ORIENTATION_LANDSCAPE -> "LANDSCAPE"
            Configuration.ORIENTATION_PORTRAIT -> "PORTRAIT"
            else -> "UNDEFINED"
        }

        Log.d(TAG, "========================================")
        Log.d(TAG, "onConfigurationChanged() called!")
        Log.d(TAG, "New orientation: $orientation")
        Log.d(TAG, "Activity instance: #$instanceNumber (same instance)")
        Log.d(TAG, "Activity hashCode: ${this.hashCode()} (unchanged)")
        Log.d(TAG, "========================================")

        updateOrientationText()
    }

    private fun updateOrientationText() {
        val orientation = when (resources.configuration.orientation) {
            Configuration.ORIENTATION_LANDSCAPE -> "Landscape"
            Configuration.ORIENTATION_PORTRAIT -> "Portrait"
            else -> "Undefined"
        }
        tvOrientation.text = "Orientation: $orientation"
    }

    override fun onDestroy() {
        Log.d(TAG, "========================================")
        Log.d(TAG, "onDestroy() - Activity instance #$instanceNumber")
        Log.d(TAG, "isFinishing: $isFinishing")
        if (isFinishing) {
            Log.d(TAG, "Activity is FINISHING (back pressed or finish() called)")
            Log.d(TAG, "ViewModel will be cleared after this!")
        } else {
            Log.d(TAG, "Activity is being RECREATED (configuration change)")
            Log.d(TAG, "ViewModel will SURVIVE!")
        }
        Log.d(TAG, "========================================")
        super.onDestroy()
    }
}
