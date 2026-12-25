package co.verifyspeed.example.ui.otp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.verifyspeed.android.VerifySpeed
import co.verifyspeed.android.VerifySpeedError
import co.verifyspeed.android.VerifySpeedErrorType
import co.verifyspeed.android.VerifySpeedListener
import co.verifyspeed.example.data.VerifySpeedService
import co.verifyspeed.example.ui.common.logError
import co.verifyspeed.example.ui.common.userMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class OtpViewModel : ViewModel() {
    private val verifySpeedService = VerifySpeedService()
    private var verificationKey by mutableStateOf<String?>(null)

    val isCodeSent: Boolean
        get() = verificationKey != null

    var isLoading by mutableStateOf(false)
        private set

    var message by mutableStateOf<String?>(null)
        private set

    var phoneNumber by mutableStateOf<String?>(null)
        private set

    fun sendCode(method: String, phoneNumber: String) {
        viewModelScope.launch {
            isLoading = true
            message = null
            try {
                //* TIP: The code is sent when your backend creates the verification
                verificationKey =
                    verifySpeedService.getVerificationKey(method, phoneNumber).verificationKey
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logError(e)
                message = "Failed to send the code"
            } finally {
                isLoading = false
            }
        }
    }

    fun verifyCode(code: String) {
        isLoading = true
        message = null

        //* TIP: Validate the code that the user entered
        VerifySpeed.validateOTP(
            code,
            verificationKey,
            object : VerifySpeedListener {
                override fun onSuccess(token: String) = getPhoneNumber(token)

                override fun onFail(error: VerifySpeedError) {
                    isLoading = false
                    logError(error)
                    message = error.userMessage()
                    if (!canTryAgain(error)) verificationKey = null
                }
            },
        )
    }

    //* TIP: After these errors, the user can send a code for the same verification again
    //* After all others, start a new verification
    private fun canTryAgain(error: VerifySpeedError): Boolean =
        when (error.type) {
            VerifySpeedErrorType.InvalidOtp,
            VerifySpeedErrorType.Network,
            VerifySpeedErrorType.Server,
            VerifySpeedErrorType.RateLimited -> true
            else -> false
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
            } finally {
                isLoading = false
            }
        }
    }
}
