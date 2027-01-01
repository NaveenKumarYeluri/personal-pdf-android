# Personal PDF Suite (Android) — Feature Milestones

Reference sibling repository: `C:\Users\Naveen\Videos\personal-pdf-windows` (Python 3.13 + PySide6 + PyMuPDF, whose milestones are derived from [storytold/pdfcraft](https://github.com/storytold/pdfcraft)).

> **Workflow Rule (AI & contributors):** Pull new `feat(...)` tasks from the open **`MS-XXX`** items in this document. When completing an item:
> 1. Change `[ ]` to `[x]` and append the exact local commit hash (e.g. ``(`abc1234`)``).
> 2. Mirror the completed commit in [CHANGELOG.md](CHANGELOG.md).
> 3. Keep bug fixes, hardening items, and audited-area notes tracked in [CHANGELOG.md](CHANGELOG.md).

---

## Parity Baseline (Already Implemented on Android)

Do **not** re-implement these capabilities; they already exist in `personal-pdf-android`:
- **Viewing & Reading**: Continuous high-DPI `PdfRenderer` scrolling with bounded LRU bitmap cache, pinch-to-zoom & double-tap zoom, live zoom % pill, `TopAppBar` reading % subtitle, Fullscreen Reader (with Prev/Next & zoom reset), Keep Screen On, Light/Dark/System themes, 7 Accent Presets (WCAG-safe `AMBER` & dark `onError`), **Night / Inverted Reading Paper Mode** (matches Windows `MS-003`), per-document last-page resume with `"Start from 1"` snackbar action, responsive `ModalNavigationDrawer` (`Pages` thumbnails with First/Last, `Outline (N)` with active chapter highlight & live filter, `Notes (N)` with category filter & Clear P.N / Clear All, `Theme` tab).
- **Search & Navigation**: Full-text search (case-sensitive, whole-word, ligature healing, expandable match snippet list, bounding-box highlights, persisted search history chips), `PageJumpDialog` (slider, First/Mid/Last, `%`, keyboard `Go`, out-of-range error feedback), clickable PDF URI & page-jump links + `DocumentLinksDialog` (All/Web/Pages filter, copy URL, **Copy All URLs**).
- **Annotations & Markup**: Freehand Pen, Highlighter, Eraser, text Highlight/Underline/Strikethrough, Sticky Notes (author/color), Geometric Shapes (Rectangle/Ellipse/Line/Arrow), Floating Text Boxes (font/size/bold/italic/align/color), rotated stamp/signature hit-testing, overlay drag/resize/duplicate/lock/z-order/properties (with rotation presets), `SelectedOverlayBar` (Rotate ±90°, lock guards), undo/redo (with `TopAppBar` Redo button), Clear Current Page & guarded Clear All, plain-text annotations summary sharing.
- **Fill & Sign**: Signature Studio (`Draw` with Undo/Redo & hint, `Type` with clear & trimmed preview, `Upload` with adaptive paper removal, loading state & threshold presets), saved signature library, Image Overlays, built-in + persisted **Custom Stamp Library** (with quick presets), AcroForm filling (with filter, Reset, read-only labels/counts, skipped-field reporting), form/annotation flattening.
- **Organize, Security & Output**: Visual Page Organizer (reorder, move edge guards, reverse, Odd/Even/Invert/Select Rotated, Rotate 90°/180°, Reset Rotations, Duplicate, Insert Blank A4, blank count, Extract, Delete, Reset & unchanged-Apply guard), single-page quick actions (Rotate 90°, + Blank After, Duplicate, **Export PDF**, Copy Text, Delete), Split (ranges with First & Rest / Halves presets, every N with presets, outline preservation, numbered results with file sizes), Merge (duplicate URI dedup), Watermarks (presets, WinAnsi fallback), Page/Bates numbering (presets, live preview, WinAnsi fallback), Whiteout & permanent Redaction (single `PdfRenderer` reuse), AES-256 encryption, Save Unencrypted Copy export, Metadata editor (stats, reading time, Copy Info, Clear), single-page PNG export/share, all-page PNG ZIP export (single `PdfRenderer` reuse), `.txt` extraction/save/share, native Android printing (full doc, **Current Page**, **Print Page Range** dialog).
- **Android Integration**: Adaptive + monochrome launcher icons, Android 12+ splash screen, launcher shortcuts (`Blank A4`, `Sample PDF`), SAF (`OpenDocument`/`CreateDocument`), `ACTION_VIEW`/`ACTION_SEND`/`ACTION_SEND_MULTIPLE` intents, `FileProvider` sharing, Recent Documents (search filter, count, Copy Name, last-page indicator, guarded Clear).

## Out of Scope on Android (Desktop- or Cloud-Only)

- Cloud accounts, telemetry, analytics, online sync, or cloud e-signature servers
- Desktop-only **Headless CLI** (`python -m app.cli`) and **stdio MCP server** (`app/mcp_server.py`) from Windows `MS-030`..`MS-032`
- Desktop-only interactions (`middle-click close tab`, `Open Containing Folder`, raw filesystem path assumptions — Android uses SAF URIs and touch gestures)

---

## M1 — Navigation, Reading Modes & Quick Commands

- [x] **MS-001** **Quick Action / Command Palette Sheet** *(Windows `MS-001`)* (`ef216d5`) — `ui/components/ToolSheetsAndDialogs.kt`, `ui/PdfSuiteApp.kt`
  Mobile-friendly searchable bottom sheet / dialog to fuzzy-search and launch any tool, mode, dialog, or navigation action without hunting through tabs.
- [x] **MS-002** **Two-Up / Spread View Mode** *(Windows `MS-002`)* (`9738c8c`) — `ui/PdfSuiteViewModel.kt`, `ui/PdfSuiteApp.kt`
  Side-by-side two-page spread viewing (ideal for tablets, foldables, and landscape) with optional Cover Page offset toggle persisted in `SharedPreferences`.
- [x] **MS-003** **Logical PDF Page Labels Support** *(Windows `MS-004`)* (`a59e8a1`) — `pdf/PdfDocumentProcessor.kt`, `ui/PdfSuiteApp.kt`, `ui/components/ToolSheetsAndDialogs.kt`
  Parse `PDPageLabels` (e.g., `i, ii, 1, 2, A-1`) and display logical labels alongside physical page numbers in `TopAppBar`, `FloatingPageZoomPill`, `PageJumpDialog`, and drawer `Pages` thumbnails.
- [x] **MS-004** **Page Fit Mode Persistence** *(Windows `MS-005`)* (`1485497`) — `ui/PdfSuiteViewModel.kt`, `ui/PdfSuiteApp.kt`
  One-tap `Fit Width`, `Fit Page`, and `Actual Size (100%)` modes persisted in `SharedPreferences` and synced across orientation changes.
- [x] **MS-005** **Reload from Source URI** *(Windows reload-from-disk)* (`7017e28`) — `ui/PdfSuiteViewModel.kt`, `ui/PdfSuiteApp.kt`
  Re-read the active `sourceUri` from SAF storage (prompting if unsaved changes exist) and restore clamped page position.

## M2 — Layers, Attachments, Optimization & Safe Saving

- [x] **MS-006** **Layers (Optional Content / OCG) Drawer Tab** *(Windows `MS-006`)* (`0894ae1`) — `pdf/PdfDocumentProcessor.kt`, `ui/PdfSuiteApp.kt`
  List PDF Optional Content Groups (`PDOptionalContentProperties`), toggle visibility on/off, write updated temp copy, and re-render via `PdfRenderer`.
- [x] **MS-007** **Embedded File Attachments Manager** *(Windows `MS-007`)* (`f35c8f8`) — `pdf/PdfDocumentProcessor.kt`, `ui/components/ToolSheetsAndDialogs.kt`, `ui/PdfSuiteApp.kt`
  Inspect `EmbeddedFiles` name tree inside a PDF, extract/save via SAF `CreateDocument`, attach new files via SAF `OpenDocument`, and delete attachments.
- [x] **MS-008** **Sanitize Document Dialog** *(Windows `MS-008`)* (`05c3026`) — `pdf/PdfDocumentProcessor.kt`, `ui/components/ToolSheetsAndDialogs.kt`, `ui/PdfSuiteApp.kt`
  Selectively strip document metadata, JavaScript/open actions, embedded attachments, and optional annotations with a clean rewrite.
- [x] **MS-009** **Incremental Save Mode** *(Windows `MS-009`)* (`2d0527b`) — `pdf/PdfDocumentProcessor.kt`, `ui/PdfSuiteViewModel.kt`
  Support `PDDocument.saveIncremental()` where safe so original raw bytes remain untouched, falling back cleanly to full rewrite when structural edits require it.
- [x] **MS-010** **Optimize / Compress PDF Dialog** *(Windows `MS-010`)* (`f0442a4`) — `pdf/PdfDocumentProcessor.kt`, `ui/components/ToolSheetsAndDialogs.kt`, `ui/PdfSuiteApp.kt`
  Downsample oversized embedded raster images to configurable target DPI/JPEG quality and display before/after byte size preview before saving via SAF.

## M3 — Review, Threaded Comments, Outlines & Appearance Streams

- [x] **MS-011** **Threaded Comment Replies** *(Windows `MS-011`)* (`b4587c8`) — `model/PdfModels.kt`, `ui/components/ToolSheetsAndDialogs.kt`, `ui/PdfSuiteApp.kt`
  Add reply threads (`author`, `timestamp`, `text`) to `StickyNoteItem`, displayed nested inside `StickyNoteDialog` and the drawer **Notes** tab.
- [x] **MS-012** **Annotation Review Status & Author/Status Filter** *(Windows `MS-012`)* (`e7ba286`) — `model/PdfModels.kt`, `ui/PdfSuiteApp.kt`
  Assign review states (`None`, `Accepted`, `Rejected`, `Cancelled`, `Completed`) to annotations and extend the drawer **Notes** tab filter beyond type chips (type filter already landed in `20e58fc`).
- [x] **MS-013** **Explicit Annotation Appearance Streams (`/AP`)** *(Windows `MS-013`)* (`51fdbad`) — `pdf/PdfDocumentProcessor.kt`
  Write explicit `/AP` appearance streams for exported sticky notes/annotations so they render faithfully in Acrobat, Chrome, and Apple Preview.
- [x] **MS-014** **Full Bookmark / Outline Tree Editor** *(Windows `MS-014`)* (`93627f4`) — `pdf/PdfOutlineHelper.kt`, `pdf/PdfDocumentProcessor.kt`, `ui/PdfSuiteApp.kt`
  Create nested child bookmarks, indent/outdent hierarchy, reorder items, and edit target page numbers.

## M4 — Page Geometry, Mirror & Print Production

- [x] **MS-015** **Crop Pages Tool** *(Windows `MS-015`)* (`c10f374`) — `pdf/PdfDocumentProcessor.kt`, `ui/components/ToolSheetsAndDialogs.kt`, `ui/components/PdfPageCanvas.kt`
  Interactive crop marquee and numeric margin inputs with Apply to Current / Range / All and Reset CropBox.
- [x] **MS-016** **Page Boxes Inspector & Editor** *(Windows `MS-016`)* (`0532d08`) — `pdf/PdfDocumentProcessor.kt`, `ui/components/ToolSheetsAndDialogs.kt`
  Inspect and edit `MediaBox`, `CropBox`, `BleedBox`, `TrimBox`, and `ArtBox` dimensions per page or range.
- [x] **MS-017** **Resize / Scale Pages** *(Windows `MS-017`)* (`b20bd16`) — `pdf/PdfDocumentProcessor.kt`, `ui/components/ToolSheetsAndDialogs.kt`
  Normalize mixed-size PDFs to standard sizes (A4, Letter, Legal, custom pt/mm/in) with aspect-fit scaling.
- [x] **MS-018** **Booklet & N-Up Imposition** *(Windows `MS-018`)* (`d3554da`) — `pdf/PdfDocumentProcessor.kt`, `ui/components/ToolSheetsAndDialogs.kt`
  Support 2-up, 4-up, and folded booklet imposition when exporting or printing PDFs.
- [x] **MS-019** **Page Mirror / Flip Support** *(Android backlog)* (`99d6378`) — `model/PdfModels.kt`, `ui/components/OrganizerDialog.kt`, `pdf/PdfDocumentProcessor.kt`
  Optional horizontal/vertical flip preview and PDF content transform alongside existing rotation controls.

## M5 — Interactive Form Authoring & Data Exchange

- [x] **MS-020** **Form Data Import / Export (JSON / FDF / XFDF)** *(Windows `MS-019`)* (`9eca353`) — `pdf/PdfDocumentProcessor.kt`, `ui/components/ToolSheetsAndDialogs.kt`, `ui/PdfSuiteViewModel.kt`
  Export AcroForm values to JSON/FDF/XFDF via SAF and import them back into matching fields.
- [x] **MS-021** **Form Field Properties Inspector** *(Windows `MS-020`)* (`2b7df1d`) — `pdf/PdfDocumentProcessor.kt`, `ui/components/ToolSheetsAndDialogs.kt`
  Inspect and edit field name, tooltip, default value, required/read-only flags, max length, and combo/list options.
- [x] **MS-022** **Interactive Form Authoring** *(Windows `MS-021`)* (`3d3d377`) — `pdf/PdfDocumentProcessor.kt`, `ui/components/PdfPageCanvas.kt`, `ui/components/ToolSheetsAndDialogs.kt`
  Place new text fields, checkboxes, radio groups, dropdowns, and signature fields directly on pages.
- [x] **MS-023** **Reset Form & Required-Field Validation** *(Windows `MS-022`)* (`1559653`) — `model/PdfModels.kt`, `ui/components/ToolSheetsAndDialogs.kt`
  One-click reset of AcroForm fields to their PDF defaults and visual highlight for empty required fields.

## M6 — Deep Security, Redaction, Find & Replace & Digital Signatures

- [x] **MS-024** **Search-and-Redact (Pattern Finder)** *(Windows `MS-023`)* (`be09575`) — `pdf/PdfTextExtractor.kt`, `ui/components/ToolSheetsAndDialogs.kt`, `ui/PdfSuiteViewModel.kt`
  Find all text/regex hits (e.g., emails, phone numbers, SSNs, custom regex) across pages, preview hits, mark redactions, and burn permanently.
- [x] **MS-025** **Find & Replace Text** *(Windows baseline `Ctrl+H`)* (`20e9a1e`) — `pdf/PdfDocumentProcessor.kt`, `ui/components/ToolSheetsAndDialogs.kt`
  Android adaptation for replacing matched words/phrases (via overlay whiteout+text placement or PDFBox content-stream edit where supported; note font subset limits).
- [x] **MS-026** **Digital Signature Inspector & Verification** *(Windows `MS-024`)* (`074c895`) — `pdf/PdfDocumentProcessor.kt`, `ui/components/ToolSheetsAndDialogs.kt`
  Detect `/Sig` fields, display signer subject, timestamp, byte-range coverage, and modification status since signing.
- [x] **MS-027** **Local PKCS#12 (`.pfx`) Digital Signing** *(Windows `MS-025`)* (`23a5e5f`) — `pdf/PdfDigitalSigner.kt`, `ui/components/ToolSheetsAndDialogs.kt`
  Sign PDFs offline using a user-supplied `.pfx`/`.p12` certificate via SAF using bundled BouncyCastle 1.87 + PDFBox `addSignature` / `saveIncremental`.
- [x] **MS-028** **Security & Permissions Inspector** *(Windows `MS-026`)* (`7e9ca84`) — `pdf/PdfDocumentProcessor.kt`, `ui/components/ToolSheetsAndDialogs.kt`
  Display encryption scheme, key length, owner/user protection state, and permission flags (complementing existing **Save Unencrypted Copy** export).

## M7 — Compare, Local OCR & Calibrated Measurements

- [x] **MS-029** **Compare Two PDFs Dialog** *(Windows `MS-027`)* (`84e153c`) — `pdf/PdfDocumentProcessor.kt`, `ui/components/ToolSheetsAndDialogs.kt`
  Pick a second PDF via SAF, compute text diffs and rasterized page-pair diffs, and show summary counts with jump-to-change navigation.
- [ ] **MS-030** **Local Offline OCR** *(Windows `MS-028`)* — `pdf/PdfDocumentProcessor.kt`, `ui/components/ToolSheetsAndDialogs.kt`
  Detect scanned/image-only pages and run opt-in offline OCR (e.g., bundled Tesseract / on-device model, zero network upload) to embed a searchable invisible text layer.
- [x] **MS-031** **Calibrated 2D Measurement Tools & CSV Export** *(Windows `MS-029`)* (`29ae826`) — `model/PdfModels.kt`, `ui/components/ToolSheetsAndDialogs.kt`
  Distance, perimeter, and area overlays with user-calibrated scale ratio (e.g., `1 in = 10 ft`) and CSV export via SAF.

## M8 — Android Mobile UX, Caching & Backup

- [x] **MS-032** **Persisted Cover Thumbnail Caching** *(Android backlog)* (`07179cd`) — `pdf/PdfRenderManager.kt`, `ui/PdfSuiteApp.kt`
  Cache small cover thumbnails in `filesDir` for instant Recent Documents card previews on the home screen.
- [x] **MS-033** **Home Recents Overflow Menu** *(Android backlog)* (`499a041`) — `ui/PdfSuiteApp.kt`
  Per-card menu on Recent Documents (`Open`, `Copy Name`, `Copy URI`, `Remove`).
- [x] **MS-034** **Backup / Export & Restore App Settings** *(Android backlog)* (`7781eca`) — `ui/PdfSuiteViewModel.kt`, `ui/PdfSuiteApp.kt`
  Export/import preferences, custom stamp labels, and search history as a local JSON file via SAF.
- [x] **MS-035** **Undo / Redo Action Label Feedback** *(Android backlog)* (`3a7885e`) — `model/PdfModels.kt`, `ui/PdfSuiteViewModel.kt`
  Include a brief label in snackbar feedback describing which annotation was undone or redone.
- [ ] **MS-036** **In-Place Vector Text Editing & Word-Flow Mode** *(Windows signature feature — long-term)* — `pdf/PdfDocumentProcessor.kt`, `ui/components/PdfPageCanvas.kt`
  Evaluate block-level text editing and continuous document authoring on Android; note that Windows relies on PyMuPDF `Story`/`insert_htmlbox` while Android uses PDFBox-Android (requires separate design for font metrics, subsetting, and mobile ergonomics).
- [x] **MS-037** **Header & Footer Generator Dialog** *(Android companion)* (`bcb8529`) — `model/PdfModels.kt`, `pdf/PdfDocumentProcessor.kt`, `ui/components/ToolSheetsAndDialogs.kt`
  Add Left/Center/Right header & footer text with `{page}`, `{total}`, `{date}`, and `{title}` placeholders across all pages.
- [x] **MS-038** **Reset Reading Position on Recents** *(Android companion)* (`f46a658`) — `ui/PdfSuiteViewModel.kt`, `ui/PdfSuiteApp.kt`
  Add **Reset to Page 1** inside Home Recent Documents card overflow menus when a saved resume page exists.
- [x] **MS-039** **Contact Sheet (`3×4`) PDF Export** *(Android companion)* (`e54270a`) — `pdf/PdfDocumentProcessor.kt`, `ui/PdfSuiteViewModel.kt`, `ui/PdfSuiteApp.kt`
  Export labeled `3×4` page thumbnail grid sheets as a printable overview PDF via SAF.
- [x] **MS-040** **Copy Annotations Summary** *(Android companion)* (`8b78d63`) — `ui/PdfSuiteApp.kt`
  One-tap **Copy Summary** icon button inside the drawer **Notes** tab header beside Share.
- [x] **MS-041** **Zoom Presets Dialog (`60%–300%`)** *(Android companion)* (`c133ea7`) — `ui/components/ToolSheetsAndDialogs.kt`, `ui/PdfSuiteApp.kt`
  Slider and one-tap preset chips (`60%`, `75%`, `100%`, `125%`, `150%`, `200%`, `300%`) accessible from overflow menu and Quick Commands.
- [x] **MS-042** **Batch Delete Pages by Range** *(Android companion)* (`cbb0265`) — `ui/PdfSuiteViewModel.kt`, `ui/components/ToolSheetsAndDialogs.kt`, `ui/PdfSuiteApp.kt`
  Delete multiple pages at once via range syntax (`2-4, 7`) with live remaining count validation and bookmark remapping.
- [x] **MS-043** **Extract Odd & Extract Even Quick Exports** *(Android companion)* (`63d684f`) — `ui/PdfSuiteViewModel.kt`, `ui/components/ToolSheetsAndDialogs.kt`, `ui/PdfSuiteApp.kt`
  One-tap exports extracting only odd or only even (1-based) pages into a new PDF via SAF.
- [x] **MS-044** **Extract Text Line Count & Reading Time** *(Android companion)* (`ec5d7fd`) — `ui/components/ToolSheetsAndDialogs.kt`
  Display line count and estimated reading time alongside word and character counts inside `ExtractTextDialog`.
- [x] **MS-045** **Rotate Multiple Pages (All / Odd / Even) Dialog** *(Android companion)* (`abe8f46`) — `ui/PdfSuiteViewModel.kt`, `ui/components/ToolSheetsAndDialogs.kt`, `ui/PdfSuiteApp.kt`
  Batch-rotate All, Odd, or Even pages by a chosen angle directly from the Tools sheet or Quick Commands.
- [x] **MS-046** **Reverse Page Order Action** *(Android companion)* (`c3fe81e`) — `ui/PdfSuiteViewModel.kt`, `ui/components/ToolSheetsAndDialogs.kt`, `ui/PdfSuiteApp.kt`
  One-tap action reversing the page order of multi-page documents and jumping to page 1.
- [x] **MS-047** **Export Grayscale PDF** *(Android companion)* (`a720727`) — `pdf/PdfDocumentProcessor.kt`, `ui/PdfSuiteViewModel.kt`, `ui/components/ToolSheetsAndDialogs.kt`, `ui/PdfSuiteApp.kt`
  Render pages through a zero-saturation `ColorMatrix` and export a B&W JPEG-backed PDF via SAF for ink-saving printing.
- [x] **MS-048** **Model Unit Tests (Measurements, Labels, Delta, Replies)** *(Android companion)* (`35c8782`) — `app/src/test/java/com/personal/pdfsuite/DocumentAnnotationStateTest.kt`
  Cover `PageInfo.displayLabel()`, `describeDeltaFrom()`, `computeShapeMeasurements()`, `HeaderFooterConfig`/`SanitizeOptions` flags, and `formatSummaryReport()` review status/replies.
- [x] **MS-049** **Copy File Info Overflow Action** *(Android companion)* (`2fe29f6`) — `ui/PdfSuiteApp.kt`
  Copy active filename, page count/current page, formatted file size, encryption status, and URI to the clipboard from the `TopAppBar` overflow menu.
- [x] **MS-050** **Copy Table of Contents Action** *(Android companion)* (`ed61eca`) — `ui/PdfSuiteApp.kt`
  Add a **Copy** button in the drawer **Outline** header exporting the combined PDF outline and custom bookmarks as indented plain text.
- [x] **MS-051** **Page Background Tint Dialog (`PREPEND` Stream)** *(Android companion)* (`03df5fd`) — `pdf/PdfDocumentProcessor.kt`, `ui/PdfSuiteViewModel.kt`, `ui/components/ToolSheetsAndDialogs.kt`, `ui/PdfSuiteApp.kt`
  Prepend a tinted background fill (e.g., Cream, Gray, Mint, White) beneath every page's content stream.
- [x] **MS-052** **Date-Stamped Quick Presets in Custom Stamp Dialog** *(Android companion)* (`51ff0f6`) — `ui/components/ToolSheetsAndDialogs.kt`
  Add one-tap date chips (`Today`, `APPROVED + Date`, `RECEIVED + Date`, `PAID + Date`) inside `CustomStampDialog`.
- [x] **MS-053** **Detect & Remove Blank Pages** *(Android companion)* (`eb4d330`) — `pdf/PdfDocumentProcessor.kt`, `ui/PdfSuiteViewModel.kt`, `ui/PdfSuiteApp.kt`
  Scan pages with empty text and low-resolution non-white pixel ratio (< 0.25%), remove detected blanks safely (keeping at least 1 page), and remap bookmarks.
- [x] **MS-054** **Export Text as Markdown (`.md`)** *(Android companion)* (`e282b74`) — `ui/PdfSuiteViewModel.kt`, `ui/components/ToolSheetsAndDialogs.kt`, `ui/PdfSuiteApp.kt`
  Export extracted document text as structured Markdown (`# title`, `## Page N`) via SAF `CreateDocument` (`text/markdown`) from `ExtractTextDialog`.
- [x] **MS-055** **Insert Blank Page at Start / End** *(Android companion)* (`02ae1a4`) — `ui/PdfSuiteViewModel.kt`, `ui/PdfSuiteApp.kt`
  Quick Command actions to prepend a blank A4 cover page or append a blank A4 page at the end.
- [x] **MS-056** **Document Statistics Dialog** *(Android companion)* (`86005d8`) — `ui/components/ToolSheetsAndDialogs.kt`, `ui/PdfSuiteApp.kt`
  Compact dialog showing file name, pages, page sizes summary, file size, words/chars, reading time, links, outline/bookmarks, forms, pending annotations, and encryption status with **Copy**.
- [x] **MS-057** **Organizer Portrait & Landscape Selection Chips** *(Android companion)* (`9538c09`) — `ui/components/OrganizerDialog.kt`, `ui/PdfSuiteApp.kt`
  Select Portrait or Landscape pages in one tap inside `OrganizerDialog`, accounting for pending rotation deltas.
- [x] **MS-058** **Password Strength Meter in Protect PDF Dialog** *(Android companion)* (`704c20d`) — `ui/components/ToolSheetsAndDialogs.kt`
  Live `Weak` / `Fair` / `Strong` / `Very Strong` progress bar and label in `ProtectPdfDialog`.
- [x] **MS-059** **Export Page Range as PDF Dialog** *(Android companion)* (`42a5dfd`) — `ui/PdfSuiteViewModel.kt`, `ui/components/ToolSheetsAndDialogs.kt`, `ui/PdfSuiteApp.kt`
  Extract arbitrary 1-based page ranges (`1-3, 5`) into a single new PDF via SAF with live count validation and IME **Done** submit.
- [x] **MS-060** **Top-10 Word Frequency Chips in ExtractTextDialog** *(Android companion)* (`b3a39cf`) — `ui/components/ToolSheetsAndDialogs.kt`
  Toggleable stopword-filtered Top-10 frequent word chip row inside `ExtractTextDialog`.
- [x] **MS-061** **Current-Page Filter Chip in Notes Drawer** *(Android companion)* (`9f73a17`) — `ui/PdfSuiteApp.kt`
  One-tap **`P.N Only`** filter chip in the drawer **Notes** tab to focus on annotations on the current page.
- [x] **MS-062** **NBSP, Snippet Collapse & Regex Search Unit Tests** *(Android companion)* (`4648077`) — `app/src/test/java/com/personal/pdfsuite/LigatureHealerTest.kt`, `PdfTextSearchTest.kt`
  Cover NBSP/ellipsis normalization in `LigatureHealer`, whitespace/NBSP collapsing in search snippets, and email regex hits in `PdfTextSearch.searchRegexPages()`.
- [x] **MS-063** **Move Current Page Earlier / Later Actions** *(Android companion)* (`c6154ca`) — `ui/PdfSuiteViewModel.kt`, `ui/PdfSuiteApp.kt`
  Quick Command actions swapping the current page one slot earlier or later without opening the full Organizer.
- [x] **MS-064** **Insert Blank Page Before Current** *(Android companion)* (`b6f98b3`) — `ui/PdfSuiteViewModel.kt`, `ui/PdfSuiteApp.kt`
  Quick Command inserting a blank A4 page immediately before the active page and jumping to it.
- [x] **MS-065** **Jump to First / Last Bookmark Quick Commands** *(Android companion)* (`2f6ecf3`) — `ui/PdfSuiteApp.kt`
  Quick navigation actions jumping to the earliest or latest outline/custom bookmark page (with updated palette `remember` keys).
- [x] **MS-066** **Copy Links as Markdown (`Copy MD`)** *(Android companion)* (`b5c034d`) — `ui/components/ToolSheetsAndDialogs.kt`
  Export distinct external URLs inside `DocumentLinksDialog` as Markdown bullet links (`- [Page N](url)`).
- [x] **MS-067** **Permission Presets in Protect PDF Dialog** *(Android companion)* (`0422f55`) — `ui/components/ToolSheetsAndDialogs.kt`
  One-tap `View Only`, `Print Only`, and `Full Access` chips inside `ProtectPdfDialog`.
- [x] **MS-068** **Current-Page Words & Remaining Reading Time** *(Android companion)* (`8eb7eea`) — `ui/components/ToolSheetsAndDialogs.kt`, `ui/PdfSuiteApp.kt`
  Display current page word count, remaining pages, and estimated remaining reading time inside `DocumentStatsDialog`.
- [x] **MS-069** **Copy Diff Report in Compare PDFs Dialog** *(Android companion)* (`6446d0a`) — `ui/components/ToolSheetsAndDialogs.kt`
  One-tap **Copy Report** button copying summary counts and changed/added/removed page entries to the clipboard.
- [x] **MS-070** **Copy Values Chip in FormFillerDialog** *(Android companion)* (`ed22c9d`) — `ui/components/ToolSheetsAndDialogs.kt`
  One-tap **Copy Values** chip copying `Field: Value` pairs from `FormFillerDialog` to the clipboard.
- [x] **MS-071** **Use Filename Button in MetadataDialog** *(Android companion)* (`3928123`) — `ui/components/ToolSheetsAndDialogs.kt`, `ui/PdfSuiteApp.kt`
  One-tap **Use Filename** action populating the PDF Title field from the sanitized filename without `.pdf`.
- [x] **MS-072** **Filename Trim & Duplicate-Page Remap Unit Tests** *(Android companion)* (`4749441`) — `app/src/test/java/com/personal/pdfsuite/PdfFileNamesTest.kt`, `PdfOutlineHelperTest.kt`
  Cover trailing whitespace trimming in `stripPdfExtension()` and first-occurrence preservation in `remapForOperations()` for duplicated pages.
- [x] **MS-073** **Delete All Saved Signatures with Confirm** *(Android companion)* (`82e0d3f`) — `ui/PdfSuiteViewModel.kt`, `ui/components/SignatureStudioDialog.kt`, `ui/PdfSuiteApp.kt`
  Bulk-clear button and confirmation dialog inside the Signature Studio **Saved** tab when 2+ signatures exist.
- [x] **MS-074** **Copy Search Hits Chip (`Copy Hits`)** *(Android companion)* (`3e47ffe`) — `ui/PdfSuiteApp.kt`
  One-tap chip inside `SearchTopPanel` copying all matching `P.N: snippet` entries to the clipboard.
- [x] **MS-075** **Rotate Current Page ±90° / 180° Quick Commands** *(Android companion)* (`6e1e5e8`) — `ui/PdfSuiteApp.kt`
  Expose single-page CW, CCW, and 180° rotation actions directly inside the searchable Quick Commands palette.
- [x] **MS-076** **Duplicate & Export Current Page Quick Commands** *(Android companion)* (`f2a7a4c`) — `ui/PdfSuiteApp.kt`
  Expose `duplicateCurrentPage()` and `exportCurrentPageAsPdf()` inside Quick Commands for fast single-page actions.
- [x] **MS-077** **Reset Stamp Rotation (`0°`) Chip** *(Android companion)* (`c3d4f8e`) — `ui/PdfSuiteViewModel.kt`, `ui/PdfSuiteApp.kt`
  One-tap **`0°`** chip inside `SelectedOverlayBar` when a selected stamp or signature is rotated.
- [x] **MS-078** **Copy Diagnostics in About Dialog** *(Android companion)* (`22c01ed`) — `ui/components/ToolSheetsAndDialogs.kt`
  Copy app version, Android release/API level, and device manufacturer/model to the clipboard for troubleshooting.
- [x] **MS-079** **Resume Latest PDF Hero Button** *(Android companion)* (`eeb65c1`) — `ui/PdfSuiteApp.kt`
  One-tap **`Resume: <filename> • p. N`** button directly inside the `HomeWelcomeView` hero card when recent documents exist.
- [x] **MS-080** **`toWinAnsiSingleLine()` Helper in LigatureHealer** *(Android companion)* (`f5d3dc1`) — `pdf/LigatureHealer.kt`
  Single-line WinAnsi sanitizer stripping `\r`, `\n`, and `\t` and collapsing repeated spaces for PDFBox text measurement and drawing.
- [x] **MS-081** **Copy Annotation to Next Page (`Next Page`) Chip** *(Android companion)* (`374c710`) — `ui/PdfSuiteViewModel.kt`, `ui/PdfSuiteApp.kt`
  One-tap chip inside `SelectedOverlayBar` cloning the selected overlay onto the next page (undoable) and jumping there.
- [x] **MS-082** **`toWinAnsiSingleLine` & `DocumentTextStats` Unit Tests** *(Android companion)* (`e254ffe`) — `app/src/test/java/com/personal/pdfsuite/LigatureHealerTest.kt`, `DocumentAnnotationStateTest.kt`
  Verify newline/tab stripping and space collapsing in `toWinAnsiSingleLine()` plus blank and 400-word reading time estimates in `DocumentTextStats`.
- [x] **MS-083** **Copy File List in SplitResultsDialog** *(Android companion)* (`88f9d25`) — `ui/components/ToolSheetsAndDialogs.kt`
  One-tap **Copy List** button copying generated split filenames and formatted sizes to the clipboard.
- [x] **MS-084** **Reverse Queued Files in MergeDialog** *(Android companion)* (`b2c3d4d`) — `ui/components/ToolSheetsAndDialogs.kt`
  One-tap **Reverse** button flipping the queued merge order when 2+ files are added.
- [x] **MS-085** **Quick Font Size Presets in FloatingTextDialog** *(Android companion)* (`780c029`) — `ui/components/ToolSheetsAndDialogs.kt`
  One-tap `12`, `16`, `20`, `24`, and `36 pt` chips inside `FloatingTextDialog` matching `OverlayPropertiesDialog`.
- [x] **MS-086** **Comment Character Count in StickyNoteDialog** *(Android companion)* (`37e6045`) — `ui/components/ToolSheetsAndDialogs.kt`
  Live `"N chars"` supporting text under the sticky note comment field when non-empty.
- [x] **MS-087** **Mid Page Jump Button in Drawer Pages Tab** *(Android companion)* (`e93aaac`) — `ui/PdfSuiteApp.kt`
  Show **`Mid (M)`** beside **`First (1)`** / **`Last (N)`** in the drawer **Pages** tab when a PDF has more than 6 pages.
- [x] **MS-088** **Locked Annotation Count in Notes Header** *(Android companion)* (`9bd914d`) — `ui/PdfSuiteApp.kt`
  Show `"• N locked"` inside the drawer **Notes** tab header whenever any annotations are locked.
- [x] **MS-089** **Quick Commands Row in Drawer Menu** *(Android companion)* (`bccd6f8`) — `ui/PdfSuiteApp.kt`
  One-tap **Quick Commands** menu entry inside the drawer **Theme/Menu** tab when a document is open.
- [x] **MS-090** **Portrait / Landscape Summary in DocumentStatsDialog** *(Android companion)* (`b2e12da`) — `ui/components/ToolSheetsAndDialogs.kt`, `ui/PdfSuiteApp.kt`
  Display orientation breakdown (`Portrait`, `Landscape`, or both counts) inside `DocumentStatsDialog`.
- [x] **MS-091** **`DocumentMetadata.formatSummary()` Helper** *(Android companion)* (`9825442`) — `model/PdfModels.kt`
  Reusable metadata summary formatter covering title, author, subject, keywords, pages, size, encryption, and text/link stats.
- [x] **MS-092** **`DocumentMetadata.formatSummary` & `ToolMode` Unit Tests** *(Android companion)* (`5bd0083`) — `app/src/test/java/com/personal/pdfsuite/DocumentAnnotationStateTest.kt`
  Verify metadata summary formatting and `ToolMode.isDragDrawing` / `ToolMode.isTextMarkup` classification flags.
- [x] **MS-093** **Copy Security Info Button** *(Android companion)* (`ab9c523`) — `ui/components/ToolSheetsAndDialogs.kt`
  One-tap **Copy** button inside `SecurityInfoDialog` copying `security.formatSummary()` to the clipboard.
- [x] **MS-094** **Copy Page Boxes Button** *(Android companion)* (`16fe882`) — `ui/components/ToolSheetsAndDialogs.kt`
  One-tap **Copy** button inside `PageBoxesDialog` copying all box dimensions in `pt`/`mm` and origins.
- [x] **MS-095** **Copy Digital Signatures Button** *(Android companion)* (`7d15365`) — `ui/components/ToolSheetsAndDialogs.kt`
  One-tap **Copy** button inside `DigitalSignaturesDialog` copying signer, field, date, reason, location, and ByteRange details.
- [x] **MS-096** **Matching Count in CommandPaletteDialog** *(Android companion)* (`342d278`) — `ui/components/ToolSheetsAndDialogs.kt`
  Show live total and filtered counts (`Quick Commands (N)` / `(M/N)`) in the dialog title.
- [x] **MS-097** **Metric (`mm`) Dimensions in ResizePagesDialog** *(Android companion)* (`c359bc0`) — `ui/components/ToolSheetsAndDialogs.kt`
  Display exact millimeter dimensions (`W×H mm`) beside every page size preset in `ResizePagesDialog`.
- [x] **MS-098** **Sanitize Presets (`Metadata Only` / `Safe Share` / `Strip All`)** *(Android companion)* (`9e93f24`) — `ui/components/ToolSheetsAndDialogs.kt`
  One-tap preset chips inside `SanitizeDocumentDialog` for common privacy cleanup profiles.
- [x] **MS-099** **`Odd` / `Even` Quick Chips in PrintPageRangeDialog** *(Android companion)* (`9c09052`) — `ui/components/ToolSheetsAndDialogs.kt`
  One-tap duplex-friendly **`Odd`** and **`Even`** page range chips inside `PrintPageRangeDialog`.
- [x] **MS-100** **Quick Stroke Thickness Presets in AnnotateBottomSheet** *(Android companion)* (`9a85e75`) — `ui/components/ToolSheetsAndDialogs.kt`
  One-tap thickness chips (`2`/`4`/`8`/`12 pt` for pen, `10`/`16`/`22`/`30 pt` for highlighter) below the thickness slider.
- [x] **MS-101** **`DocumentSecurityInfo.formatSummary()` Helper** *(Android companion)* (`06a3bc0`) — `model/PdfModels.kt`
  Reusable formatter reporting encryption state, key length, version, access level, and all 7 permission flags.
- [x] **MS-102** **`DocumentSecurityInfo.formatSummary` Unit Tests** *(Android companion)* (`e57e235`) — `app/src/test/java/com/personal/pdfsuite/DocumentAnnotationStateTest.kt`
  Verify encryption details, access level, and Allowed/Restricted permission flags in `DocumentSecurityInfo.formatSummary()`.
- [x] **MS-103** **Form Field `maxLength` Character Counter** *(Android companion)* (`ed2626a`) — `ui/components/ToolSheetsAndDialogs.kt`
  Display live `len/maxLength` counter inside `FormFillerDialog` supporting text when a text field defines a max length.
- [x] **MS-104** **Undo Action When Clearing Custom Bookmarks** *(Android companion)* (`0fb695e`) — `ui/PdfSuiteViewModel.kt`
  Provide an **Undo** snackbar action restoring cleared custom bookmarks sorted by page index.
- [x] **MS-105** **Undo Action When Removing a Custom Bookmark** *(Android companion)* (`36b1b99`) — `ui/PdfSuiteViewModel.kt`
  Provide an **Undo** snackbar action restoring an individually deleted custom bookmark.
- [x] **MS-106** **Night Paper Mode Toggle in Fullscreen Reader Badge** *(Android companion)* (`2a6259c`) — `ui/PdfSuiteApp.kt`
  Add a compact sun/moon icon inside the Fullscreen Reader pill to toggle dark low-glare reading paper without exiting fullscreen.
- [x] **MS-107** **Remove Blanks Chip in OrganizerDialog** *(Android companion)* (`54e1c2c`) — `ui/components/OrganizerDialog.kt`
  One-tap **`Remove Blanks (N)`** chip when blank A4 pages exist and at least one real page remains.
- [x] **MS-108** **`To Start` & `To End` Chips in OrganizerDialog** *(Android companion)* (`8604ec0`) — `ui/components/OrganizerDialog.kt`
  Jump selected pages straight to the beginning or end of the document inside the visual Organizer.
- [x] **MS-109** **`Rest & Last` Preset Chip in SplitDialog** *(Android companion)* (`03f01be`) — `ui/components/ToolSheetsAndDialogs.kt`
  One-tap preset splitting the last page separately from the rest when `totalPages >= 3`.
- [x] **MS-110** **`Clear Values` Chip in FormFillerDialog** *(Android companion)* (`c4c4b3a`) — `ui/components/ToolSheetsAndDialogs.kt`
  One-tap clearing of all editable text and checkbox form fields (complementing **Defaults**).
- [x] **MS-111** **`PageBoxMetrics.formatDimensions()` Helper** *(Android companion)* (`0cd38c9`, `ef5ea10`) — `model/PdfModels.kt`, `ui/components/ToolSheetsAndDialogs.kt`
  Reusable `pt`/`mm`/`in` dimension formatter used inside `PageBoxesDialog`.
- [x] **MS-112** **`PageBoxMetrics.formatDimensions` Unit Test** *(Android companion)* (`037c321`) — `app/src/test/java/com/personal/pdfsuite/DocumentAnnotationStateTest.kt`
  Verify A4 `pt` to `mm` and `in` formatting in `PageBoxMetrics.formatDimensions()`.
- [x] **MS-113** **Clear Button in Signature Studio Upload Tab** *(Android companion)* (`8144695`) — `ui/components/SignatureStudioDialog.kt`
  Clear the uploaded photo/scan and preview state cleanly without opening the picker again.
- [x] **MS-114** **`Fine` / `Medium` / `Bold` Stroke Presets in Draw Tab** *(Android companion)* (`07e9b30`) — `ui/components/SignatureStudioDialog.kt`
  One-tap stroke thickness preset chips (`4`, `7`, `11 px`) beneath the Signature Studio Draw slider.
- [x] **MS-115** **PNG File Size on Saved Signature Cards** *(Android companion)* (`bb6fc22`) — `ui/components/SignatureStudioDialog.kt`
  Display formatted PNG size beside `"Tap to place"` on every card inside the **Saved** tab.
- [x] **MS-116** **Copy Markdown TOC (`Copy MD`) Button** *(Android companion)* (`abe80f5`) — `ui/PdfSuiteApp.kt`
  Copy combined PDF outline and custom bookmarks as indented Markdown links via `PdfOutlineHelper.formatTocMarkdown()`.
- [x] **MS-117** **`Bookmarks` Filter Chip in Outline Drawer** *(Android companion)* (`e565efa`) — `ui/PdfSuiteApp.kt`
  Toggle between **All** and user **Bookmarks** inside the drawer **Outline** tab when both exist.
- [x] **MS-118** **Current-Page Hit Count Badge in SearchTopPanel** *(Android companion)* (`b19a29d`) — `ui/PdfSuiteApp.kt`
  Show `"X on p. N"` right inside the search panel when matches appear on the active page.
- [x] **MS-119** **Logical PDF Page Labels in Notes Drawer** *(Android companion)* (`897b809`) — `ui/PdfSuiteApp.kt`
  Display logical page labels (e.g., `Page ii (2)`) in drawer **Notes** item subtitles.
- [x] **MS-120** **Live Stroke Count in Signature Studio Draw Tab** *(Android companion)* (`4505886`) — `ui/components/SignatureStudioDialog.kt`
  Show live stroke count in the Draw tab instruction header while signing.
- [x] **MS-121** **`PdfOutlineHelper.formatTocMarkdown()` Helper** *(Android companion)* (`2f211a0`) — `pdf/PdfOutlineHelper.kt`
  Indented Markdown TOC formatter linking `#page-N` for each outline/bookmark node.
- [x] **MS-122** **`formatTocMarkdown` Unit Test** *(Android companion)* (`4815c76`) — `app/src/test/java/com/personal/pdfsuite/PdfOutlineHelperTest.kt`
  Verify nesting indentation and `#page-N` link formatting in `PdfOutlineHelper.formatTocMarkdown()`.
- [x] **MS-123** **Undo When Removing a Recent Document** *(Android companion)* (`6905e58`) — `ui/PdfSuiteViewModel.kt`
  Restore removed recent document entry and saved resume page via snackbar **Undo**.
- [x] **MS-124** **Copy Button for Recent PDF Names** *(Android companion)* (`a18aad2`) — `ui/PdfSuiteApp.kt`
  One-tap **Copy** button in the Home **Recent Documents** header when 2+ entries exist.
- [x] **MS-125** **`NormRect.center()` & `NormRect.area()` Helpers** *(Android companion)* (`3127552`) — `model/PdfModels.kt`
  Normalized geometry helpers for center point and rectangular area calculations.
- [x] **MS-126** **`RecentDocumentEntry.formatSubtitle()` Helper** *(Android companion)* (`e8f3ccd`) — `model/PdfModels.kt`
  Consistent subtitle formatter combining file size, optional resume page, and date string.
- [x] **MS-127** **`DocumentAnnotationState.lockedCount()` Helper** *(Android companion)* (`b40d8ad`) — `model/PdfModels.kt`
  Count locked selectable annotations across shapes, notes, text boxes, stamps, and masks.
- [x] **MS-128** **Bulk Lock/Unlock ViewModel Helper (`setAllOverlaysLocked`)** *(Android companion)* (`7004d57`) — `ui/PdfSuiteViewModel.kt`
  Lock or unlock all selectable overlays in one undoable state change with **Undo** snackbar action.
- [x] **MS-129** **`Lock All` & `Unlock All` Buttons in Notes Drawer** *(Android companion)* (`38c4fb5`) — `ui/PdfSuiteApp.kt`
  One-tap bulk lock/unlock actions inside the drawer **Notes** header strip.
- [x] **MS-130** **Export PNG & Print Current Page Quick Commands** *(Android companion)* (`4992ce8`) — `ui/PdfSuiteApp.kt`
  Expose `exportCurrentPagePng()` and `printCurrentPage()` directly inside the searchable Quick Commands palette.
- [x] **MS-131** **`DocumentAnnotationState.annotatedPageIndices()` Helper** *(Android companion)* (`7614453`) — `model/PdfModels.kt`
  Return sorted distinct 0-based page indices containing any pending annotation.
- [x] **MS-132** **Model Geometry, Locking & Subtitle Unit Tests** *(Android companion)* (`ff0dd1e`) — `app/src/test/java/com/personal/pdfsuite/DocumentAnnotationStateTest.kt`
  Cover inverted `NormRect` `contains`/`intersects`, `center`/`area`, `lockedCount`, `annotatedPageIndices`, and `RecentDocumentEntry.formatSubtitle()`.
- [x] **MS-133** **Fullscreen Reading Progress Percentage Badge** *(Android companion)* (`2ecb917`) — `ui/PdfSuiteApp.kt`
  Show live reading progress percentage inside the Fullscreen Reader badge.
- [x] **MS-134** **Two-Up Spread View Overflow Menu Toggle** *(Android companion)* (`6833b54`) — `ui/PdfSuiteApp.kt`
  Toggle between **Two-Up Spread View** and **Single-Page Scroll** directly from the `TopAppBar` overflow menu.
- [x] **MS-135** **Keep Screen On Overflow Menu Toggle** *(Android companion)* (`38cbbb2`) — `ui/PdfSuiteApp.kt`
  Toggle **Keep Screen On / Allow Screen Sleep** directly from the `TopAppBar` overflow menu.
- [x] **MS-136** **Sticky Note Pin Reply Count Badge** *(Android companion)* (`502b544`) — `ui/components/PdfPageCanvas.kt`
  Render a reply count badge on Sticky Note pins when threaded comment replies exist.
- [x] **MS-137** **Sticky Note Pin Review Status Dot** *(Android companion)* (`bf707cf`) — `ui/components/PdfPageCanvas.kt`
  Render a color-coded review status dot on Sticky Note pins.
- [x] **MS-138** **Keep Screen On Quick Command** *(Android companion)* (`b01c190`) — `ui/PdfSuiteApp.kt`
  Add **Keep Screen On / Allow Screen Sleep** to the searchable Quick Commands palette with reactive state key.
- [x] **MS-139** **Jump to Next / Previous Annotated Page** *(Android companion)* (`49816c6`, `d9a7647`) — `ui/PdfSuiteViewModel.kt`, `ui/PdfSuiteApp.kt`
  Add `jumpToAdjacentAnnotatedPage(forward)` cycling helper and expose **Next / Previous Annotated Page** Quick Commands.
- [x] **MS-140** **`Next Marked` Button in Notes Drawer Header** *(Android companion)* (`5b36d1f`) — `ui/PdfSuiteApp.kt`
  Add a single-line **`Next Marked`** quick jump button inside the drawer **Notes** action row when 2+ pages contain annotations.
- [x] **MS-141** **`ReviewStatus.badgeColorArgb` Helper** *(Android companion)* (`6a113fa`) — `model/PdfModels.kt`
  Centralize ARGB badge colors for annotation review statuses.
- [x] **MS-142** **`ReviewStatus.badgeColorArgb` Unit Test** *(Android companion)* (`c2a00c2`) — `app/src/test/java/com/personal/pdfsuite/DocumentAnnotationStateTest.kt`
  Verify distinct ARGB badge colors across review status enum values.
- [x] **MS-143** **`PageInfo.isLandscape` & `orientationLabel()` Helpers** *(Android companion)* (`7d46c65`) — `model/PdfModels.kt`
  Classify pages as `Landscape`, `Portrait`, or `Square` consistently across UI and summaries.
- [x] **MS-144** **`DocumentAnnotationState.countByPage()` Helper** *(Android companion)* (`911b504`) — `model/PdfModels.kt`
  Return a page-sorted `Map<Int, Int>` summarizing pending annotations per page.
- [x] **MS-145** **`DocumentAnnotationState.reviewStatusCounts()` Helper** *(Android companion)* (`0b8c3fa`) — `model/PdfModels.kt`
  Count sticky notes per non-`NONE` `ReviewStatus` for quick review progress badges.
- [x] **MS-146** **`PdfFileNames.withSuffix()` Export Filename Helper** *(Android companion)* (`fdb18fd`) — `pdf/PdfFileNames.kt`
  Build consistent sanitized suffixed export filenames (e.g., `report_grayscale.pdf`, `notes_export.md`).
- [x] **MS-147** **`PdfOutlineHelper.filterNodes()` Helper** *(Android companion)* (`2d33622`) — `pdf/PdfOutlineHelper.kt`
  Filter outline and bookmark nodes by case-insensitive title or 1-based page number (`5` or `p. 5`).
- [x] **MS-148** **Outline Search by Title or Page Number** *(Android companion)* (`4ddae53`) — `ui/PdfSuiteApp.kt`
  Wire `PdfOutlineHelper.filterNodes()` into the drawer **Outline** live filter.
- [x] **MS-149** **Review Status Filter Chip Color Dots & Live Counts** *(Android companion)* (`75d9896`) — `ui/PdfSuiteApp.kt`
  Show colored status dots (`badgeColorArgb()`) and live note counts inside drawer **Notes** review status chips.
- [x] **MS-150** **Annotated Page Count in Notes Drawer Header** *(Android companion)* (`a87e8d6`) — `ui/PdfSuiteApp.kt`
  Display total marked page count (`N pp.`) alongside annotation and locked counts in the drawer **Notes** header.
- [x] **MS-151** **PDF Helper Fixes & Feature Unit Tests** *(Android companion)* (`da6a77e`) — `PdfFileNamesTest.kt`, `PdfOutlineHelperTest.kt`, `PdfCoordinateMapperTest.kt`, `LigatureHealerTest.kt`
  Cover DEL sanitization, `withSuffix`, Markdown bracket/newline escaping, `filterNodes`, `NaN`/`Infinity` coordinate guards, and Unicode hyphens/minus signs.
- [x] **MS-152** **Model Geometry, Summary Collapse & Count Unit Tests** *(Android companion)* (`18b0768`) — `app/src/test/java/com/personal/pdfsuite/DocumentAnnotationStateTest.kt`
  Cover `NormRect` non-finite guards, inverted `width`/`height`, multi-line `formatSummaryReport()` collapsing, `PageInfo.orientationLabel()`, `countByPage()`, and `reviewStatusCounts()`.
- [x] **MS-153** **`PdfDigitalSigner.parseSignerNameFromDn()` Helper** *(Android companion)* (`6ca18d9`) — `pdf/PdfDigitalSigner.kt`
  Extract and unit-test CN extraction from X.500 subject DNs (handling escaped commas and blank CN fallback).
- [x] **MS-154** **`PdfDigitalSigner.resolveSignatureAlgorithm()` Helper** *(Android companion)* (`92212a6`) — `pdf/PdfDigitalSigner.kt`
  Map EC/ECDSA, DSA, and RSA private key types to SHA-256 signature algorithm names cleanly.
- [x] **MS-155** **`PdfTextSearch.countMatchesByPage()` Helper** *(Android companion)* (`abb4af8`) — `pdf/PdfTextExtractor.kt`
  Return a sorted `Map<Int, Int>` summarizing search match counts per page.
- [x] **MS-156** **`DocumentMetadata.hasEditableFields` Property** *(Android companion)* (`7f3abf3`) — `model/PdfModels.kt`
  Report whether title, author, subject, or keywords contain any non-blank metadata value.
- [x] **MS-157** **`DocumentSecurityInfo.restrictedPermissionLabels()` Helper** *(Android companion)* (`ac4d4dc`) — `model/PdfModels.kt`
  Return human-readable labels for any restricted PDF permission flags.
- [x] **MS-158** **`CompareDiffReport.changedPageIndices()` Helper** *(Android companion)* (`39f83b5`) — `model/PdfModels.kt`
  Return sorted 0-based page indices for changed, added, or removed pages in PDF comparisons.
- [x] **MS-159** **`DocumentTextStats.formatBadge()` Helper** *(Android companion)* (`eed1fa4`) — `model/PdfModels.kt`
  Format concise word count and estimated reading time badges (e.g., `"450 words • ~3 min"`).
- [x] **MS-160** **`PdfTextSearch.hasMatchOnPage()` Helper** *(Android companion)* (`4ca5eb9`) — `pdf/PdfTextExtractor.kt`
  Check efficiently whether any search match falls on a given 0-based page index.
- [x] **MS-161** **Search Fixes & Hit-Count Unit Tests** *(Android companion)* (`7a4bf02`) — `app/src/test/java/com/personal/pdfsuite/PdfTextSearchTest.kt`
  Cover regex `plainText` fallback, inverted `mergeLineRects()`, `countMatchesByPage()`, and `hasMatchOnPage()`.
- [x] **MS-162** **Metadata, Security, Compare, Stats & Signer Unit Tests** *(Android companion)* (`b02b98a`) — `DocumentAnnotationStateTest.kt`, `PdfDigitalSignerTest.kt`
  Cover `DocumentMetadata` newline collapse & `hasEditableFields`, `restrictedPermissionLabels()`, `changedPageIndices()`, `formatBadge()`, `parseSignerNameFromDn()`, and `resolveSignatureAlgorithm()`.

---

## Windows-to-Android Cross-Reference

| Windows ID | Status on Windows | Android Mapping | Notes |
| --- | --- | --- | --- |
| `MS-001` | Done (`f5f89f7`) | `MS-001` | Adapt keyboard `Ctrl+K` to mobile searchable action sheet |
| `MS-002` | Done (`ade280b`) | `MS-002` | Best for tablets, foldables, and landscape |
| `MS-003` | Done (`6305d1c`) | **Done (Baseline)** | Night / Inverted Paper Mode already ships on Android |
| `MS-004` | Done (`017e6dc`) | `MS-003` | Parse via PDFBox `PDPageLabels` |
| `MS-005` | Done (`0197609`) | `MS-004` | Persist Fit Width / Fit Page / 100% |
| `MS-006` | Done (`40282c5`) | `MS-006` | OCG visibility toggle via PDFBox + re-render |
| `MS-007` | Done (`dde44e1`) | `MS-007` | SAF extract/attach for `EmbeddedFiles` |
| `MS-008` | Done (`c6605e4`) | `MS-008` | Strip metadata, JS, attachments, annotations |
| `MS-009` | Done (`2746f34`) | `MS-009` | `PDDocument.saveIncremental()` where safe |
| `MS-010` | Done (`ee96aad`) | `MS-010` | Image downsampling + before/after size preview |
| `MS-011`..`MS-029` | Planned on Windows | `MS-011`..`MS-031` | Shared feature roadmap adapted to PDFBox-Android & SAF |
| `MS-030`..`MS-032` | Planned on Windows | Out of Scope | Desktop CLI / automation registry / stdio MCP server |
