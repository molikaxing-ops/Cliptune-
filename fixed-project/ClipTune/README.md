# ClipTune - Phase 1: Music Player

## What works in this phase
- Import audio files (MP3, M4A and others) with the phone's file picker
- Library, Home (recently played, recently imported, favorites), Settings
- Play/pause, next/previous, seek, shuffle, repeat
- Background playback, notification and lock-screen controls
- Remembers the last song and position
- Favorites, delete, light/dark theme

Not yet built: video import, MP3 extraction, TikTok links, rename, search, sort, playlists.

## Build on GitHub Actions (no Android Studio needed)
1. Unzip ClipTune-Phase1-Fixed.zip. Open the **ClipTune** folder.
2. In your GitHub repository, upload **everything inside** that folder (not the folder
   itself) to the top level, replacing the old files.
3. Hidden items (`.github`, `.gitignore`, `.gitattributes`) are often skipped by browser
   upload. Check that `.github/workflows/build-apk.yml` exists in the repository. If not:
   Add file > Create new file, type `.github/workflows/build-apk.yml` as the name, paste
   the contents of that file, and commit.
4. If `.github/workflows` contains an older workflow of your own, delete it so only
   `build-apk.yml` runs.
5. Open the **Actions** tab > "Build debug APK" > the newest run.
6. When it shows a green tick, scroll to **Artifacts** and download
   `ClipTune-debug-apk`. Unzip it to get `app-debug.apk`, then follow Step 6 below.

Note: each GitHub build is signed with a new temporary key. Android will refuse to install
a new build over an older one. Uninstall the old one first (this deletes the app's copies
of imported songs; your original files stay).

If the run fails, open the red step, find the first line starting with `e:` or
`What went wrong`, and send it back with the lines around it.

## What you need for Android Studio
- A Windows, Mac or Linux computer (8 GB RAM or more, about 15 GB free disk)
- Internet for the first build
- An Android phone with Android 8.0 or newer

## Step 1. Install Android Studio
Download it from https://developer.android.com/studio and install it with the default
("Standard") options. You need version 2026.2.3 (Rabbit 3) or newer.

## Step 2. Unzip the project
You do not need to place any file by hand. The folders are already correct.
- Windows: right-click ClipTune-Phase1-Fixed.zip > Extract All. Use a short path such as C:\Projects
- Mac: double-click the zip

## Step 3. Open it
In Android Studio choose Open, select the **ClipTune** folder (the one that directly
contains settings.gradle.kts), then choose Trust Project.

## Step 4. Wait for "Gradle sync"
The progress bar is at the bottom. The first time can take 5 to 20 minutes.
- If Android Studio shows a link such as "Install missing platform", click it and accept.
- You can also open Tools > SDK Manager > SDK Platforms, tick Android API 37.1, Apply.
- If it offers to upgrade the Android Gradle Plugin, choose not to for now.

## Step 5. Build the APK
Menu: Build > Generate App Bundles or APKs > Generate APKs
(older wording: Build > Build Bundle(s) / APK(s) > Build APK(s))

When it finishes, click "locate" in the pop-up. The file is:

    ClipTune/app/build/outputs/apk/debug/app-debug.apk

## Step 6. Install on your phone
1. Copy app-debug.apk to the phone (USB cable, Google Drive, or Telegram "Saved Messages").
2. Tap the file on the phone.
3. When asked, allow "Install unknown apps" for the app you opened it with.
4. Tap Install.

This is a debug APK: fine for your own phone, not for publishing in a store.

## Step 7. Test it
- [ ] Tap Import audio and pick two or more songs
- [ ] Play, pause, next, previous, drag the seek bar
- [ ] Turn the screen off: music continues, lock screen shows controls
- [ ] Press Home: the notification controls work
- [ ] Unplug headphones: music pauses
- [ ] Close and reopen the app: the last song is there
- [ ] Favorite a song, delete a song, switch the theme

## If the build fails
Open the "Build" tab at the bottom, find the FIRST line marked as an error, and send it
(plus the few lines around it) back in the chat.

## Folder structure
    ClipTune/
      .github/workflows/build-apk.yml                            GitHub Actions build
      settings.gradle.kts, build.gradle.kts, gradle.properties   project setup
      gradlew, gradlew.bat, gradle/                              Gradle wrapper
      app/build.gradle.kts                                       dependencies
      app/src/main/AndroidManifest.xml                           permissions and service
      app/src/main/java/com/cliptune/app/
        ClipTuneApp.kt, MainActivity.kt
        data/       database, settings, importing files
        playback/   background service and player controls
        ui/         screens, components, theme, view model
      app/src/main/res/                                          icons, app name, theme

## Build versions
| Item | Version |
|---|---|
| compileSdk | 37.1 |
| targetSdk / minSdk | 37 / 26 |
| Android Gradle plugin | 9.5.0 |
| Gradle wrapper | 9.6.0 |
| Kotlin and Compose compiler | 2.4.21 |
| KSP | 2.3.13 |
| Compose BOM | 2026.12.00 |

## Roadmap
1. Music player (this phase)
2. Video import, MP3 extraction (128/192/320 kbps), TikTok link screen, temp cleanup
3. Rename, search, sort, playlists
4. Visual polish, storage management, signed release APK
