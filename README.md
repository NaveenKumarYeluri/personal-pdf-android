# Personal PDF Suite — Android Edition (Native Kotlin + Jetpack Compose)

A clean, private, touch-first native Android PDF application built with **Kotlin**, **Jetpack Compose (Material 3)**, **Android `PdfRenderer`**, and **Apache PDFBox-Android**, compiled via **GitHub Actions** and installed over **USB ADB (`adb install` + `adb logcat`)**.

## Features Implemented
- **View & Read**: High-DPI native `PdfRenderer` continuous scrolling with bounded LRU bitmap caching, pinch-to-zoom, horizontal pan when zoomed, double-tap zoom, interactive page scrubber slider, subtle reading progress bar, per-document last-page resume, distraction-free Fullscreen Reader mode (with tappable zoom reset badge), persisted Keep Screen On toggle, Light/Dark/System themes, Night Reading Paper Mode, 7 accent color presets (plus Reset Reading Preferences), live thumbnail drawer, document outline (with active chapter highlight) + renamable custom bookmarks, clickable PDF URI/page jump links + Document Links browser dialog (All/Web/Pages filter, jump, open, copy URI), recent documents management, and full-text search with clear button, IME Search action, expandable match snippet list, bounding-box highlights, and ligature healing.
- **Annotate & Markup**: Touch/stylus Freehand Pen, Highlighter, Eraser, Highlight/Underline/Strikethrough text markup, Sticky Notes with author & color tags, Geometric Shapes (Rectangle, Ellipse, Line, Arrow), Floating Text Boxes with font family/weight/alignment/color controls, overlay duplication, properties/z-order editor, and an annotations summary drawer tab with plain-text summary sharing.
- **Fill & Sign**: Signature Studio supporting **Draw** (with stroke Undo), **Type**, and **Upload with Adaptive Paper Background Removal** (off-main-thread sampled decoding), saved signature library, movable/resizable/rotatable Image Overlays, Predefined & Custom Stamps, Interactive AcroForm field editing, and Form/Annotation flattening.
- **Organize & Protect**: Visual Page Organizer (Reorder, Reverse, Odd/Even/Invert Selection, Rotate, Duplicate, Insert Blank A4, Extract, Delete), quick single-page actions (rotate 90°, insert blank after, duplicate page, delete page, copy page text), Split by range or every N pages (with live validation, output count preview, chunk presets, and hierarchical outline preservation), Merge multiple PDFs, Diagonal/Horizontal Watermarks (with text & angle presets), Page/Bates numbering (with format presets & live preview), Whiteout boxes, Permanent Redaction (page flattening), AES-256 PDF encryption/unlocking, and Save Unencrypted Copy export for unlocked password-protected PDFs.
- **Native Android Integration**: Adaptive vector launcher icon + Android 13+ monochrome themed icon + dark-safe Android 12+ splash screen, launcher quick shortcuts (Blank A4, Sample PDF), Storage Access Framework (`OpenDocument` / `CreateDocument`), `ACTION_VIEW` & `ACTION_SEND` PDF intent handling (with `ClipData` URI fallback), `FileProvider` sharing, single-page PNG export/share & all-page PNG ZIP export, clean `.txt` extraction/save/share, document text/link statistics, and async cancellable Android `PrintManager` printing.

## Cloud Build & USB ADB Debugging Workflow
1. Push changes to GitHub (`main`).
2. GitHub Actions (`.github/workflows/build-android.yml`) runs unit tests and compiles `app-debug.apk` signed consistently with `app/debug.keystore` using **AGP 9.5.3**, **Gradle 9.9.4**, **Kotlin 2.5.0**, **Compose BOM 2026.12.00**, and **Android API 37.1** (if migrating from an earlier CI build signed with an ephemeral runner key, uninstall once before installing, and future updates will install in-place without conflicts).
3. Download the `personal-pdf-suite-android-apk` artifact and install directly on a connected phone:
   ```cmd
   gh run download --name personal-pdf-suite-android-apk
   adb install -r app-debug.apk
   adb logcat -s AndroidRuntime:E
   ```
