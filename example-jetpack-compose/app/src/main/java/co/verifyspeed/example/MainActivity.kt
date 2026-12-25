package co.verifyspeed.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import co.verifyspeed.android.MethodModel
import co.verifyspeed.android.VerifySpeed
import co.verifyspeed.example.ui.common.VerificationDialog
import co.verifyspeed.example.ui.main.MainViewModel
import co.verifyspeed.example.ui.message.MessageActivity
import co.verifyspeed.example.ui.otp.OtpActivity
import co.verifyspeed.example.ui.theme.ExampleTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        //* TIP: Set your activity
        VerifySpeed.setActivity(this)
        //* TIP: Set your client key, before you call initialize
        VerifySpeed.setClientKey("YOUR_CLIENT_KEY")

        viewModel.loadMethods()

        setContent { ExampleTheme { MainContent(viewModel) } }
    }

    override fun onStart() {
        super.onStart()
        // Here, so that it also runs when the user comes back from MessageActivity.
        viewModel.checkInterruptedSession()
    }
}

@Composable
fun MainContent(viewModel: MainViewModel) {
    viewModel.phoneNumber?.let { phoneNumber ->
        VerificationDialog(
            title = "Interrupted Session Found",
            phoneNumber = phoneNumber,
            onDismiss = { viewModel.dismissPhoneNumber() },
        )
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { paddingValues ->
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 16.dp),
        ) {
            viewModel.message?.let { message ->
                Text(
                    text = message,
                    modifier = Modifier.padding(10.dp),
                    textAlign = TextAlign.Center,
                )
            }

            if (viewModel.isLoading) {
                CircularProgressIndicator()
            } else if (viewModel.methods.isEmpty()) {
                Button(onClick = { viewModel.loadMethods() }) { Text("Try again") }
            } else {
                viewModel.methods.forEach { method -> MethodButton(method) }
            }
        }
    }
}

@Composable
fun MethodButton(method: MethodModel) {
    val context = LocalContext.current
    //* TIP: Decide by methodName. displayName is the text for the user
    val screen =
        when {
            method.methodName.endsWith("-message") -> MessageActivity::class.java
            method.methodName.endsWith("-otp") -> OtpActivity::class.java
            else -> return
        }
    Button(
        onClick = {
            context.startActivity(Intent(context, screen).putExtra("method", method.methodName))
        },
        shape = RoundedCornerShape(5.dp),
        modifier = Modifier.padding(vertical = 5.dp).height(60.dp).fillMaxWidth(),
        colors = buttonColors(containerColor = Color.Black, contentColor = Color.White),
    ) {
        Text("Sign in with ${method.displayName}")
    }
}
