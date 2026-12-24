# Autiroutine Android builds

The signed release APK (`Autiroutine.apk`) and Play Store AAB (`Autiroutine.aab`) in this
folder are built from [`../native/`](../native/).

Rebuild from the `autiroutine/` folder:

```powershell
$env:ANDROID_HOME = "C:\Users\samuktha\ArtiRoti-tools\android-sdk"
& "C:\Users\samuktha\ArtiRoti-tools\gradle\gradle-8.7\bin\gradle.bat" -p native assembleRelease bundleRelease --offline
Copy-Item "native\app\build\outputs\apk\release\app-release.apk" "apk\Autiroutine.apk" -Force
Copy-Item "native\app\build\outputs\bundle\release\app-release.aab" "apk\Autiroutine.aab" -Force
```

The signing keystore is stored at `native/release/autiroutine.jks` (gitignored) — keep it safe
for future app updates.
