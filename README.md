<div align="center">

<img src="banner.png" alt="Sluice: a download queue for Android" width="1200">

<h1>Queue your downloads, hand them to Android.</h1>

<p>
  <a href="https://github.com/mkprimestudio/sluice"><img src="https://img.shields.io/badge/source-GitHub-181717?style=for-the-badge&logo=github&logoColor=white" alt="Source on GitHub"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-22C55E?style=for-the-badge" alt="License: MIT"></a>
  <a href="https://github.com/mkprimestudio/sluice/releases/latest"><img src="https://img.shields.io/badge/APK-v1%2E1%2E0%20%C2%B7%206.2%20MB-0F172A?style=for-the-badge&logo=android&logoColor=3DDC84" alt="Android APK, v1.1.0, 6.2 MB"></a>
</p>

</div>

Sluice takes the links you paste, cleans them up, shows the file name each one will save as, and then hands the whole queue to Android's own download manager in one tap.
Files land in your normal Downloads folder. No account, no analytics, and nothing kept after the queue starts.

![Sluice queue screen](docs/screenshot-1.png)

## Who it's for

- Someone collecting a course's worth of PDFs or a set of images, who does not want to tap each link and then hunt for where it went.
- Anyone who has pasted a link with a trailing bracket and ended up with a file called `report.pdf).zip`.
- People who want the queue visible before anything starts, not after.

## What it does

- Cleans every link before it is queued: adds `https://` when you type `example.com/file.pdf`, drops trailing punctuation from a copy-paste, and refuses anything that is not a web address.
- Shows the file name it will save (from the path, query string stripped, decoded, capped at 120 characters with the extension kept) and the host, so you know what you are getting.
- Removes a single link, or clears the queue, before anything starts.
- Hands the queue to Android's own download manager, so progress and notifications are the system's, not a background service of ours.

## Install

1. Download `sluice-1.1.0.apk` (6.2 MB) from [Releases](https://github.com/mkprimestudio/sluice/releases/latest).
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

## Privacy

No account, no analytics, and no history kept after the queue starts. The download itself is Android's, so it behaves like any other download on the phone.

## Changelog

See [CHANGELOG.md](CHANGELOG.md).

## License

MIT, see [`LICENSE`](LICENSE).

---

<div dir="rtl">

## العربية

الصق اللينكات اللي عايز تنزّلها، شوف الطابور بأسماء الملفات الحقيقية، وبعدين ابعت الطابور كله لمدير التنزيل بتاع أندرويد بضغطة. الملفات بتنزل في فولدر Downloads العادي.

**المميزات**

- بينضّف كل لينك قبل ما يدخل الطابور: بيضيف `https://` لو كتبت `example.com/file.pdf`، بيشيل علامات الترقيم اللي بتيجي مع النسخ، وبيرفض أي حاجة مش عنوان ويب.
- بيوريك اسم الملف اللي هيتحفظ (من المسار، من غير query string، مع فك الترميز، وبحد 120 حرف مع الحفاظ على الامتداد) واسم الهوست.
- تشيل لينك واحد، أو تفضّي الطابور، قبل ما أي حاجة تبدأ.
- بيسلّم الطابور لمدير التنزيل بتاع أندرويد، فالتقدّم والإشعارات من النظام مش من خدمة بتاعتنا.
- مفيش حساب، ولا تحليلات، ولا سجل بيفضل بعد ما الطابور يبدأ.

**التثبيت:** نزّل `sluice-1.1.0.apk` (6.2 ميجا) من [آخر إصدار](https://github.com/mkprimestudio/sluice/releases/latest)، وافتحه على أندرويد 7.0 (API 24) أو أحدث.

**البناء من المصدر:** `gradle assembleDebug` (Gradle 8.7 + JDK 17). قواعد اللينكات في `Links.java` ومغطاة باختبارات.

**الترخيص:** MIT، انظر `LICENSE`.

</div>
