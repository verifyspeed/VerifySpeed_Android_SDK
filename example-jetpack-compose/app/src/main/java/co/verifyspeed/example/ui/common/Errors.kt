package co.verifyspeed.example.ui.common

import android.util.Log
import co.verifyspeed.android.VerifySpeedError
import co.verifyspeed.android.VerifySpeedErrorType

/** The text to show to the user. */
//* TIP: Decide by the type of the error. Its message is for your logs, not for the user
fun Throwable.userMessage(): String =
    when ((this as? VerifySpeedError)?.type) {
        VerifySpeedErrorType.Network -> "The connection failed. Check your internet and try again."
        VerifySpeedErrorType.Server,
        VerifySpeedErrorType.RateLimited -> "Please wait a moment and try again."
        VerifySpeedErrorType.InvalidOtp -> "The code is not correct. Please enter it again."
        VerifySpeedErrorType.AppNotInstalled -> "The app is not installed. Choose another method."
        VerifySpeedErrorType.VerificationFailed,
        VerifySpeedErrorType.VerificationTimedOut,
        VerifySpeedErrorType.VerificationNotActive,
        VerifySpeedErrorType.InvalidDeepLink -> "The verification did not work. Please start again."
        // Always write an else: new types can be added.
        else -> "Something went wrong. Please start again."
    }

//* TIP: Never log verification keys, deep links, tokens, codes or phone numbers
fun logError(error: Throwable) {
    val details =
        if (error is VerifySpeedError) {
            "${error.type}, code ${error.code}, HTTP ${error.httpStatus}: ${error.message}"
        } else {
            error.javaClass.simpleName
        }
    Log.e("VerifySpeedExample", details)
}
