package co.verifyspeed.example.android.views.ui.otp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.color.DynamicColors;

import co.verifyspeed.example.android.views.R;
import co.verifyspeed.example.android.views.ui.common.VerificationDialog;

//* TIP: OTP Activity
//* This activity is launched from MainActivity when user selects an OTP verification method
//* The user enters the phone number, gets a code and enters it here

public class OtpActivity extends AppCompatActivity {
    private OtpViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        DynamicColors.applyToActivityIfAvailable(this);

        setContentView(R.layout.activity_otp);

        // Get method from intent
        String method = getIntent().getStringExtra("method");
        if (method == null) {
            finish();
            return;
        }

        viewModel = new ViewModelProvider(this).get(OtpViewModel.class);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        EditText phoneNumberInput = findViewById(R.id.phoneNumberInput);
        EditText codeInput = findViewById(R.id.codeInput);
        findViewById(R.id.sendCodeButton).setOnClickListener(v -> {
            codeInput.setText("");
            viewModel.sendCode(method, phoneNumberInput.getText().toString());
        });
        findViewById(R.id.verifyButton).setOnClickListener(v ->
                viewModel.verifyCode(codeInput.getText().toString()));

        observeViewModelStates();
    }

    private void observeViewModelStates() {
        View phoneNumberStep = findViewById(R.id.phoneNumberStep);
        View codeStep = findViewById(R.id.codeStep);
        Button sendCodeButton = findViewById(R.id.sendCodeButton);
        Button verifyButton = findViewById(R.id.verifyButton);
        ProgressBar progressBar = findViewById(R.id.progressBar);
        TextView messageText = findViewById(R.id.messageText);

        viewModel.getVerificationKey().observe(this, verificationKey -> {
            boolean isCodeSent = verificationKey != null;
            phoneNumberStep.setVisibility(isCodeSent ? View.GONE : View.VISIBLE);
            codeStep.setVisibility(isCodeSent ? View.VISIBLE : View.GONE);
        });

        viewModel.getIsLoading().observe(this, isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            sendCodeButton.setEnabled(!isLoading);
            verifyButton.setEnabled(!isLoading);
        });

        viewModel.getMessage().observe(this, messageText::setText);

        viewModel.getPhoneNumber().observe(this, phoneNumber ->
                VerificationDialog.show(
                        this,
                        "Verification Successful",
                        phoneNumber,
                        this::finish
                ));
    }
}
