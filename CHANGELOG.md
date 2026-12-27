# Changelog

## v1.1.0 — 2026-12-27

- Rebuilt the UI in Jetpack Compose, in the MK Prime Studio family look (paper background, slate blue accent).
- One screen: add a link, see the queue with the file name and the host, remove anything before it starts.
- Links are cleaned before they reach the download manager — missing `https://` is added, trailing punctuation is dropped, and non-web schemes are refused.
- File names come from the URL path with the query string stripped, decoded, and capped at 120 characters while keeping the extension.
- 8 JVM tests on the link rules; Robolectric renders the queue and the empty screen for the screenshots below.

## v1.0.0 — 2026-12-19

- First release: paste links, queue them, download them into the Downloads folder with the system download manager.
