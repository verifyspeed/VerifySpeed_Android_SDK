# VerifySpeed Android SDK

Phone number verification for Android apps with [VerifySpeed](https://verifyspeed.com): WhatsApp, Telegram, SMS.

Requires `minSdk 24` and AndroidX (`android.useAndroidX=true`).

## Install

The SDK is on Maven Central. Most Android projects already use it. If yours does not, add `mavenCentral()` to `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}
```

Add the library to your app's `build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.verifyspeed:verifyspeed-android:2.0.0-rc.2")
}
```

If your app uses the older `com.github.verifyspeed:VerifySpeed_Android_SDK` from JitPack, remove that line. An app cannot use both.

## Use

1. The user picks a method. Your app sends its `methodName` to your backend, and for the `...-otp` methods also the phone number.
2. Your backend creates the verification with your server key and gives the app the `verificationKey`. For the `...-message` methods it also gives a `deepLink` (step 3a below). For the `...-otp` methods, the code is sent to the user at this moment (step 3b).
3. The app gets a token and sends it to your backend. Your backend gets the verified phone number with it. Do not trust a phone number that comes from the app.

Never put the server key in the app.

```kotlin
import co.verifyspeed.android.VerifySpeed
import co.verifyspeed.android.VerifySpeedError
import co.verifyspeed.android.VerifySpeedListener

// 1. Set up, in onCreate of the screen that starts the verification
VerifySpeed.setActivity(this)
VerifySpeed.setClientKey("YOUR_CLIENT_KEY")

// 2. Get the verification methods that are available
VerifySpeed.initialize().whenComplete { methods, error ->
    if (error != null) {
        val type = (error as? VerifySpeedError)?.type // methods is null here
    } else {
        // each method has a methodName for your backend and a displayName for the user
    }
}

// 3a. WhatsApp or Telegram message
VerifySpeed.verifyPhoneNumberWithDeepLink(deepLink, verificationKey, true, object : VerifySpeedListener {
    override fun onSuccess(token: String) { /* send the token to your backend */ }
    override fun onFail(error: VerifySpeedError) { /* decide by error.type, see below */ }
    override fun onPending() { /* optional: the user came back, the message has not arrived yet */ }
})

// 3b. OTP code (WhatsApp, Telegram or SMS)
VerifySpeed.validateOTP(code, verificationKey, object : VerifySpeedListener {
    override fun onSuccess(token: String) { /* send the token to your backend */ }
    override fun onFail(error: VerifySpeedError) { /* decide by error.type, see below */ }
})
```

`validateOTP` also returns a future with the token, if you prefer that to a listener. The listener can then be `null`. Do not send the token to your backend from both.

```kotlin
// 4. In onCreate, after setActivity: was a message verification finished while the app was closed?
VerifySpeed.checkInterruptedSession { token ->
    if (token != null) { /* send the token to your backend */ }
}
```

Listeners are called on the main thread. The same is true for `whenComplete` if you add it on the main thread. Do network calls, such as sending the token, on a background thread, and do not block the main thread with `get()` or `join()`.

If a future fails, `whenComplete` on the returned future gets the `VerifySpeedError` itself. After another step, such as `thenApply` or `thenAccept`, and with `get()` or `join()`, it is wrapped: there it is the `cause` of the exception.

Android can create your screen again while a verification runs, for example when the phone is rotated. The listener is then still the one that you passed. So let it write the result to a `ViewModel` or another object that outlives the screen, not to views.

`verifyPhoneNumberWithDeepLink` throws a `VerifySpeedError` (type `ActivityNotSet`) if `setActivity` was not called. Java works the same way; there, wrap this call in `try`/`catch`.

The third argument, `redirectToStore`, decides what happens when WhatsApp or Telegram is not installed: `true` opens its store page (after installing it, the user has to start again: offer a button for that), `false` opens nothing and `onFail` gets the type `AppNotInstalled`.

`onPending` is not an end state: `onSuccess` or `onFail` can still follow. A message verification has 5 minutes to finish. Only one can run at a time: a new one replaces the old one, whose listener is not called anymore. It is also not called anymore when the Activity that started the verification is gone.

`error.message` is for your logs, not for the user. If you ask VerifySpeed for help, send `error.code` and `error.httpStatus` (each can be `null`) and `VerifySpeed.VERSION` too. Decide by `error.type`:

| Type | What to do |
|---|---|
| `Network`, `Server`, `RateLimited` | Message: call `checkInterruptedSession`. OTP: let the user send the same code again after a short wait. |
| `InvalidOtp` | Let the user enter the code again. |
| `AppNotInstalled` | Offer another method. |
| `VerificationFailed`, `VerificationTimedOut`, `VerificationNotActive`, `InvalidDeepLink` | Start a new verification. |
| `ClientKeyNotSet`, `ActivityNotSet`, `Client`, `InsufficientBalance` | Check your keys, your setup and your balance. |
| any other | Show a general error, and let the user start again. New types can be added. |

Other calls:

- `VerifySpeed.cancel()` drops a message verification, so it can not be continued later. Call it when the user gives up or signs out, but not when a screen is only created again, for example after a rotation.
- `VerifySpeed.checkInterruptedSession(callback)` returns the token of a message verification that finished while your app was closed, or after `onFail` with the type `Network`, `Server` or `RateLimited`. Call it when your screen is created, after `setActivity`. `null` means there is nothing to continue, the message has not arrived yet, or the check failed (then the returned future has the error). If your app knows that a verification was started, call it again every few seconds. It works for 5 minutes after the verification began.

The SDK notices by itself that the user came back to your app. You do not need to call `VerifySpeed.notifyOnResumed()`.

There are two small example apps: [Jetpack Compose](https://github.com/verifyspeed/VerifySpeed_Android_SDK/tree/main/example-jetpack-compose) (Kotlin) and [Android Views](https://github.com/verifyspeed/VerifySpeed_Android_SDK/tree/main/example-android-views) (Java).

## Crash reports

If the SDK itself fails unexpectedly, it sends a short report to VerifySpeed, through an external crash reporting provider: error class, stack trace, time, SDK version, Android version, device model, and whether the app is a debug build. The stack trace can contain names of classes and methods of your app. A report never includes phone numbers, codes, keys or tokens.

Crash reports are on by default. For the Data safety form of Google Play, take them into account as crash logs. To turn them off, call `VerifySpeed.setCrashReporting(false)` each time your app starts, for example in `Application.onCreate`.

## License

MIT
