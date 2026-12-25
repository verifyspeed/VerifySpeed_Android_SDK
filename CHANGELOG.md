# Changelog

## 2.0.0-rc.2

- The result also arrives when the user returns before the message has arrived.
- A short network problem does not end a message verification.
- `onPending` is available on `VerifySpeedListener` (optional).
- With `redirectToStore = false`, a missing messenger is reported as `AppNotInstalled` and nothing is opened.
- A verification continues when the user returns to any screen of the app, not only the one given to `setActivity`.
- Callbacks and futures complete on the main thread. The futures fail with a `VerifySpeedError` when the call fails.
- More exact error types: `Network`, `InsufficientBalance`, `RateLimited`, `InvalidOtp`, `VerificationNotActive`, `VerificationTimedOut`.
- WhatsApp Business, and Telegram from its website, are opened too if the usual app is not installed.
- An OTP code that was accepted gives its token, also after a network problem.
- A missing key, code or link is reported as an error.
- `checkInterruptedSession` fails with `ActivityNotSet` if `setActivity` was not called.
- OTP codes may contain spaces and Arabic, Persian or Kurdish digits.

## 2.0.0-rc.1

Release candidate for 2.0.0.
