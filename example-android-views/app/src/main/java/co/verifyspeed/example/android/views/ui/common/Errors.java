package co.verifyspeed.example.android.views.ui.common;

import android.util.Log;

import co.verifyspeed.android.VerifySpeedError;

public final class Errors {
    private Errors() {
    }

    /** The text to show to the user. */
    //* TIP: Decide by the type of the error. Its message is for your logs, not for the user
    public static String userMessage(Throwable error) {
        if (error instanceof VerifySpeedError) {
            switch (((VerifySpeedError) error).getType()) {
                case Network:
                    return "The connection failed. Check your internet and try again.";
                case Server:
                case RateLimited:
                    return "Please wait a moment and try again.";
                case InvalidOtp:
                    return "The code is not correct. Please enter it again.";
                case AppNotInstalled:
                    return "The app is not installed. Choose another method.";
                case VerificationFailed:
                case VerificationTimedOut:
                case VerificationNotActive:
                case InvalidDeepLink:
                    return "The verification did not work. Please start again.";
                default:
                    // Always write a default: new types can be added.
                    break;
            }
        }
        return "Something went wrong. Please start again.";
    }

    //* TIP: Never log verification keys, deep links, tokens, codes or phone numbers
    public static void log(Throwable error) {
        String details = error.getClass().getSimpleName();
        if (error instanceof VerifySpeedError) {
            VerifySpeedError e = (VerifySpeedError) error;
            details = e.getType() + ", code " + e.getCode() + ", HTTP " + e.getHttpStatus()
                    + ": " + e.getMessage();
        }
        Log.e("VerifySpeedExample", details);
    }
}
