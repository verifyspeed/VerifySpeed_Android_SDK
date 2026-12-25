package co.verifyspeed.example.android.views.ui.message;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.color.DynamicColors;

import co.verifyspeed.android.VerifySpeed;
import co.verifyspeed.example.android.views.R;
import co.verifyspeed.example.android.views.ui.common.VerificationDialog;

//* TIP: Message Activity
//* This activity is launched from MainActivity when user selects a message-based verification method
//* The user sends the message in WhatsApp or Telegram and comes back to the app
//* The SDK notices that by itself: you do not need to override onResume

public class MessageActivity extends AppCompatActivity {
    private MessageViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        DynamicColors.applyToActivityIfAvailable(this);

        setContentView(R.layout.activity_message);

        //* TIP: Set your activity
        VerifySpeed.setActivity(this);

        // Get method from intent
        String method = getIntent().getStringExtra("method");
        if (method == null) {
            finish();
            return;
        }

        viewModel = new ViewModelProvider(this).get(MessageViewModel.class);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        findViewById(R.id.verifyButton)
                .setOnClickListener(v -> viewModel.verifyWithMessage(method));

        observeViewModelStates();
    }

    private void observeViewModelStates() {
        Button verifyButton = findViewById(R.id.verifyButton);
        ProgressBar progressBar = findViewById(R.id.progressBar);
        TextView messageText = findViewById(R.id.messageText);

        viewModel.getIsLoading().observe(this, isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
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
