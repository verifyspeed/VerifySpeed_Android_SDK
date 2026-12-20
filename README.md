# VerifySpeed Android SDK

Phone number verification for Android apps with [VerifySpeed](https://verifyspeed.com): WhatsApp, Telegram, SMS.

Requires `minSdk 24` and AndroidX (`android.useAndroidX=true`).

## Install

Add JitPack to `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

Add the library to your app's `build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.github.verifyspeed:VerifySpeed_Android_SDK:2.0.0-rc.1")
}
```

## Use

Your backend creates the verification with your server key and gives the app a `verificationKey` and a `deepLink`. The app finishes the verification and gets a token, which it sends back to your backend.

```kotlin
import co.verifyspeed.android.VerifySpeed
import co.verifyspeed.android.VerifySpeedError
import co.verifyspeed.android.VerifySpeedListener

// 1. Set up (for example in onCreate)
VerifySpeed.setActivity(this)
VerifySpeed.setClientKey("YOUR_CLIENT_KEY")

// 2. Get the verification methods that are available
VerifySpeed.initialize().whenComplete { methods, error ->
    // methods: list of methodName / displayName
}

// 3a. WhatsApp or Telegram message
VerifySpeed.verifyPhoneNumberWithDeepLink(deepLink, verificationKey, true, object : VerifySpeedListener {
    override fun onSuccess(token: String) { /* send the token to your backend */ }
    override fun onFail(error: VerifySpeedError) { /* error.message, error.type */ }
})

// 3b. OTP code (WhatsApp, Telegram or SMS)
VerifySpeed.validateOTP(code, verificationKey, object : VerifySpeedListener {
    override fun onSuccess(token: String) { /* send the token to your backend */ }
    override fun onFail(error: VerifySpeedError) { /* error.message, error.type */ }
})
```

Callbacks run on the main thread, so you can update your screen directly. Java works the same way.

Other calls: `VerifySpeed.cancel()` stops a running verification, and `VerifySpeed.checkInterruptedSession(callback)` returns the token of a verification that finished while your app was closed.

## Crash reports

If the SDK itself fails unexpectedly, it can send a short anonymous report (error class, stack trace, SDK version, Android version, device model). It never includes phone numbers, codes, keys or tokens. Turn it off with `VerifySpeed.setCrashReporting(false)`.

## License

MIT
