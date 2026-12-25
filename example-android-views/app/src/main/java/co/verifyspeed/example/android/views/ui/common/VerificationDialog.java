package co.verifyspeed.example.android.views.ui.common;

import android.app.Dialog;
import android.widget.TextView;

import androidx.activity.ComponentActivity;
import androidx.annotation.NonNull;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;

import co.verifyspeed.example.android.views.R;

public final class VerificationDialog {
    private VerificationDialog() {
    }

    public static void show(
            ComponentActivity activity,
            String title,
            String phoneNumber,
            Runnable onDismiss
    ) {
        Dialog dialog = new Dialog(activity);
        dialog.setContentView(R.layout.dialog_verification);
        dialog.setCancelable(false);

        TextView dialogTitle = dialog.findViewById(R.id.dialogTitle);
        TextView phoneNumberText = dialog.findViewById(R.id.phoneNumberText);
        dialogTitle.setText(title);
        phoneNumberText.setText(String.format("Your verified phone number is:\n%s", phoneNumber));

        dialog.findViewById(R.id.okButton).setOnClickListener(v -> {
            dialog.dismiss();
            onDismiss.run();
        });

        // After a rotation, the new activity shows the dialog again.
        activity.getLifecycle().addObserver(new DefaultLifecycleObserver() {
            @Override
            public void onDestroy(@NonNull LifecycleOwner owner) {
                dialog.dismiss();
            }
        });
        dialog.show();
    }
}
