package co.verifyspeed.example.android.views.data;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Calls your backend on a background thread. The futures complete on the main thread. */
public class VerifySpeedService {
    private static final String BASE_URL = "YOUR_BASE_URL";
    private static final ExecutorService BACKGROUND = Executors.newCachedThreadPool();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** The phone number is only needed for the OTP methods: the code is sent to it. */
    public CompletableFuture<VerificationKeyModel> getVerificationKey(
            String methodName,
            @Nullable String phoneNumber
    ) {
        return inBackground(() -> {
            // Get verification key and deep link
            JSONObject requestBody = new JSONObject();
            requestBody.put("methodName", methodName);
            requestBody.put("phoneNumber", phoneNumber);

            JSONObject response = post("/YOUR_ENDPOINT", requestBody);
            return new VerificationKeyModel(
                    response.getString("verificationKey"),
                    response.optString("deepLink")
            );
        });
    }

    public CompletableFuture<String> getPhoneNumber(String token) {
        return inBackground(() -> {
            JSONObject requestBody = new JSONObject();
            requestBody.put("token", token);

            return post("/YOUR_ENDPOINT", requestBody).getString("phoneNumber");
        });
    }

    private static <T> CompletableFuture<T> inBackground(Callable<T> call) {
        CompletableFuture<T> future = new CompletableFuture<>();
        BACKGROUND.execute(() -> {
            try {
                T result = call.call();
                MAIN.post(() -> future.complete(result));
            } catch (Exception e) {
                MAIN.post(() -> future.completeExceptionally(e));
            }
        });
        return future;
    }

    private static JSONObject post(String path, JSONObject requestBody) throws Exception {
        URL url = new URL(BASE_URL + path);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setDoOutput(true);
        connection.getOutputStream().write(requestBody.toString().getBytes());
        return readResponse(connection);
    }

    private static JSONObject readResponse(HttpURLConnection connection) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            response.append(line);
        }
        reader.close();
        return new JSONObject(response.toString());
    }
}
