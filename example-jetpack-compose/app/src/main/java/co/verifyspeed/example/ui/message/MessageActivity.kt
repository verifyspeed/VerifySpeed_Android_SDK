package co.verifyspeed.example.ui.message

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import co.verifyspeed.android.VerifySpeed
import co.verifyspeed.example.ui.theme.ExampleTheme

//* TIP: Message Activity
//* This activity is launched from MainActivity when user selects a message-based verification
// method
//* The user sends the message in WhatsApp or Telegram and comes back to the app
//* The SDK notices that by itself: you do not need to override onResume

class MessageActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Get the method from intent
        val method = intent.getStringExtra("method") ?: return finish()

        //* TIP: Set your activity
        VerifySpeed.setActivity(this)

        setContent {
            ExampleTheme {
                MessagePage(
                    method = method,
                    onVerificationSuccess = { finish() },
                    onBackPressed = { finish() },
                )
            }
        }
    }
}
