package co.verifyspeed.example.android.views.ui.message;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import co.verifyspeed.android.VerifySpeed;
import co.verifyspeed.android.VerifySpeedError;
import co.verifyspeed.android.VerifySpeedListener;
import co.verifyspeed.example.android.views.data.VerificationKeyModel;
import co.verifyspeed.example.android.views.data.VerifySpeedService;
import co.verifyspeed.example.android.views.ui.common.Errors;

//* TIP: Keep the result in a ViewModel: the screen can be created again while the user is away
public class MessageViewModel extends ViewModel {
    private final VerifySpeedService verifySpeedService = new VerifySpeedService();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> message = new MutableLiveData<>();
    private final MutableLiveData<String> phoneNumber = new MutableLiveData<>();
    private boolean isScreenClosed = false;

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getMessage() {
        return message;
    }

    public LiveData<String> getPhoneNumber() {
        return phoneNumber;
    }

    public void verifyWithMessage(String method) {
        isLoading.setValue(true);
        message.setValue(null);

        // Get verification key and deep link
        verifySpeedService.getVerificationKey(method, null).whenComplete((response, error) -> {
            // The user left the screen: do not open the messenger anymore.
            if (isScreenClosed) return;
            isLoading.setValue(false);
            if (error != null) {
                showError(error);
            } else {
                startVerification(response);
            }
        });
    }

    private void startVerification(VerificationKeyModel response) {
        try {
            //* TIP: Verify phone number with Deep Link
            VerifySpeed.verifyPhoneNumberWithDeepLink(
                    response.getDeepLink(),
                    response.getVerificationKey(),
                    true, // redirectToStore
                    new VerifySpeedListener() {
                        @Override
                        public void onSuccess(@NonNull String token) {
                            loadPhoneNumber(token);
                        }

                        @Override
                        public void onFail(@NonNull VerifySpeedError error) {
                            showError(error);
                        }

                        //* TIP: Optional. This is not the end: onSuccess or onFail can still follow
                        @Override
                        public void onPending() {
                            message.setValue("Waiting for your message...");
                        }
                    }
            );
        } catch (VerifySpeedError error) {
            // setActivity was not called.
            showError(error);
        }
    }

    private void loadPhoneNumber(String token) {
        isLoading.setValue(true);
        message.setValue(null);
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

    private void showError(Throwable error) {
        Errors.log(error);
        message.setValue(Errors.userMessage(error));
    }

    @Override
    protected void onCleared() {
        isScreenClosed = true;
    }
}
