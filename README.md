# 3D Price Calc

Experimental native Android calculator for estimating 3D printing costs. Built as a personal tool based on an earlier AppSheet prototype.

## Scope

The project models print projects, filament and additional materials, electricity consumption and printer amortization. Check all calculations against your actual material prices, measured consumption and units before using the results for quotes. This is an estimate, not a guarantee of profitability.

## Build and test

Install Android Studio with the SDK required by `app/build.gradle.kts` (API 36, minor version 1), and use a JDK compatible with the project's Gradle wrapper and Android Gradle Plugin. Minimum Android API: 24.

```sh
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

On Windows use `gradlew.bat` instead of `./gradlew`. Debug builds are for testing; use a separate signed release when distributed. The app ID remains unchanged from the existing personal build to avoid an accidental migration.

## Public testing

Use fictional prices and projects. Report the inputs, units, expected and actual output, Android version and app version. Do not include real customer details, invoices, or personal spreadsheets. Personal AppSheet spreadsheets, screenshots and IDE metadata are excluded from the current source tree. The app already includes generic example projects and materials; no personal reference database is needed to build or test it. Historical commits may still contain the original personal reference material.

## License

[PolyForm Shield 1.0.0](LICENSE) for the author's code; third-party dependencies and reference materials retain their own rights.
