# ELit — English Literature

Offline-first Android learning & MCQ practice app for English Literature
(BCS and other competitive exams). Package: `com.mehedi.elit`.

## Developer

- **Developer:** Mehedi
- **GitHub:** [github.com/mehedieh](https://github.com/mehedieh)
- **Repository:** [github.com/mehedieh/elit](https://github.com/mehedieh/elit)

Matte monochromatic camera-hardware design: deep black background, charcoal
panels, thin borders, white-fill selected states. No glass, no gradients, no
colourful dashboard cards.

## What's inside

- **21 topics** — Old English → Postmodern, Shakespeare, Figures of Speech,
  Titles & Epithets, Important Facts. Each with English explanation,
  বাংলা ব্যাখ্যা (fresh Unicode Bangla), important facts, authors & works,
  exam notes, commonly-confused pairs, key terms, and source book PDF page
  references (printed page = PDF page − 1).
- **534 MCQs** parsed from the book's Previous Questions sections, each with
  4 options, the book's printed answer key, an explanation, difficulty, topic
  and source page.
- **205 flashcards**, **58 timeline entries**, **82 important facts**,
  **248 searchable source book pages** (PDF pp.2–249).
- **Quiz modes**: Practice (instant feedback + explanation), Examination
  (10/20/30/50 random questions, countdown timer, score + answer analysis),
  Topic-wise, Revision (retry wrong answers), Daily practice (deterministic
  set of 20 per day).
- **Statistics**: attempted / correct / accuracy, topic-wise performance,
  weak topics, practice history — stored locally in Room.
- **PDF Library**: read the bundled source book text with search, bookmarks and
  page notes; import your own PDFs via the system file picker and read them
  with the built-in `PdfRenderer` (page navigation, zoom, bookmarks, notes,
  reading progress).
- **Search** across topics, questions, flashcards and source book pages.
- **Bookmarks & personal notes**, **backup export/import** (JSON via the
  system file picker), language preference (English / বাংলা / both,
  Bangla-first), reading font size.
- **Fully offline.** No login, no account, no network permission. Bundled
  Hind Siliguri fonts render Bangla conjuncts and mixed English/Bangla text.

## PDF processing & verification system

The source book PDF (250 pages) was processed offline before building the app
(`tools/build_content.py`, `tools/content_data.py`, `tools/validate_content.py`):

1. English text was extracted per page (`pdftotext -layout`) and cleaned
   (running headers removed, mojibake tokens dropped).
2. The book's Bangla is legacy **Bijoy encoding** and extracts as mojibake,
   so no Bangla was copied from the PDF — every বাংলা ব্যাখ্যা was written
   fresh in Unicode Bangla, keeping English literary terms untranslated.
3. Previous Questions MCQs were parsed from the printed `Ans.` keys.
   Questions were **skipped, never repaired by guessing**, when they were
   duplicates (41), contained Bijoy mojibake (39), had missing/repeated
   option labels (9), had no answer marker (4), duplicate options (2),
   ambiguous answers (2), or a misplaced answer marker (2).
4. Every topic, fact, flashcard, timeline entry and MCQ keeps its original
   **PDF page reference** and a **verification status**, one of:
   *Verified from PDF · Internally consistent · Possible OCR error ·
   Conflicting information · Requires external verification ·
   Not enough source information.*
5. Book errors are **kept and flagged, not silently corrected**. Examples:
   the Fabian Society date printed as 1833 (PDF p.115, standard founding
   1884) is marked *Conflicting information*; "Venerable Bade" for Bede
   (PDF p.190) is noted; Selma Lagerlöf's Nobel year (1909, not printed)
   is marked *Requires external verification*. Nothing is claimed as
   externally verified unless it was actually checked.
6. Content ships as `app/src/main/assets/content.json` and is parsed on
   launch; Room stores only user data (bookmarks, notes, attempts,
   sessions, imported PDFs, flashcard state), DataStore stores preferences.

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

## Honest limitations

- The app code was written and validated statically (structure, references,
  content validation) but **not compiled locally** — the development machine
  has no Java/Android SDK. The first CI run is the first real compile;
  expect to fix small issues if any appear.
- The source book's Bangla passages cannot be shown as printed (legacy Bijoy
  encoding); the reader shows cleaned English text, and Bangla support comes
  from the freshly written explanations.
- "Highlighting" is implemented as page bookmarks + page notes (you can
  paste a passage into the note), not in-place text highlighting on the
  rendered PDF.
- MCQ answers are the book's printed keys, including any book errors;
  explanations cite the source page so you can check.
- Imported PDFs are referenced by their storage URI (persistable permission
  is requested); if the file is moved/deleted, the reader reports it instead
  of crashing. Scanned/image-only PDFs render as pages but have no
  extractable text — there is no OCR.
- External verification (Britannica, Poetry Foundation, etc.) is not built
  in; uncertain facts are labelled for manual checking.
