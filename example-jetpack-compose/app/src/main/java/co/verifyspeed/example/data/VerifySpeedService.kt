package co.verifyspeed.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class VerifySpeedService {
    companion object {
        private const val BASE_URL = "YOUR_BASE_URL"
    }

    suspend fun getVerificationKey(methodName: String): VerificationKeyModel {
        return withContext(Dispatchers.IO) {
            //* TIP: Get verification key and deep link
            val url = URL("$BASE_URL/YOUR_ENDPOINT")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.doOutput = true

            val requestBody = JSONObject().apply { put("methodName", methodName) }
            connection.outputStream.write(requestBody.toString().toByteArray())

            val response = readResponse(connection)
            VerificationKeyModel(
                    verificationKey = response.getString("verificationKey"),
                    deepLink = response.optString("deepLink")
            )
        }
    }

    suspend fun getPhoneNumber(token: String): String {
        return withContext(Dispatchers.IO) {
            val url = URL("$BASE_URL/YOUR_ENDPOINT")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.doOutput = true

            val requestBody = JSONObject().apply { put("token", token) }
            connection.outputStream.write(requestBody.toString().toByteArray())

            val response = readResponse(connection)
            response.getString("phoneNumber")
        }
    }

    private fun readResponse(connection: HttpURLConnection): JSONObject {
        val reader = BufferedReader(InputStreamReader(connection.inputStream))
        val response = StringBuilder()
        var line: String?
        while (reader.readLine().also { line = it } != null) {
            response.append(line)
        }
        reader.close()
        return JSONObject(response.toString())
    }
}
