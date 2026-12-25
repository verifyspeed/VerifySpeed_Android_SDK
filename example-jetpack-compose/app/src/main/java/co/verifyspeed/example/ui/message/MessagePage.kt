package co.verifyspeed.example.ui.message

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import co.verifyspeed.example.ui.common.LoadingButton
import co.verifyspeed.example.ui.common.VerificationDialog
import co.verifyspeed.example.ui.common.VerificationScaffold

@Composable
fun MessagePage(
    method: String,
    onVerificationSuccess: () -> Unit,
    onBackPressed: () -> Unit,
    viewModel: MessageViewModel = viewModel(),
) {
    viewModel.phoneNumber?.let { phoneNumber ->
        VerificationDialog(
            title = "Verification Successful",
            phoneNumber = phoneNumber,
            onDismiss = onVerificationSuccess,
        )
    }

    VerificationScaffold("Verify with Message", viewModel.message, onBackPressed) {
        LoadingButton("Verify with Message", viewModel.isLoading) {
            viewModel.verifyWithMessage(method)
        }
    }
}
