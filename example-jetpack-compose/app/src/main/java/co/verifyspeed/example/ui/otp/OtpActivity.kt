package co.verifyspeed.example.ui.otp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import co.verifyspeed.example.ui.theme.ExampleTheme

//* TIP: OTP Activity
//* This activity is launched from MainActivity when user selects an OTP verification method
//* The user enters the phone number, gets a code and enters it here

class OtpActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Get the method from intent
        val method = intent.getStringExtra("method") ?: return finish()

        setContent {
            ExampleTheme {
                OtpPage(
                    method = method,
                    onVerificationSuccess = { finish() },
                    onBackPressed = { finish() },
                )
            }
        }
    }
}
