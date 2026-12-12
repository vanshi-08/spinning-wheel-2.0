# Get the APK

## Option A: build online with GitHub (no Android Studio)
1. Unzip this project on a computer.
2. Create a free account at github.com and make a new repository.
3. Choose "uploading an existing file", drag in everything inside the YesNoWheel folder, and commit.
4. Check that .github/workflows/build-apk.yml is there. If not (some computers hide it),
   use Add file > Create new file, type that exact path, paste the file's contents and commit.
5. Open the Actions tab > Build APK > the latest run (use "Run workflow" if there is none).
6. When it shows a green tick, download app-debug under Artifacts and unzip it to get app-debug.apk.

## Option B: Android Studio
1. File > Open > the YesNoWheel folder. Let it sync and accept any SDK downloads.
2. For the hand-drawn font, download Amatic SC from fonts.google.com and copy
   AmaticSC-Bold.ttf into app/src/main/assets/
3. Build > Build App Bundle(s) / APK(s) > Build APK(s).
4. The file is app/build/outputs/apk/debug/app-debug.apk

# Install on a Motorola phone
1. Send app-debug.apk to the phone (Google Drive or USB cable).
2. Tap it in the Files app. When asked, allow that app to "Install unknown apps".
3. Tap Install. If Play Protect warns about an unknown developer, choose to install anyway.

# Add the 2x2 widget
1. Long-press an empty space on the home screen and tap Widgets.
2. Find "Yes or No Wheel", then hold and drag it onto the screen.
3. Tap the wheel to spin.

Menu names can differ slightly between Android versions.

# Updating later
Each online build is signed with a new debug key, so uninstall the old app before installing a newer APK.

The Gradle wrapper is generated during the online build, so it is not stored in this repository.

# Customise
Open the app, or tap the three dots on the widget. Tap a colour circle or an icon; it applies at once and is remembered.
