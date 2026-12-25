package co.verifyspeed.example.ui.common

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun VerificationDialog(title: String, phoneNumber: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text("Your verified phone number is: $phoneNumber") },
        confirmButton = { TextButton(onClick = onDismiss) { Text("OK") } },
    )
}
