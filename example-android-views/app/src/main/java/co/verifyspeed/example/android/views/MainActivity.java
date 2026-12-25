package co.verifyspeed.example.android.views;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.color.DynamicColors;

import java.util.List;

import co.verifyspeed.android.MethodModel;
import co.verifyspeed.android.VerifySpeed;
import co.verifyspeed.example.android.views.ui.common.VerificationDialog;
import co.verifyspeed.example.android.views.ui.main.MainViewModel;
import co.verifyspeed.example.android.views.ui.message.MessageActivity;
import co.verifyspeed.example.android.views.ui.otp.OtpActivity;

public class MainActivity extends AppCompatActivity {
    private MainViewModel viewModel;
    private LinearLayout methodsContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply dynamic colors
        DynamicColors.applyToActivityIfAvailable(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //* TIP: Set your activity
        VerifySpeed.setActivity(this);

        //* TIP: Set your client key, before you call initialize
        VerifySpeed.setClientKey("YOUR_CLIENT_KEY");

        methodsContainer = findViewById(R.id.methodsContainer);
        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        findViewById(R.id.retryButton).setOnClickListener(v -> viewModel.loadMethods());
        observeViewModelStates();

        viewModel.loadMethods();
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Here, so that it also runs when the user comes back from MessageActivity.
        viewModel.checkInterruptedSession();
    }

    private void observeViewModelStates() {
        ProgressBar progressBar = findViewById(R.id.progressBar);
        TextView messageText = findViewById(R.id.messageText);
        View retryButton = findViewById(R.id.retryButton);

        viewModel.getIsLoading().observe(this, isLoading ->
                progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE));

        viewModel.getCanRetry().observe(this, canRetry ->
                retryButton.setVisibility(canRetry ? View.VISIBLE : View.GONE));

        viewModel.getMessage().observe(this, message -> {
            messageText.setText(message);
            messageText.setVisibility(message != null ? View.VISIBLE : View.GONE);
        });

        viewModel.getMethods().observe(this, this::createMethodButtons);

        viewModel.getPhoneNumber().observe(this, phoneNumber -> {
            if (phoneNumber != null) {
                VerificationDialog.show(
                        this,
                        "Interrupted Session Found",
                        phoneNumber,
                        viewModel::dismissPhoneNumber
                );
            }
        });
    }

    @SuppressLint("SetTextI18n")
    private void createMethodButtons(List<MethodModel> methods) {
        methodsContainer.removeAllViews();

        for (MethodModel method : methods) {
            //* TIP: Decide by the method name. The display name is the text for the user
            Class<?> screen;
            if (method.getMethodName().endsWith("-message")) {
                screen = MessageActivity.class;
            } else if (method.getMethodName().endsWith("-otp")) {
                screen = OtpActivity.class;
            } else {
                continue;
            }

            Button button = new Button(this);
            button.setText("Sign in with " + method.getDisplayName());
            button.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));
            button.setOnClickListener(v -> startActivity(
                    new Intent(this, screen).putExtra("method", method.getMethodName())));
            methodsContainer.addView(button);
        }
    }
}
