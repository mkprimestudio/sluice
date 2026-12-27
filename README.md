# Sluice

Paste the links you want to download, see the queue with the real file names, then send the whole queue to the system download manager in one tap. Files land in your normal Downloads folder.

**[العربية ↓](#العربية)**

![Sluice queue screen](docs/screenshot-1.png)

## What it does

- Cleans every link before it is queued: adds `https://` when you type `example.com/file.pdf`, drops trailing punctuation from a copy-paste, and refuses anything that is not a web address.
- Shows the file name it will save (taken from the path, query string stripped, decoded, capped at 120 characters with the extension kept) and the host, so you know what you are getting.
- Removes a single link, or clears the queue, before anything starts.
- Hands the queue to Android's own download manager, so progress and notifications are the system's, not a background service of ours.
- No account, no analytics, no history kept after the queue starts.

## Install

1. Download `sluice-1.1.0.apk` from the [latest release](https://github.com/mkprimestudio/sluice/releases/latest).
2. Open it on the phone (Android 7.0 / API 24 or newer) and allow installing from this source when Android asks.
3. Paste a link, add it, download.

The APK is signed with the MK Prime Studio release key, so it installs over the previous version.

## Build from source

```bash
git clone https://github.com/mkprimestudio/sluice.git
cd sluice
gradle assembleDebug   # Gradle 8.7 + JDK 17
```

Kotlin + Jetpack Compose (Material 3). The link rules are plain Java in `app/src/main/java/app/sluice/Links.java`, covered by JVM tests (`gradle test`).

## Changelog

See [CHANGELOG.md](CHANGELOG.md).

## License

MIT © Mohamed Kamal

---

## العربية

# Sluice — طابور تنزيل

الصق اللينكات اللي عايز تنزّلها، شوف الطابور بأسماء الملفات الحقيقية، وبعدين ابعت الطابور كله لمدير التنزيل بتاع أندرويد بضغطة. الملفات بتنزل في فولدر Downloads العادي.

**المميزات**

- بينضّف كل لينك قبل ما يدخل الطابور: بيضيف `https://` لو كتبت `example.com/file.pdf`، بيشيل علامات الترقيم اللي بتيجي مع النسخ، وبيرفض أي حاجة مش عنوان ويب.
- بيوريك اسم الملف اللي هيتحفظ (من المسار، من غير query string، مع فك الترميز، وبحد 120 حرف مع الحفاظ على الامتداد) واسم الهوست، فتعرف بتنزّل إيه.
- تشيل لينك واحد، أو تفضّي الطابور، قبل ما أي حاجة تبدأ.
- بيسلّم الطابور لمدير التنزيل بتاع أندرويد، فالتقدّم والإشعارات من النظام مش من خدمة بتاعتنا.
- مفيش حساب، ولا تحليلات، ولا سجل بيفضل بعد ما الطابور يبدأ.

**التثبيت**

1. نزّل `sluice-1.1.0.apk` من [آخر إصدار](https://github.com/mkprimestudio/sluice/releases/latest).
2. افتحه على أندرويد 7.0 (API 24) أو أحدث، واسمح بالتثبيت من المصدر.
3. الصق لينك، ضيفه، ونزّل.

**البناء من المصدر:** `gradle assembleDebug` (Gradle 8.7 + JDK 17). قواعد اللينكات في `Links.java` ومغطاة باختبارات.

**الترخيص:** MIT © محمد كمال
