package co.verifyspeed.example.ui.main

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.verifyspeed.android.MethodModel
import co.verifyspeed.android.VerifySpeed
import co.verifyspeed.android.VerifySpeedError
import co.verifyspeed.android.VerifySpeedErrorType
import co.verifyspeed.example.data.VerifySpeedService
import co.verifyspeed.example.ui.common.logError
import co.verifyspeed.example.ui.common.userMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {
    private val verifySpeedService = VerifySpeedService()

    var methods by mutableStateOf<List<MethodModel>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var message by mutableStateOf<String?>(null)
        private set

    var phoneNumber by mutableStateOf<String?>(null)
        private set

    fun loadMethods() {
        // onCreate runs again after a rotation: the methods are then already here.
        if (isLoading || methods.isNotEmpty()) return
        isLoading = true
        message = null

        //* TIP: Initialize to get available methods
        //* Use whenComplete. Do not call get() or join() here: they block the main thread
        VerifySpeed.initialize().whenComplete { result, error ->
            isLoading = false
            if (error == null) {
                methods = result
                if (result.isEmpty()) message = "No verification method is available"
            } else {
                logError(error)
                message =
                    if ((error as? VerifySpeedError)?.type == VerifySpeedErrorType.ClientKeyNotSet)
                        "Please set your client key in MainActivity"
                    else error.userMessage()
            }
        }
    }

    fun checkInterruptedSession() {
        //* TIP: Check for interrupted session
        //* The token is null if there is nothing to continue, or if there is no result yet
        VerifySpeed.checkInterruptedSession { token -> if (token != null) getPhoneNumber(token) }
    }

    fun dismissPhoneNumber() {
        phoneNumber = null
    }

    private fun getPhoneNumber(token: String) {
        viewModelScope.launch {
            try {
                phoneNumber = verifySpeedService.getPhoneNumber(token)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logError(e)
                message = "Failed to get phone number"
            }
        }
    }
}
