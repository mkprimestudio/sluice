# Sluice

**Paste a link, keep the queue in sight, open the file when it lands.**

![Sluice](screenshot.png)

Sluice is a small download queue for Android. It hands the actual transfer to the system download manager — the same engine Chrome and the Play Store use — and shows you what is queued, how far along it is, and where it went. No accounts, no analytics, no third-party libraries.

## Who it is for

- Someone sent you a big file link and you want it downloading in the background, not in a browser tab that dies when you switch apps.
- You want to see the queue: what is running, what finished, what failed and why.
- You do not want a "download accelerator" that wants permissions over your whole storage and phones home.

## Install

1. Download `sluice-1.0.0.apk` from the [Releases page](../../releases).
2. Open it on the phone and allow installing from that source when Android asks.
3. Install, open, paste a link, tap **Add to queue**.

Requires Android 7.0 (API 24) or newer.

## What it does

- **Cleans up what you paste:** adds `https://` when it is missing, trims stray punctuation, rejects anything that is not a web address (no `ftp://`, no `file://`).
- **Names the file** from the URL path, decoding `%20` and similar, trimming very long names while keeping the extension.
- **Queues it** with the system `DownloadManager`: it keeps downloading with the app closed, survives reboots, shows its own notification, and lands in the phone's public **Downloads** folder.
- **Shows the queue:** percent, bytes so far, total size, state (queued / running / done / failed with the system's reason code).
- **Opens** finished files with whatever app handles that type, or **removes** an entry (which also cancels a running download).

## Privacy

- The app declares `INTERNET` — downloading is the whole point — and it talks only to the address you paste. There is no other endpoint in the code.
- No analytics, no crash reporting, no accounts, no third-party SDKs.
- `android:allowBackup="false"`. The queue list is kept in the app's own preferences; the files go to the public Downloads folder where you can find them with any file manager.

## Limits, stated plainly

- **No pause button.** Android's `DownloadManager` has no programmatic pause/resume: the system decides when to retry, and resumes on its own when the network comes back. An app that offers a pause button on top of it is either lying or re-implementing the whole transfer; Sluice does neither.
- No segmented/accelerated downloading, no torrents, no media-site ripping, no DRM circumvention. It fetches the URL you give it, the way a browser would.
- No download folder picker: files land in the public Downloads folder.
- No history beyond the current queue.

## Build it yourself

Requirements: JDK 17, Android SDK with `build-tools;34.0.0` and `platforms;android-34`.

```bash
./build.sh                                                                 # unsigned
KS=/path/to/key.jks ALIAS=alias KS_PASS_FILE=/path/to/password ./build.sh  # signed
```

No Gradle, no AndroidX, no dependency downloads: `aapt2` → `javac` → `d8` → `zipalign` → `apksigner`.

### Tests

The URL and formatting rules are plain Java (`src/app/sluice/Links.java`), tested on a desktop JVM — 31 checks covering scheme handling, rejected schemes, host validation, name derivation (query strings, fragments, percent-encoding, `+`, root URLs, very long names), byte/percent formatting and state names:

```bash
javac -d out src/app/sluice/Links.java tests/LinksTest.java
java -cp out LinksTest
```

The screen is tested with Robolectric, which starts the real activity and renders the queue with Android's graphics stack:

```bash
cd uitest && gradle test
```

## What was and was not tested

- **Tested:** 31 JVM checks on the link and formatting rules; Robolectric starts the activity and renders the queue (the screenshot above is that render).
- **Checked statically:** manifest (`app.sluice`, versionCode 1, minSdk 24, targetSdk 34, `INTERNET` only), launcher activity, signature (v2 + v3 via `apksigner verify`).
- **Not tested:** a real download on a physical device — the build machine has no emulator, and `DownloadManager` is a system service that cannot be exercised off-device. The queue UI, the enqueue call and the file naming are the parts to try first on a phone.

## License

MIT — see [LICENSE](LICENSE).
