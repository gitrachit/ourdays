# Our Days — Shiny & Rachit

A small Android app + home-screen widget that counts every second since
21 July 2026, 11:53 pm. Soft sky, clouds and rolling hills; switches to a
night scene when your phone is in dark mode. Names and date can be changed
inside the app (tap "edit · add widget").

## Get the APK — option A: GitHub (no software needed, works from a laptop)
1. Create a free account at github.com, then make a new **private** repository.
2. Click "uploading an existing file" and drag in everything from this folder
   (including the hidden `.github` folder — easiest is to upload the zip's
   contents from a computer).
3. Open the **Actions** tab. The "Build APK" job runs automatically (~4 min).
4. Open the finished run → download **OurDays-apk** → unzip → `app-debug.apk`.

## Option B: Android Studio
Open this folder in Android Studio → wait for sync → plug in your phone with
USB debugging on → press Run ▶. (Or Build → Build APK.)

## Install on the S24 Ultra
1. Send `app-debug.apk` to the phone and tap it.
2. Allow "Install unknown apps" for the app you opened it from when asked.
3. Open **Our Days**.

## Add the widget
- In the app: tap "edit · add widget" → "Add widget to home screen", or
- Long-press the home screen → Widgets → Our Days → drag it on. It is resizable.

The widget's day count goes up every night at 11:53 pm.
