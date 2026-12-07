# Notes for further development: War Room Helper

Android app in Kotlin (package `com.hokahn.warroom`, minSdk 24). One activity per screen, rules and unit data in `GameData.kt`.

## Build and release

1. Open the folder in Android Studio, or run `gradlew assembleRelease`.
2. Raise `versionCode` and `versionName` in `app/build.gradle.kts`.
3. Release `WarRoomHelper.apk`.

The build file has no signing configuration and the key is not in the repository. An update installs over an older version only if it is signed with the same key.

No game rules text or artwork of War Room belongs in this repository.

## Rules for this repository

- It is public (MIT). Publish only under the name Hokahn. Before every push, check files, images and built programs for real names, e-mail addresses and local user paths. Remove image metadata.
- Commit as `Hokahn <101795462+Hokahn@users.noreply.github.com>`.
- README text is plain English: short sentences, active voice, no dashes or semicolons.
- The owner writes in German (Swiss spelling) and likes to see a sketch or picture before a larger change.
