package co.verifyspeed.example.ui.main

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import co.verifyspeed.example.data.VerifySpeedService

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val verifySpeedService = VerifySpeedService()
    var isLoading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var phoneNumber by mutableStateOf<String?>(null)
        private set
    var showSuccessDialog by mutableStateOf(false)
        private set

    fun showSuccessDialog() {
        showSuccessDialog = true
    }

    fun hideSuccessDialog() {
        showSuccessDialog = false
    }

    suspend fun getPhoneNumberFromToken(token: String) {
        try {
            isLoading = true
            val number = verifySpeedService.getPhoneNumber(token)
            phoneNumber = number
        } catch (e: Exception) {
            // Handle error if needed
        } finally {
            isLoading = false
        }
    }
}
