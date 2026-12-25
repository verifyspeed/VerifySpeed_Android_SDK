package co.verifyspeed.example.android.views.ui.otp;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import co.verifyspeed.android.VerifySpeed;
import co.verifyspeed.android.VerifySpeedError;
import co.verifyspeed.android.VerifySpeedListener;
import co.verifyspeed.example.android.views.data.VerifySpeedService;
import co.verifyspeed.example.android.views.ui.common.Errors;

public class OtpViewModel extends ViewModel {
    private final VerifySpeedService verifySpeedService = new VerifySpeedService();
    private final MutableLiveData<String> verificationKey = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> message = new MutableLiveData<>();
    private final MutableLiveData<String> phoneNumber = new MutableLiveData<>();

    /** Not null when the code was sent. */
    public LiveData<String> getVerificationKey() {
        return verificationKey;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getMessage() {
        return message;
    }

    public LiveData<String> getPhoneNumber() {
        return phoneNumber;
    }

    public void sendCode(String method, String phoneNumber) {
        isLoading.setValue(true);
        message.setValue(null);

        //* TIP: The code is sent when your backend creates the verification
        verifySpeedService.getVerificationKey(method, phoneNumber)
                .whenComplete((response, error) -> {
                    isLoading.setValue(false);
                    if (error != null) {
                        Errors.log(error);
                        message.setValue("Failed to send the code");
                    } else {
                        verificationKey.setValue(response.getVerificationKey());
                    }
                });
    }

    public void verifyCode(String code) {
        isLoading.setValue(true);
        message.setValue(null);

        //* TIP: Validate the code that the user entered
        VerifySpeed.validateOTP(code, verificationKey.getValue(), new VerifySpeedListener() {
            @Override
            public void onSuccess(@NonNull String token) {
                loadPhoneNumber(token);
            }

            @Override
            public void onFail(@NonNull VerifySpeedError error) {
                isLoading.setValue(false);
                Errors.log(error);
                message.setValue(Errors.userMessage(error));
                if (!canTryAgain(error)) verificationKey.setValue(null);
            }
        });
    }

    //* TIP: After these errors, the user can send a code for the same verification again
    //* After all others, start a new verification
    private static boolean canTryAgain(VerifySpeedError error) {
        switch (error.getType()) {
            case InvalidOtp:
            case Network:
            case Server:
            case RateLimited:
                return true;
            default:
                return false;
        }
    }

    private void loadPhoneNumber(String token) {
        verifySpeedService.getPhoneNumber(token).whenComplete((number, error) -> {
            isLoading.setValue(false);
            if (error != null) {
                Errors.log(error);
                message.setValue("Failed to get phone number");
            } else {
                phoneNumber.setValue(number);
            }
        });
    }
}
