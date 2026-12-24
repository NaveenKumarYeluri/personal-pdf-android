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

## Audited Code Areas (Up to `deeb01a`)
- `ui/PdfSuiteApp.kt`: Navigation drawer close/Back/header/tabs, `SelectedOverlayBar`, `HomeWelcomeView` recents header, `SearchTopPanel`, `FloatingPageZoomPill`, Add/Rename Bookmark dialogs.
- `ui/PdfSuiteViewModel.kt`: `selectTool`/`selectStamp`/`selectSignatureForPlacement`, `closeDocument`, `runSearch`, `undo`/`redo`, `eraseNear`, `rotateSelectedOverlay`, `deleteSelectedOverlay`, `updateSelectedOverlayProperties`, `addCustomBookmark`/`clearCustomBookmarks`, `applyPageOperations`, `applyWatermark`, `applyBatesNumbering`, `updateMetadata`, `updateFormFields`, `encryptAndExportPdf`, `exportCurrentPagePng`, `exportAllPagesPngZip`, `saveUnencryptedCopy`, `extractPagesAsNewPdf`, `splitDocument`, `extractAllTextPreview`, `saveExtractedTextAsTxt`, `shareExtractedText`, `shareAnnotationsSummary`, `prepareSaveToSourceOrPrompt`, `writePendingFileToUri`, `clearPendingCreateDoc`, `triggerSaveSplitFile`, `dismissSplitResults`, `loadRecentDocuments`, `clearRecentDocuments`.
- `ui/components/SignatureStudioDialog.kt`: Draw tab (Undo/Redo/Clear/Save/hint), Type tab (trim/clear), Upload tab (loading state/threshold presets).
- `ui/components/OrganizerDialog.kt`: Header (`hasChanges`, `Modified`), Move edge guards, Rotate 180°, Extract/Delete counts, Reset/Apply guards.
- `ui/components/ToolSheetsAndDialogs.kt`: `WatermarkDialog`, `BatesNumberingDialog`, `SplitDialog`, `SplitResultsDialog`, `MergeDialog`, `ProtectPdfDialog`, `MetadataDialog`, `FormFillerDialog`, `FloatingTextDialog`, `StickyNoteDialog`, `CustomStampDialog`, `ExtractTextDialog`, `PageJumpDialog`, `DocumentLinksDialog`, `AboutDialog`, `OverlayPropertiesDialog`.
- `model/PdfModels.kt`: `DocumentAnnotationState` (`countOnPage`, `summaryItems`, `formatSummaryReport`).
- `pdf/PdfCoordinateMapper.kt`, `pdf/PdfFileNames.kt`, `pdf/PdfOutlineHelper.kt`.
- `pdf/PdfRenderManager.kt` (`openDocument`, `close`, LRU cache, OOM fallback).
- `pdf/PdfPrintAdapter.kt` (`onLayout`, `onWrite`, `onFinish`, `startPrintJob`).
- `MainActivity.kt` (`ACTION_NEW_BLANK`, `ACTION_OPEN_SAMPLE`, `ACTION_VIEW`, `ACTION_SEND`, `ACTION_SEND_MULTIPLE`).

## Not Yet Audited (Good Next Targets)
- `pdf/PdfDocumentProcessor.kt` (burn/flatten, organize, split, merge, watermark, Bates, encrypt, PNG/ZIP export, sample PDF generation).
- `pdf/SignatureProcessor.kt` (adaptive background removal edge cases, saved signature cleanup).
- `pdf/PdfTextExtractor.kt` (text extraction word grouping / rotated pages) & `pdf/LigatureHealer.kt`.
- `ui/components/PdfPageCanvas.kt` (touch/stylus gesture edge cases, pinch-zoom pan clamping, overlay drag/resize).
- `ui/theme/PdfTheme.kt` (dynamic/dark contrast checks).

## Planned Bugs & Features (To Do)

### Candidate Bug Fixes & Hardening (To Verify in Unaudited Files)
- [ ] `PdfDocumentProcessor.kt`: audit temp-file cleanup and stream closing on failure across burn/flatten, organize, split, merge, watermark, Bates, encrypt, and PNG/ZIP export.
- [ ] `SignatureProcessor.kt`: check adaptive background removal edge cases (all-white/all-black/transparent images) and `saveSignature`/`deleteSignature` error handling.
- [ ] `PdfTextExtractor.kt` / `LigatureHealer.kt`: check rotated page word bounding boxes, multi-column ordering, and uncommon ligature edge cases.
- [ ] `PdfPageCanvas.kt`: check pinch-zoom pan clamping, rotated overlay hit-testing, and drag/resize gesture cancellation cleanly releasing snapshots.
- [ ] `PdfTheme.kt`: verify contrast ratios for light/dark themes and all 7 accent presets.
- [x] `PdfRenderManager.kt`: audited and hardened `close()` `docVersion` bump (`d268d06`) and atomic `openDocument()` commit (`e52ce9d`).
- [x] `PdfPrintAdapter.kt`: audited and fixed `layoutChanged` flag (`9cc0025`).
- [x] `MainActivity.kt`: audited `ACTION_VIEW` / `ACTION_SEND` and added `ACTION_SEND_MULTIPLE` (`c912dee`).

### Planned Features (Not Yet Added)
- [ ] **Page Rotation / Mirror Preview**: instant visual preview before committing rotation/reorganization changes.
- [ ] **Text Search History**: remember recent search queries with quick-pick chips and clear action.
- [ ] **Duplicate / Save Copy from Home Recents**: quick overflow menu on recent document cards (open, copy name, remove).
- [x] **Batch Annotation Filter**: filter chips added in drawer **Notes** tab (`20e58fc`).
- [ ] **Custom Stamp Library**: persist user-created custom stamp labels so favorites stay available across sessions.
- [ ] **Resume Toast "Start from 1" Action**: `"Resumed at page N"` snackbar already exists; optionally add a `"Start from 1"` snackbar action button.
- [ ] **Print Page Range Option**: allow printing a specific page range instead of `PageRange.ALL_PAGES` in `PdfPrintAdapter`.
- [x] **Export Single Page as PDF**: **Export PDF** quick action added in Organize sheet (`d068446`).
- [ ] **Document Thumbnail Caching**: persist small cover thumbnails for Recent Documents cards on the home screen.
- [ ] **Unit Tests for Unaudited Helpers**: expand tests covering `SignatureProcessor`, `PdfPrintAdapter`, and `PdfDocumentProcessor` edge cases where JVM-testable.
