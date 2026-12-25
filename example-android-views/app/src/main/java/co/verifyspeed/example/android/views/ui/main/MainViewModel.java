package co.verifyspeed.example.android.views.ui.main;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

import co.verifyspeed.android.MethodModel;
import co.verifyspeed.android.VerifySpeed;
import co.verifyspeed.android.VerifySpeedError;
import co.verifyspeed.android.VerifySpeedErrorType;
import co.verifyspeed.example.android.views.data.VerifySpeedService;
import co.verifyspeed.example.android.views.ui.common.Errors;

public class MainViewModel extends ViewModel {
    private final VerifySpeedService verifySpeedService = new VerifySpeedService();
    private final MutableLiveData<List<MethodModel>> methods = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> canRetry = new MutableLiveData<>(false);
    private final MutableLiveData<String> message = new MutableLiveData<>();
    private final MutableLiveData<String> phoneNumber = new MutableLiveData<>();

    public LiveData<List<MethodModel>> getMethods() {
        return methods;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<Boolean> getCanRetry() {
        return canRetry;
    }

    public LiveData<String> getMessage() {
        return message;
    }

    public LiveData<String> getPhoneNumber() {
        return phoneNumber;
    }

    public void loadMethods() {
        // onCreate runs again after a rotation: the methods are then already here.
        if (Boolean.TRUE.equals(isLoading.getValue()) || methods.getValue() != null) return;
        isLoading.setValue(true);
        canRetry.setValue(false);
        message.setValue(null);

        //* TIP: Initialize to get available methods
        //* Use whenComplete. Do not call get() or join() here: they block the main thread
        VerifySpeed.initialize().whenComplete((result, error) -> {
            isLoading.setValue(false);
            if (error != null) {
                Errors.log(error);
                message.setValue(isClientKeyMissing(error)
                        ? "Please set your client key in MainActivity"
                        : Errors.userMessage(error));
                canRetry.setValue(true);
            } else if (result.isEmpty()) {
                message.setValue("No verification method is available");
                canRetry.setValue(true);
            } else {
                methods.setValue(result);
            }
        });
    }

    private static boolean isClientKeyMissing(Throwable error) {
        return error instanceof VerifySpeedError
                && ((VerifySpeedError) error).getType() == VerifySpeedErrorType.ClientKeyNotSet;
    }

    public void checkInterruptedSession() {
        //* TIP: Check for interrupted session
        //* The token is null if there is nothing to continue, or if there is no result yet
        VerifySpeed.checkInterruptedSession(token -> {
            if (token != null) loadPhoneNumber(token);
        });
    }

    private void loadPhoneNumber(String token) {
        verifySpeedService.getPhoneNumber(token).whenComplete((number, error) -> {
            if (error != null) {
                Errors.log(error);
                message.setValue("Failed to get phone number");
            } else {
                phoneNumber.setValue(number);
            }
        });
    }

    public void dismissPhoneNumber() {
        phoneNumber.setValue(null);
    }
}
