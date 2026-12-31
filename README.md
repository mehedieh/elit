# ELit — English Literature

Your friendly English Literature teacher in your pocket — offline-first
Android learning & MCQ practice for BCS and other competitive exams.
Package: `com.mehedi.elit`.

## Developer

- **Developer:** Mehedi
- **GitHub:** [github.com/mehedieh](https://github.com/mehedieh)
- **Repository:** [github.com/mehedieh/elit](https://github.com/mehedieh/elit)

Matte monochromatic camera-hardware design: deep black background, charcoal
panels, thin borders, white-fill selected states. No glass, no gradients, no
colourful dashboard cards.

## What's inside

- **21 topics** — Old English → Postmodern, Shakespeare, Figures of Speech,
  Titles & Epithets, Important Facts. Each lesson teaches you directly:
  an English explanation, a বাংলা ব্যাখ্যা, the important facts, authors &
  works, exam tips, commonly-confused pairs to watch out for, and key terms.
- **534 MCQs** from past exams, each with 4 options, the correct answer, a
  friendly explanation, difficulty and topic.
- **205 flashcards**, **58 timeline entries** and **82 important facts** for
  quick revision, plus **248 searchable reading pages**.
- **Quiz modes**: Practice (instant feedback + explanation), Examination
  (10/20/30/50 random questions, countdown timer, score + answer analysis),
  Topic-wise, Revision (retry wrong answers), Daily practice (deterministic
  set of 20 per day).
- **Statistics**: attempted / correct / accuracy, topic-wise performance,
  weak topics, practice history — stored locally in Room.
- **PDF Library**: read the bundled reading pages with search, bookmarks and
  page notes; import your own PDFs via the system file picker and read them
  with the built-in `PdfRenderer` (page navigation, zoom, bookmarks, notes,
  reading progress).
- **Search** across topics, questions, flashcards and reading pages.
- **Bookmarks & personal notes**, **backup export/import** (JSON via the
  system file picker), language preference (English / বাংলা / both,
  Bangla-first), reading font size.
- **Fully offline.** No login, no account, no network permission. Bundled
  Hind Siliguri fonts render Bangla conjuncts and mixed English/Bangla text.

## How your content is organized

Think of ELit as a course that walks beside you:

1. **Learn a topic.** Start with the short intro, then read the explanation
   in English, Bangla, or both — whichever helps it click. Remember-boxes,
   exam tips and "don't mix up" pairs point at exactly what examiners ask.
2. **Meet the writers.** Each topic lists its authors with their famous
   works, so names and titles stick together in your memory.
3. **Practise.** Answer past exam questions topic by topic, or take a timed
   examination. Every answer comes with a short, friendly explanation —
   right or wrong, you always learn the pairing to remember.
4. **Revise in minutes.** Flip flashcards, scan the timeline from 450 to
   today, and skim the important-facts list before your exam.
5. **Read and search.** The reading pages are there when you want the full
   text, and search finds any writer, work or term across the whole app.
6. **Make it yours.** Bookmark what you love, add your own notes, and watch
   your statistics show which topics are getting stronger.

A few dates in literary history are genuinely debated (for example, the
Fabian Society's founding year). Where that happens, ELit simply tells you
to double-check which year your exam expects — no fuss, just a friendly
heads-up.

Content ships as `app/src/main/assets/content.json` and is parsed on launch;
Room stores only your data (bookmarks, notes, attempts, sessions, imported
PDFs, flashcard state) and DataStore stores your preferences. The content
tools live in `tools/` (`build_content.py`, `content_data.py`,
`friendly_content.py`, `validate_content.py`) if you ever want to rebuild
or check the lessons.

## Build & install

Requirements: JDK 17, Android SDK (compileSdk/targetSdk 36, minSdk 29),
Gradle 8.14.3, Android Gradle Plugin 8.13.2, Kotlin 2.0.21,
Compose BOM 2024.09.00, Room 2.6.1 (KSP 2.0.21-1.0.28),
navigation-compose 2.8.5, DataStore 1.1.1.

```bash
gradle testDebugUnitTest   # unit tests
gradle assembleRelease     # app/build/outputs/apk/release/*.apk
```

There is no committed Gradle wrapper; CI installs Gradle 8.14.3 via
`gradle/actions/setup-gradle`. Locally, use a Gradle 8.14.3 install (or run
`gradle wrapper` once to generate the wrapper).

Release signing: if `ELIT_KEYSTORE` (plus `ELIT_KEYSTORE_PASSWORD`,
`ELIT_KEY_ALIAS`, `ELIT_KEY_PASSWORD`) environment variables are set, that
keystore signs the release APK. Otherwise the debug key is used so CI APKs
install directly. No signing material is committed.

GitHub Actions (`.github/workflows/android-build.yml`) runs on push to
`main`, manual dispatch, and `v*` tags: unit tests → release APK → uploaded
as the `ELit-apk` artifact; tags also publish a GitHub Release with the APK.

Install the APK on any Android 10+ (API 29+) phone. No internet needed.

## Good to know

- The app code was written and validated statically (structure, references,
  content validation) but **not compiled locally** — the development machine
  has no Java/Android SDK. The first CI run is the first real compile;
  expect to fix small issues if any appear.
- "Highlighting" is implemented as page bookmarks + page notes (you can
  paste a passage into the note), not in-place text highlighting on the
  rendered PDF.
- Imported PDFs are referenced by their storage URI (persistable permission
  is requested); if the file is moved/deleted, the reader reports it instead
  of crashing. Scanned/image-only PDFs render as pages but have no
  extractable text — there is no OCR.
