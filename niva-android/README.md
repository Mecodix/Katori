# Katori — Native Android App (IFCT 2017)

100% offline native Kotlin + Jetpack Compose Android app built on the complete **IFCT 2017** dataset (542 Indian foods, 207 lab-measured nutrients, regional Indian names, RDA & UL targets, Balance ratios, Top Foods finder, Katori Duel, and My Thali).

## Option A — Build APK without a PC (GitHub Actions, ~3 mins)
1. Create a new repository on GitHub (even from your phone browser).
2. Upload the contents of this folder to the repository.
3. Open the **Actions** tab → **Build Katori Android APK** → download `katori-ifct2017-debug-apk` from Artifacts, unzip, and install `app-debug.apk`.

## Option B — Build in Android Studio
1. Open this folder in **Android Studio Ladybug (2024.2+)** with JDK 17.
2. Let Gradle sync, then click **Run** (or **Build → Build Bundle(s) / APK(s) → Build APK(s)**).
