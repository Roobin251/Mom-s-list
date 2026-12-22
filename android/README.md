# Mom’s List · Android

Typing-only grocery list. Android 6 and newer, Java, native Android views. No third-party runtime dependencies, network access, microphone or login.

Use the தமிழ் / EN button to switch interface languages. Enter grocery names in any script supported by the phone’s keyboard and fonts. Item text is preserved as entered. Changing interface language leaves existing names untouched. Units use short labels. Quantity defaults to one. Quick picks fill the form for review.

Check off purchases, edit quantities or delete via Edit. Undo restores the previous list after a change. Data stays in app-private local storage. Uninstalling or clearing app data deletes the list. Share sends a text copy to an app you choose.

## Build

From the android directory with JDK 17, Gradle 8.11.1 and Android SDK 35 run `gradle :app:assembleDebug`. Output is under app/build/outputs/apk/debug. CI debug builds may use different signing keys, so don't rely on a test install for permanent storage.

## Phone checks

- Enable airplane mode. Add அரிசி, Tea powder, दूध and تفاح. Try 0.5 kg and a blank quantity.
- Switch the interface from English to Tamil. Confirm the names stay unchanged.
- Rotate during entry, check off an item, edit another, close and reopen.
- Clear picked items, undo, cancel clearing the whole list, then verify the share preview.
- Try the smallest available screen with large fonts and a screen reader.
