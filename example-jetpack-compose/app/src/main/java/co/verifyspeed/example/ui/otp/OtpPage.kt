package co.verifyspeed.example.ui.otp

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import co.verifyspeed.example.ui.common.LoadingButton
import co.verifyspeed.example.ui.common.VerificationDialog
import co.verifyspeed.example.ui.common.VerificationScaffold

@Composable
fun OtpPage(
    method: String,
    onVerificationSuccess: () -> Unit,
    onBackPressed: () -> Unit,
    viewModel: OtpViewModel = viewModel(),
) {
    var phoneNumber by rememberSaveable { mutableStateOf("") }
    // A new verification starts with an empty field.
    var code by rememberSaveable(viewModel.isCodeSent) { mutableStateOf("") }

    viewModel.phoneNumber?.let { verifiedNumber ->
        VerificationDialog(
            title = "Verification Successful",
            phoneNumber = verifiedNumber,
            onDismiss = onVerificationSuccess,
        )
    }

    VerificationScaffold("Verify with Code", viewModel.message, onBackPressed) {
        if (!viewModel.isCodeSent) {
            NumberField("Phone number", KeyboardType.Phone, phoneNumber) { phoneNumber = it }
            LoadingButton("Send code", viewModel.isLoading) {
                viewModel.sendCode(method, phoneNumber)
            }
        } else {
            NumberField("Code", KeyboardType.Number, code) { code = it }
            LoadingButton("Verify", viewModel.isLoading) { viewModel.verifyCode(code) }
        }
    }
}

@Composable
private fun NumberField(
    label: String,
    keyboardType: KeyboardType,
    value: String,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth(),
    )
}
