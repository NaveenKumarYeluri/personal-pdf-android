# Personal PDF Suite — Change Log & Audit Index

This document tracks implemented bug fixes, features, and already-audited code areas so future development does not repeat audits.

## Bug Fixes

### Sidebar & Drawer
- `e336650` — Allow closing the navigation drawer via swipe gestures and scrim tap whenever it is open (including home screen, fullscreen, and drawing tools), add `BackHandler(enabled = drawerState.isOpen)`, add explicit header **Close (`✕`)** button, and make `ModalDrawerSheet` width responsive (`fillMaxWidth(0.86f).widthIn(max = 310.dp)`).
- `046b0f4` — Avoid duplicate `"Page N • Page N"` subtitle in the drawer **Notes** tab when an item's subtitle already equals the page label.

### Annotations, Eraser & Properties
- `980bbd7` — Block deleting locked selected overlays in `deleteSelectedOverlay()`.
- `bd76edf` — Normalize negative rotation degrees into `[0f, 360f)` modulo 360 in `rotateSelectedOverlay()`.
- `e2c4f8b` — Skip pushing no-op undo snapshots when `updateSelectedOverlayProperties()` produces no state change.
- `919185f` — Clear `selectedOverlayId` in `eraseNear()` when the eraser removes the selected shape.
- `68ff225` — Clear stale `selectedOverlayId` after `redo()` (matching `undo()`).
- `7279301` — Normalize initial stamp rotation into `[-180f, 180f]` in `OverlayPropertiesDialog` so angles like `270°` match the slider range.
- `0dec6db` — Clear `selectedOverlayId` when switching to **Stamp** or **Signature** tools (`selectStamp()`, `selectSignatureForPlacement()`).
- `f9ee6c8` — Omit empty parentheses when a sticky note author is blank (`"Sticky Note"` instead of `"Sticky Note ()"`), covered by `DocumentAnnotationStateTest`.
- `2a77663` — Clear `selectedOverlayId` after applying watermark, Bates numbering, or saving to source.
- `2fdb960` — Clear `selectedOverlayId` on Save As (`writePendingFileToUri()`).

### Signature Studio
- `3078e69` — Trim typed signature text before rendering preview.
- `af66bc9` — Separate Draw tab **Undo / Redo / Clear** row from a full-width **Save & Place** button to avoid crowding on narrow phones.
- `7685ced` — Show a loading indicator (`CircularProgressIndicator`) and disable **Save & Place** while extracting uploaded signature ink.
- `4d9b9c4` — Delete partial file when `SignatureProcessor.saveSignature()` fails or `compress()` returns `false`, and skip 0-byte PNGs in `listSavedSignatures()`.
- `baac3ce` — Recycle intermediate `scaled`, `argb`, and `outBitmap` bitmaps safely (`!== source && !== returned`) in `SignatureProcessor.extractSignatureInk()`.

### Bookmarks & Outline
- `e55f124` — Keep custom bookmarks sorted by `pageIndex` when adding bookmarks.
- `bd98171` — Remap `customBookmarks` via `PdfOutlineHelper.remapForOperations()` across page operations instead of wiping them.
- `b831891` — Preserve `customBookmarks` when applying watermark, Bates numbering, or saving to source.
- `396a6ea` — Preserve `customBookmarks` on Save As (`writePendingFileToUri()`).

### Navigation, Search, Text & Ranges
- `68d91a8` — Guard integer overflow with `toIntOrNull()` and clarify single-page out-of-range error messages in `PdfCoordinateMapper.parsePageRanges()`, covered by `PdfCoordinateMapperTest`.
- `81b8812` — Clear stale `searchQuery` in `closeDocument()`.
- `ee5552f` — Return empty preview in `extractAllTextPreview()` when all pages are blank so header-only strings do not enable Copy/Save/Share.
- `86bf380` — Show `isError` and `"Enter a page between 1 and N"` supporting text in `PageJumpDialog` for out-of-range inputs.
- `62a14f6` — Exclude C1 control characters (`0x7F..0x9F`) and drop soft hyphens (`0xAD`) in `LigatureHealer.toWinAnsiSafe()`, covered by `LigatureHealerTest`.

### Export, Save, Share & Split
- `8cd9d2e` — Rethrow `CancellationException` in `shareExtractedText()` and `shareAnnotationsSummary()` instead of swallowing cancellation via `runCatching`.
- `6343ddb` — Delete temp output files if `updateMetadata()` or `updateFormFields()` throws.
- `e8276c1` — Delete previous split output files before replacing `pendingSplitOutputs` in `splitDocument()`.
- `87d1155` — Preserve split temp files in `clearPendingCreateDoc()` when the Save picker is cancelled while a split file is still in `pendingSplitOutputs`.
- `5dc233e` — Call `clearPendingCreateDoc()` before replacing `pendingSaveFileForCreateDoc` in `encryptAndExportPdf()`, `exportCurrentPagePng()`, and `triggerSaveSplitFile()`.
- `decf393` — Reuse `dismissSplitResults()` in `splitDocument()` to remove empty `splits_*` temp directories when re-splitting.
- `393619a` — Call `clearPendingCreateDoc()` before replacing `pendingSaveFileForCreateDoc` in `saveUnencryptedCopy()`, `extractPagesAsNewPdf()`, `exportAllPagesPngZip()`, and `saveExtractedTextAsTxt()`.

### Recents
- `0a9ece8` — Parse `recent_docs_json` per entry with `optJSONObject`/`optString` so one malformed entry does not clear all recent documents.

### Rendering & Printing
- `d268d06` — Bump `docVersion` in `PdfRenderManager.close()` so concurrent stale render calls abort cleanly after close.
- `e52ce9d` — Assign `currentFile`, `pfd`, and `renderer` in `PdfRenderManager.openDocument()` only after reading page metadata, closing both handles if metadata reading throws.
- `9cc0025` — Pass `oldAttributes == null || oldAttributes != newAttributes` as `layoutChanged` in `PdfPrintAdapter.onLayout()` to avoid redundant PDF re-spooling.

### Export & Links
- `5e7215f` — Check `bitmap.compress(...)` return values in `PdfDocumentProcessor.exportPageToPng()` and `exportAllPagesToPngZip()` instead of silently creating corrupt/empty outputs.
- `878f045` — Trim whitespace and newlines from extracted `PDActionURI` links in `PdfDocumentProcessor.extractPageLinks()`.

## Features

### Sidebar & Drawer
- `1014ea6` — Show pending annotation count on the drawer **Notes** tab (`Notes (N)`).
- `8fb8de2` — Add **Clear P.N** button in the drawer **Notes** tab alongside **Clear All**.
- `fbe6e4f` — Add `DocumentAnnotationState.countOnPage()` and display `Clear P.N (count)`.
- `9d08245` — Add **First (1)** / **Last (N)** quick jump buttons in the drawer **Pages** tab when `pages.size > 4`.
- `9c35332` — Show item count in the **Table of Contents** header (`Table of Contents (N)`).
- `ebaa62e` — Add `clearCustomBookmarks()` and a **Clear** button in the **Outline** tab when custom bookmarks exist.
- `56b3a52` — Show selected accent color name in the drawer **Theme** tab (`Accent Color • <Label>`).
- `a4ef1eb` — Disable **Reset Reading Preferences** when theme, accent, night mode, keep screen on, and zoom are already at defaults.

### Annotations & Overlays
- `815ea09` — Add **Rotate -90°** quick chip for selected stamps and disable Edit/Rotate/Delete chips when locked in `SelectedOverlayBar`.
- `90a86a1` — Add **-90° / 0° / 90° / 180°** quick rotation preset chips in `OverlayPropertiesDialog`.
- `f6ca2f3` — Include `"Pages annotated: N"` in `DocumentAnnotationState.formatSummaryReport()`, covered by `DocumentAnnotationStateTest`.

### Signature Studio
- `1122e4a` — Add **Redo** stack and button on the Draw tab.
- `e812bee` — Add trailing clear (`✕`) button on the Type signature name field.
- `ca049a1` — Add `"Sign here with finger or stylus"` hint on empty Draw pad.
- `c2cc386` — Add **Light** (`175`), **Balanced** (`215`), and **Strong** (`238`) ink sensitivity preset chips on the Upload tab.

### Navigation, Bookmarks & Text
- `deb1a1c` — Support keyboard `ImeAction.Done` in **Add Bookmark** and **Rename Bookmark** dialogs.
- `32ad603` — Display `"Page X of Y (Z%)"` reading percentage readout above the slider in `PageJumpDialog`.
- `b9fce00` — Show word and character count in `ExtractTextDialog` via `DocumentTextStats.fromPageTexts()`.

### Organize, Split, Forms, Metadata, Links, Recents & About
- `744f68a` — Show selected page count on **Extract (N)** and **Delete (N)** chips in `OrganizerDialog`.
- `14afc85` — Show `"• Modified"` indicator in `OrganizerDialog` header when `hasChanges` is true.
- `82a2505` — Number split output items and add `"Save or share each generated PDF below."` hint in `SplitResultsDialog`.
- `b81997a` — Display formatted file size beneath each split output in `SplitResultsDialog`.
- `65ab5de` — Show field count in `FormFillerDialog` title (`Fill PDF Form Fields (N)`).
- `d4b9f85` — Add **Copy Info** button in `MetadataDialog`.
- `1107a15` — Add **Copy All URLs** button in `DocumentLinksDialog`.
- `d9d8e7e` — Show confirmation snackbar when clearing recent documents.
- `c732a37` — Display `Recent Documents (N)` in the home screen header.
- `deeb01a` — Add **Copy Version** button in `AboutDialog`.

### Intents, Single-Page Export & Drawer Filters
- `c912dee` — Handle `Intent.ACTION_SEND_MULTIPLE` in `MainActivity` by opening the first shared PDF URI (falling back to `clipData`).
- `20e58fc` — Add **All / Notes / Stamps / Shapes / Marks** filter chips in the drawer **Notes** tab (with non-overlapping category matching).
- `d068446` — Add `exportCurrentPageAsPdf()` and **Export PDF** quick action chip in the Organize bottom sheet.

### Resume, Search History, Custom Stamps, Recents & Onboarding
- `c8bd6ba` — Add snackbar action callback support in `PdfSuiteViewModel`/`PdfSuiteApp` and wire a **Start from 1** action button on the `"Resumed at page N"` snackbar.
- `53b62e8` — Persist up to 6 recent search queries (`search_history_json`) with quick-pick chips and a **Clear** button in `SearchTopPanel`.
- `822fbd5` — Persist up to 6 custom stamp labels (`custom_stamps_json`) with selectable/removable chips in `CustomStampDialog`.
- `a56067e` — Add a **Copy Filename** button beside Remove on each card in `HomeWelcomeView` Recent Documents.
- `dc04b12` — Show reading percentage in the `TopAppBar` subtitle (`Page X of Y (Z%) • W%`) for multi-page PDFs.
- `1d684f6` — Add `AGENTS.md` for low-token AI onboarding (stack, versions, project map, critical invariants, PowerShell notes).

## Audited Code Areas (Up to `1d684f6`)
- `ui/PdfSuiteApp.kt`: Navigation drawer close/Back/header/tabs, `SelectedOverlayBar`, `HomeWelcomeView` recents header & actions, `SearchTopPanel` (with history), `FloatingPageZoomPill`, `TopAppBar` subtitle, snackbar action delivery, Add/Rename Bookmark dialogs.
- `ui/PdfSuiteViewModel.kt`: `selectTool`/`selectStamp`/`selectSignatureForPlacement`, `closeDocument`, `runSearch`/`searchHistory`, `undo`/`redo`, `eraseNear`, `rotateSelectedOverlay`, `deleteSelectedOverlay`, `updateSelectedOverlayProperties`, `addCustomBookmark`/`clearCustomBookmarks`, `applyPageOperations`, `applyWatermark`, `applyBatesNumbering`, `updateMetadata`, `updateFormFields`, `encryptAndExportPdf`, `exportCurrentPagePng`, `exportAllPagesPngZip`, `saveUnencryptedCopy`, `extractPagesAsNewPdf`, `exportCurrentPageAsPdf`, `splitDocument`, `extractAllTextPreview`, `saveExtractedTextAsTxt`, `shareExtractedText`, `shareAnnotationsSummary`, `prepareSaveToSourceOrPrompt`, `writePendingFileToUri`, `clearPendingCreateDoc`, `triggerSaveSplitFile`, `dismissSplitResults`, `loadRecentDocuments`, `clearRecentDocuments`, `customStampLabels`, snackbar actions.
- `ui/components/SignatureStudioDialog.kt`: Draw tab (Undo/Redo/Clear/Save/hint), Type tab (trim/clear), Upload tab (loading state/threshold presets).
- `ui/components/OrganizerDialog.kt`: Header (`hasChanges`, `Modified`), Move edge guards, Rotate 180°, Extract/Delete counts, Reset/Apply guards.
- `ui/components/ToolSheetsAndDialogs.kt`: `WatermarkDialog`, `BatesNumberingDialog`, `SplitDialog`, `SplitResultsDialog`, `MergeDialog`, `ProtectPdfDialog`, `MetadataDialog`, `FormFillerDialog`, `FloatingTextDialog`, `StickyNoteDialog`, `CustomStampDialog` (with saved labels), `ExtractTextDialog`, `PageJumpDialog`, `DocumentLinksDialog`, `AboutDialog`, `OverlayPropertiesDialog`, Organize sheet.
- `model/PdfModels.kt`: `DocumentAnnotationState` (`countOnPage`, `summaryItems`, `formatSummaryReport`).
- `pdf/PdfCoordinateMapper.kt`, `pdf/PdfFileNames.kt`, `pdf/PdfOutlineHelper.kt`.
- `pdf/PdfRenderManager.kt` (`openDocument`, `close`, LRU cache, OOM fallback).
- `pdf/PdfPrintAdapter.kt` (`onLayout`, `onWrite`, `onFinish`, `startPrintJob`).
- `MainActivity.kt` (`ACTION_NEW_BLANK`, `ACTION_OPEN_SAMPLE`, `ACTION_VIEW`, `ACTION_SEND`, `ACTION_SEND_MULTIPLE`).
- `pdf/SignatureProcessor.kt` (`extractSignatureInk`, `saveSignature`, `listSavedSignatures`, `renderTypedSignature`, `renderDrawnSignature`, `cropTransparentBounds`).
- `pdf/LigatureHealer.kt` (`heal`, `toWinAnsiSafe`).
- `ui/theme/PdfTheme.kt` (Light/Dark/System color schemes & 7 `AccentPreset`s).
- Partially audited: `pdf/PdfDocumentProcessor.kt` (`splitByRanges`, `splitEveryN`, `mergePdfFiles`, `exportPageToPng`, `exportAllPagesToPngZip`, `extractPageLinks`), `pdf/PdfTextExtractor.kt` (`searchPages`, `extractAllPages`, `extractOutline`), `ui/components/PdfPageCanvas.kt` (lines 1–315).

## Not Yet Audited (Good Next Targets)
- `pdf/PdfDocumentProcessor.kt` remaining sections: `inspectAndPrepareWorkingFile`, `burnAnnotationsAndFlatten`, `organizePages`, `applyWatermark`, `applyBatesNumbering`, `updateMetadata`, `updateFormFields`, `encryptPdfAes256`, `saveOutlineBookmarks`, `createSamplePdf`, `extractFormFields`.
- `ui/components/PdfPageCanvas.kt` lines 316–946: `onDragCancel`, overlay hit-testing, rotated overlay dragging/resizing, tap-link hitbox handling.
- `pdf/PdfTextExtractor.kt` lines 196–286: `PageWordCollectorStripper` rotated page word boxes and multi-column ordering.

## Planned Bugs & Features (To Do)

### Candidate Bug Fixes & Hardening (To Verify / Newly Found)
- [ ] `PdfDocumentProcessor.kt` (`exportAllPagesToPngZip`): reopens `ParcelFileDescriptor` + `PdfRenderer` from scratch for every page via `renderSinglePageSync()` — refactor to reuse a single `PdfRenderer` handle for large PDFs.
- [ ] `PdfDocumentProcessor.kt` (`mergePdfFiles`): password-protected error message prints internal temp filename (`merge_in_0_<ts>.pdf`) instead of a user-facing index/display name.
- [ ] `PdfDocumentProcessor.kt` (remaining methods): audit temp-file cleanup and stream closing in `burnAnnotationsAndFlatten`, `organizePages`, `applyWatermark`, `applyBatesNumbering`, `encryptPdfAes256`, and `saveOutlineBookmarks`.
- [ ] `PdfTheme.kt`: check white-on-amber (`AMBER` `0xFFD97706`) contrast ratio in light/dark themes and explicit `onError` contrast in dark mode.
- [ ] `PdfTextExtractor.kt` (`PageWordCollectorStripper`): verify rotated page word bounding boxes and multi-column ordering.
- [ ] `PdfPageCanvas.kt` (lines 316–946): check `onDragCancel` cleanup, rotated overlay hit-testing, and drag/resize gesture cancellation cleanly releasing snapshots.
- [x] `SignatureProcessor.kt`: deleted partial PNG on save failure / skipped 0-byte PNGs (`4d9b9c4`) and recycled intermediate bitmaps in `extractSignatureInk()` (`baac3ce`).
- [x] `LigatureHealer.kt`: excluded C1 controls `0x7F..0x9F` and soft hyphen `0xAD` in `toWinAnsiSafe()` (`62a14f6`).
- [x] `PdfDocumentProcessor.kt`: verified `bitmap.compress(...)` on PNG/ZIP exports (`5e7215f`) and trimmed extracted link URIs (`878f045`).
- [x] `PdfRenderManager.kt`: audited and hardened `close()` `docVersion` bump (`d268d06`) and atomic `openDocument()` commit (`e52ce9d`).
- [x] `PdfPrintAdapter.kt`: audited and fixed `layoutChanged` flag (`9cc0025`).
- [x] `MainActivity.kt`: audited `ACTION_VIEW` / `ACTION_SEND` and added `ACTION_SEND_MULTIPLE` (`c912dee`).

### Planned Features (Not Yet Added)
- [ ] **Page Rotation / Mirror Preview**: instant visual preview before committing rotation/reorganization changes.
- [x] **Text Search History**: persisted up to 6 recent search queries with quick-pick chips and **Clear** button (`53b62e8`).
- [x] **Copy Filename from Home Recents**: added **Copy Filename** button on recent document cards (`a56067e`).
- [ ] **Home Recents "Open / Share / Remove" Overflow Menu**: optional menu if more per-card actions are needed.
- [x] **Batch Annotation Filter**: filter chips added in drawer **Notes** tab (`20e58fc`).
- [x] **Custom Stamp Library**: persisted up to 6 custom stamp labels with removable chips (`822fbd5`).
- [x] **Resume Toast "Start from 1" Action**: added action callback support and **Start from 1** button on resume snackbar (`c8bd6ba`).
- [ ] **Print Page Range Option**: allow printing a specific page range instead of `PageRange.ALL_PAGES` in `PdfPrintAdapter`.
- [x] **Export Single Page as PDF**: **Export PDF** quick action added in Organize sheet (`d068446`).
- [ ] **Document Thumbnail Caching**: persist small cover thumbnails for Recent Documents cards on the home screen.
- [ ] **Duplicate / Delete Confirmation for Clear All Annotations**: optional undo-safe confirmation dialog when clearing many annotations at once.
- [ ] **Unit Tests for Unaudited Helpers**: expand tests covering `SignatureProcessor` (pure math helpers), `PdfPrintAdapter`, and `PdfDocumentProcessor` edge cases where JVM-testable.
