package co.verifyspeed.example.ui.message

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.verifyspeed.android.VerifySpeed
import co.verifyspeed.android.VerifySpeedError
import co.verifyspeed.android.VerifySpeedListener
import co.verifyspeed.example.data.VerifySpeedService
import co.verifyspeed.example.ui.common.logError
import co.verifyspeed.example.ui.common.userMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

//* TIP: Keep the result in a ViewModel: the screen can be created again while the user is away
class MessageViewModel : ViewModel() {
    private val verifySpeedService = VerifySpeedService()

    var isLoading by mutableStateOf(false)
        private set

    var message by mutableStateOf<String?>(null)
        private set

    var phoneNumber by mutableStateOf<String?>(null)
        private set

    fun verifyWithMessage(method: String) {
        viewModelScope.launch {
            isLoading = true
            message = null
            try {
                // Get verification key and deep link
                val response = verifySpeedService.getVerificationKey(method)

                //* TIP: Verify phone number with Deep Link
                VerifySpeed.verifyPhoneNumberWithDeepLink(
                    response.deepLink,
                    response.verificationKey,
                    true,
                    listener,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                showError(e)
            } finally {
                isLoading = false
            }
        }
    }

    private val listener =
        object : VerifySpeedListener {
            override fun onSuccess(token: String) = getPhoneNumber(token)

            override fun onFail(error: VerifySpeedError) = showError(error)

            //* TIP: Optional. This is not the end: onSuccess or onFail can still follow
            override fun onPending() {
                message = "Waiting for your message..."
            }
        }

    private fun getPhoneNumber(token: String) {
        viewModelScope.launch {
            isLoading = true
            message = null
            try {
                phoneNumber = verifySpeedService.getPhoneNumber(token)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logError(e)
                message = "Failed to get phone number"
            } finally {
                isLoading = false
            }
        }
    }

    private fun showError(error: Throwable) {
        logError(error)
        message = error.userMessage()
    }
}
