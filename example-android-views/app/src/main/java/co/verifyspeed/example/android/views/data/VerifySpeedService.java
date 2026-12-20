package co.verifyspeed.example.android.views.data;

import android.util.Log;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class VerifySpeedService {
    private static final String BASE_URL = "YOUR_BASE_URL";
    private static final String TAG = "VerifySpeedService";
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    public Future<VerificationKeyModel> getVerificationKey(String methodName) {
        return executorService.submit(new Callable<VerificationKeyModel>() {
            @Override
            public VerificationKeyModel call() throws Exception {
                // Get verification key and deep link
                URL url = new URL(BASE_URL + "/YOUR_ENDPOINT");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setDoOutput(true);

                JSONObject requestBody = new JSONObject();
                requestBody.put("methodName", methodName);
                connection.getOutputStream().write(requestBody.toString().getBytes());

                JSONObject response = readResponse(connection);
                return new VerificationKeyModel(
                        response.getString("verificationKey"),
                        response.optString("deepLink")
                );
            }
        });
    }

    public Future<String> getPhoneNumber(String token) {
        return executorService.submit(new Callable<String>() {
            @Override
            public String call() throws Exception {
                URL url = new URL(BASE_URL + "/YOUR_ENDPOINT");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setDoOutput(true);

                JSONObject requestBody = new JSONObject();
                requestBody.put("token", token);
                connection.getOutputStream().write(requestBody.toString().getBytes());

                JSONObject response = readResponse(connection);
                return response.getString("phoneNumber");
            }
        });
    }

    private JSONObject readResponse(HttpURLConnection connection) throws Exception {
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
