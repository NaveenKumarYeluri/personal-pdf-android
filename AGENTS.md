# AGENTS.md — Personal PDF Suite Quick Start for AI Agents

Read this file, [MILESTONES.md](MILESTONES.md), and [CHANGELOG.md](CHANGELOG.md) first to orient yourself in one turn and minimize token usage.

## What this repo is
**Personal PDF Suite** (`com.personal.pdfsuite`) is a 100% offline, private native Android PDF suite built with **Kotlin**, **Jetpack Compose (Material 3)**, **Android `PdfRenderer`**, and **Apache PDFBox-Android**.

## Stack & Versions
- **App config** (`app/build.gradle.kts`): `compileSdk` **37.1**, `targetSdk = 37`, `minSdk = 26`, `versionCode = 3`, `versionName = "2.2.0"`, Java/JVM **17**, Compose enabled.
- **CI / Build toolchain** (`.github/workflows/build-android.yml`): **AGP 9.5.3**, **Gradle 9.9.4**, **Kotlin 2.5.0**, **Compose BOM 2026.12.00**, **Android API 37.1**, **JDK 21**.
- **Signing**: Fixed `app/debug.keystore` (`androiddebugkey` / `android`) is committed and wired into `signingConfigs.debug` so CI APKs update in-place without signature conflicts. Keep `!app/debug.keystore` in `.gitignore`.
- **Policy**: Prefer latest stable software versions. Do **not** run local Gradle builds unless asked (GitHub Actions builds/tests on push). Do **not** push to `origin/main` or run `adb install` unless explicitly requested — commit locally in small, meaningful commits (`fix(...)`, `feat(...)`, `test(...)`, `docs(...)`).

## Project Map
```text
app/src/main/java/com/personal/pdfsuite/
  MainActivity.kt              Intent entry (NEW_BLANK, OPEN_SAMPLE, VIEW, SEND, SEND_MULTIPLE)
  model/
    PdfModels.kt               Core models, NormRect, DocumentAnnotationState, DocumentTextStats, AccentPreset
  pdf/
    PdfDocumentProcessor.kt    Inspect, burn/flatten, organize, split, merge, watermark, Bates, encrypt, PNG/ZIP export
    PdfRenderManager.kt        PdfRenderer wrapper, LRU bitmap cache, OOM fallback, docVersion guards
    PdfPrintAdapter.kt         Android PrintManager adapter (temp cleanup, layoutChanged check)
    PdfTextExtractor.kt        Text extraction, PdfTextSearch (phrase/case/wholeWord), outline extraction
    LigatureHealer.kt          Ligature repair & PDFBox WinAnsiEncoding sanitizer
    PdfCoordinateMapper.kt     PDF <-> normalized coordinates across rotations, parsePageRanges
    PdfOutlineHelper.kt        Outline level normalization, remapping, findActiveNodeId
    PdfFileNames.kt            Filename sanitization & byte/KB/MB/GB size formatting
    SignatureProcessor.kt      Draw/Type/Upload ink extraction, signature PNG persistence
  ui/
    PdfSuiteApp.kt             Top-level Scaffold, ModalNavigationDrawer, TopAppBar, SearchTopPanel, HomeWelcomeView, SelectedOverlayBar
    PdfSuiteViewModel.kt       Single state owner, SharedPreferences persistence, PDF operations, undo/redo, snackbars
    theme/PdfTheme.kt          Light/Dark/System Material 3 color schemes & 7 AccentPresets
    components/
      PdfPageCanvas.kt         Page rendering, gestures, live drawing, overlay drag/resize
      OrganizerDialog.kt       Full-screen page organizer grid
      SignatureStudioDialog.kt Draw (Undo/Redo), Type, Upload (ink extraction), Saved tabs
      ToolSheetsAndDialogs.kt  All bottom sheets and modal dialogs
app/src/test/java/com/personal/pdfsuite/
  DocumentAnnotationStateTest.kt, LigatureHealerTest.kt, PdfCoordinateMapperTest.kt,
  PdfFileNamesTest.kt, PdfOutlineHelperTest.kt, PdfRenderManagerTest.kt, PdfTextSearchTest.kt
```

## Critical Invariants — Do NOT Break
1. **Navigation drawer closing**:
   - `ModalNavigationDrawer.gesturesEnabled` MUST stay `drawerState.isOpen || (viewModel.hasDocument && !inFullscreenReader && !viewModel.toolOptions.activeTool.isDragDrawing)` so users can always close the sidebar via swipe or scrim tap.
   - Keep `BackHandler(enabled = drawerState.isOpen)` **after** search/fullscreen `BackHandler`s (last enabled handler wins in Compose) and keep the explicit header **Close (`✕`)** button.
2. **Stale selection & undo integrity**:
   - Clear `selectedOverlayId = null` whenever `annotations` are cleared/replaced (`applyPageOperations`, `applyWatermark`, `applyBatesNumbering`, `prepareSaveToSourceOrPrompt`, `writePendingFileToUri`) or when switching to non-READ tools (`selectTool`, `selectStamp`, `selectSignatureForPlacement`).
   - Clear stale `selectedOverlayId` in `undo()`, `redo()`, and `eraseNear()` if `findOverlayById(id) == null`.
   - Respect `overlay.locked` in `deleteSelectedOverlay()` and `SelectedOverlayBar`.
3. **Bookmarks persistence across edits**:
   - Use `PdfOutlineHelper.remapForOperations(customBookmarks, operations)` in `applyPageOperations()`.
   - Do **not** clear `customBookmarks` on watermark, Bates numbering, Save, or Save As.
4. **Temp file lifecycle**:
   - Always delete `outFile` in `catch` when PDF writes fail.
   - Call `clearPendingCreateDoc()` before overwriting `pendingSaveFileForCreateDoc`, and keep `clearPendingCreateDoc()` skipping files still referenced in `pendingSplitOutputs`.
   - Rethrow `CancellationException` in coroutine `try/catch` blocks instead of swallowing it with `runCatching`.
5. **Kotlin / Compose compiler rules**:
   - Always use `Icons.AutoMirrored.Filled.*` for directional/deprecated icons (`RotateLeft`, `RotateRight`, `ArrowBack`, `ArrowForward`, `NoteAdd`, `CallMerge`, `CallSplit`, `Undo`, `Redo`).
   - Verify every icon/type import before committing (`Select-String` in PowerShell 5.1; `rg` is not installed).
   - Avoid unused `runCatching` results (Kotlin 2.5 strict return-value checker warnings).
6. **PDFBox encoding & bitmaps**:
   - Pass user text through `LigatureHealer.toWinAnsiSafe()` (strips C1 controls `0x7F..0x9F` and soft hyphen `0xAD`).
   - Always check `bitmap.compress(...)` return values and recycle intermediate bitmaps only when `!== source` and `!== returned`.
7. **Token-saving workflow**:
   - Check [MILESTONES.md](MILESTONES.md) for the Android feature roadmap (`MS-001`..`MS-036`, referencing `personal-pdf-windows`). Pull new `feat(...)` tasks from open `MS-XXX` items, mark `[x]` with the local commit hash, and mirror them in [CHANGELOG.md](CHANGELOG.md).
   - Check [CHANGELOG.md](CHANGELOG.md) **Audited Code Areas** and **Planned Bugs & Features (To Do)** before auditing files or fixing bugs.
   - Read only targeted line ranges instead of whole large files (`PdfSuiteApp.kt`, `PdfSuiteViewModel.kt`, `ToolSheetsAndDialogs.kt`, `PdfDocumentProcessor.kt`).
   - Update `CHANGELOG.md` whenever bugs are fixed, features are added, or new TODOs are discovered.

## Local Shell Notes (Windows PowerShell 5.1)
- Do **not** use `&&` / `||` or assume `rg` / `head` / `tail`; use `;` and PowerShell cmdlets (`Select-String`, `Get-Content`).
- Check CI status via: `gh run list --limit 3`
- Check unpushed commits via: `git status -s; git log origin/main..HEAD --oneline`
