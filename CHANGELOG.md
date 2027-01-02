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
- `65b1ba9` — Skip no-op undo snapshots on `bringSelectedToFront()` and `sendSelectedToBack()` when z-order does not change.
- `1613c4c` — Respect `locked` state inside `deleteAnnotationById()` (matching `deleteSelectedOverlay()`).
- `c7479fd` — Skip no-op undo snapshots in `saveStickyNote()` when the note is unchanged.
- `b26e377` — Skip no-op undo snapshots in `saveFloatingTextBox()` when the text box is unchanged.
- `d949e7f` — Sync `HIGHLIGHT_TEXT` opacity with `highlighterOpacity` in `PdfSuiteViewModel.updateOpacity()` and `AnnotateBottomSheet` (matching `highlighterColorArgb`).
- `1700d61` — Confirm **Clear All** from `AnnotateBottomSheet` when 3+ pending annotations exist (matching the drawer **Notes** tab).
- `4ada154` — Block z-order changes (`bringSelectedToFront`/`sendSelectedToBack`) when an overlay is locked and disable **Bring Front** / **Send Back** in `OverlayPropertiesDialog`.
- `5e08753` — Coerce `AnnotateBottomSheet` stroke width and opacity sliders into their valid `valueRange`s.
- `fcf7155` — Coerce `OverlayPropertiesDialog` opacity and stroke width sliders into their valid `valueRange`s.

### Signature Studio
- `3078e69` — Trim typed signature text before rendering preview.
- `af66bc9` — Separate Draw tab **Undo / Redo / Clear** row from a full-width **Save & Place** button to avoid crowding on narrow phones.
- `7685ced` — Show a loading indicator (`CircularProgressIndicator`) and disable **Save & Place** while extracting uploaded signature ink.
- `1f87270` — Include `REJECTED`, `FINAL`, and `VOID` in `saveCustomStampLabel()` built-in deduplication so built-in stamps aren't saved as custom stamps.
- `25e4a97` — Match active stamp presets case-insensitively in `SignEditBottomSheet`.
- `4d9b9c4` — Delete partial file when `SignatureProcessor.saveSignature()` fails or `compress()` returns `false`, and skip 0-byte PNGs in `listSavedSignatures()`.
- `baac3ce` — Recycle intermediate `scaled`, `argb`, and `outBitmap` bitmaps safely (`!== source && !== returned`) in `SignatureProcessor.extractSignatureInk()`.

### Bookmarks & Outline
- `e55f124` — Keep custom bookmarks sorted by `pageIndex` when adding bookmarks.
- `bd98171` — Remap `customBookmarks` via `PdfOutlineHelper.remapForOperations()` across page operations instead of wiping them.
- `b831891` — Preserve `customBookmarks` when applying watermark, Bates numbering, or saving to source.
- `396a6ea` — Preserve `customBookmarks` on Save As (`writePendingFileToUri()`).
- `45441e1` — Skip no-op bookmark rename and toast in `renameCustomBookmark()` when title is unchanged.

### Navigation, Search, Text & Ranges
- `68d91a8` — Guard integer overflow with `toIntOrNull()` and clarify single-page out-of-range error messages in `PdfCoordinateMapper.parsePageRanges()`, covered by `PdfCoordinateMapperTest`.
- `81b8812` — Clear stale `searchQuery` in `closeDocument()`.
- `ee5552f` — Return empty preview in `extractAllTextPreview()` when all pages are blank so header-only strings do not enable Copy/Save/Share.
- `86bf380` — Show `isError` and `"Enter a page between 1 and N"` supporting text in `PageJumpDialog` for out-of-range inputs.
- `62a14f6` — Exclude C1 control characters (`0x7F..0x9F`) and drop soft hyphens (`0xAD`) in `LigatureHealer.toWinAnsiSafe()`, covered by `LigatureHealerTest`.
- `1bbe81a` — Initialize `maxX`/`maxY` to `-Float.MAX_VALUE` instead of positive `Float.MIN_VALUE` in `PageWordCollectorStripper.writeString()` so words with negative coordinates on offset/cropped PDFs are not dropped.
- `3dc6d79` — Split words only on actual whitespace (`ch.isNotEmpty() && ch.all(Char::isWhitespace)`) in `PageWordCollectorStripper.writeString()` instead of `"".isBlank()`.
- `d89317d` — Guard `adjustZoom()` against `NaN` and `Infinity` (`if (!newZoom.isFinite()) return`).
- `03b988c` — Guard pinch-to-zoom `event.calculateZoom()` against `NaN`/`Infinity`/`<= 0f` when pointers overlap.
- `fb36f29` — Rethrow `CancellationException` in `PdfSuiteViewModel.runBusy()` instead of swallowing cancellation as an error snackbar.
- `ab0f5d4` — Add missing `PrintPageRangeDialog` (`PdfSuiteApp.kt`) and `PdfCoordinateMapper` (`PdfSuiteViewModel.kt`) imports to fix CI run `51700779982`.
- `85d9018` — Clear `scrollToPageEvent` in `closeDocument()` so a pending scroll cannot fire on a newly opened PDF.
- `ef10fad` — Restore **Read** bottom tab highlight when dismissing Annotate/Sign/Tools sheets while still in `READ` mode.
- `89446a5` — Show `(Read-only)` label and muted text color on disabled checkboxes in `FormFillerDialog`.
- `79aaf23` — Rename duplicate `buildRotatePageOps_appliesDeltaOnlyToTargetPage()` test method in `PdfOutlineHelperTest.kt` (fixes CI run `51865376692`).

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
- `4ffbcd6` — Replace internal temp filename with `"Password-protected PDF (#N)"` in `PdfDocumentProcessor.mergePdfFiles()`.
- `4f4d59d` — Fall back to `"CONFIDENTIAL"` in `PdfDocumentProcessor.applyWatermark()` if WinAnsi sanitization leaves the text blank (e.g., emoji/non-Latin-only input).
- `2076285` — Fall back to page number in `PdfDocumentProcessor.applyBatesNumbering()` if WinAnsi sanitization leaves the label blank.
- `267f039` — Add `PdfRenderManager.withPdfRenderer()` / `renderPageFromRenderer()` and reuse a single `PdfRenderer` handle in `exportAllPagesToPngZip()`.
- `98f8fde` — Reuse a single `PdfRenderer` handle across all redacted pages in `PdfDocumentProcessor.flattenRedactedPages()`.
- `e99b7ee` — Fall back to `"APPROVED"` in `PdfDocumentProcessor.drawStampOrSignature()` if WinAnsi sanitization leaves a text stamp blank.
- `303b487` — Auto-fit long text stamp labels inside their border rectangle (`maxTw = visW * 0.88f`) when exporting PDFs.

### Canvas & Touch Gestures
- `db2e845` — Add `pad = 0.02f` touch padding for `shapes` in `PdfPageCanvas.hitTestOverlays()` so thin horizontal/vertical lines and arrows are easy to select on touchscreens.
- `74020b3` — Include `boxWidthPx, boxHeightPx` in overlay drag/resize `pointerInput` keys so dragging/resizing stays accurate after zooming.
- `b9f7726` — Use density-aware `iconSize.roundToPx()` instead of hardcoded `40` px when clamping sticky note icons inside page bounds.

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

### Print Current Page, Safety Guards & Contrast
- `e61c558` — Add `printCurrentPage()` and **Print Current Page** option in the Tools Hub bottom sheet (renders a single-page PDF and deletes it on finish).
- `78f093f` — Add a confirmation dialog before **Clear All** in the drawer **Notes** tab when 3 or more pending annotations exist.
- `9da1d6a` — Add **Reset** button and unchanged **Apply Fields** guard in `FormFillerDialog`.
- `0aac964` — Add **Clear** button in `MetadataDialog` to strip document properties in one tap.
- `e84b225` — Set explicit dark-mode `onError` (`#450A0A`) and dark `onPrimary` (`#0F172A`) for `AccentPreset.AMBER` in `PdfTheme.kt`.

### Print Range, Forms Feedback, Recents Resume, Organizer & Tests
- `ddf8306` — Add `PrintPageRangeDialog` (with **Current / First Half / All** presets, live unique-page validation, and `ImeAction.Done`) and `PdfSuiteViewModel.printPageRange()`.
- `9d44160` — Return skipped field count from `PdfDocumentProcessor.updateFormFields()` and display `"Form fields updated (N skipped)."` when any field fails or is missing.
- `c6526dc` — Show saved last-page indicator (`"• p. N"`) on `HomeWelcomeView` Recent Documents cards via `getSavedLastPageForUri()`.
- `f25858e` — Add **Reset Rotations** chip in `OrganizerDialog` whenever any page has a non-zero rotation delta.
- `26f4596` — Add unit tests for `PdfTextSearch` plain-text fallback ellipsis snippet and `DocumentAnnotationState.reorderZOrder` single-item / missing-ID no-ops.

### Rotated Hit-Testing, Redo Button, Filters, Organizer, Reading Time & Tests
- `203be68` — Support aspect-corrected rotated hit-testing for rotated stamps and signatures in `PdfPageCanvas.hitTestOverlays()`.
- `f495c64` — Show **Redo** icon button directly in `TopAppBar` when `viewModel.canRedo` is true.
- `fa5b30d` — Add **Clear Filter** button in the empty Recent Documents filter state.
- `68b78cc` — Add **Show All** button in the empty drawer **Notes** filter state.
- `328bccb` — Add a live search filter bar in the drawer **Outline** tab when 6+ outline/bookmark items exist.
- `cacdabe` — Show Outline item count (`Outline (N)`) on the sidebar tab matching `Notes (N)`.
- `51151aa` — Add a live search filter bar in `FormFillerDialog` when 6+ AcroForm fields exist (preserving backing field indices).
- `0b62d42` — Add **Select Rotated** chip in `OrganizerDialog` whenever any page has a non-zero rotation delta.
- `a407a3b` — Add `DocumentTextStats.estimatedReadingMinutes` (200 wpm) and display `"• ~N min read"` in `MetadataDialog`.
- `69568e6` — Add unit tests for `DocumentTextStats.estimatedReadingMinutes` and `PdfOutlineHelper.buildRotatePageOps()`.

### Stamp Access, Active Color Dot, Fullscreen Paging, Overflow Actions, Presets & Tests
- `de74398` — Show saved custom stamp labels directly inside `SignEditBottomSheet`.
- `e1056a3` — Show active ink/highlight/stamp color dot inside `ActiveToolBanner`.
- `148e9ac` — Add **Prev / Next** page buttons inside the Fullscreen Reader pill.
- `bbc07b5` — Add **Bookmark This Page** action inside the `TopAppBar` overflow menu.
- `0f6cee6` — Add **Reset Zoom** action inside the `TopAppBar` overflow menu when zoomed.
- `1192714` — Show editable and read-only field counts in `FormFillerDialog` when read-only fields exist.
- `22c8313` — Add **Second Half** and **Last (N)** quick range presets to `PrintPageRangeDialog` for 3+ page PDFs.
- `b353a94` — Add confirmation dialog before clearing 4+ recent documents and saved reading positions.
- `4fe6c5c` — Show blank page count (`• N blank`) in the `OrganizerDialog` header when blank pages are inserted.
- `134b0bc` — Add unit tests for `PageOperation.displayLabel()` and `PageInfo.aspectRatio` clamping in `DocumentAnnotationStateTest.kt`.

### 10 Hardening Bug Fixes & 10 Milestone Features (`MS-001`, `MS-004`, `MS-005`, `MS-008`, `MS-012`, `MS-023`, `MS-028`, `MS-033`, `MS-034`, `MS-035`)
**Bug Fixes:**
- `c1ab261` — Clamp `overlapStart` strictly below word length in `PdfTextSearch` so `coerceIn(overlapStart + 1, wordLen)` cannot throw `IllegalArgumentException`.
- `d4e3801` — Guard `resizeOverlayBy` `coerceIn` bounds near right/bottom page edges (`minRight`/`minBottom` capped at `0.99f`).
- `35a2932` — Clamp `pageIndex` in `addCustomBookmark()` before formatting the default title and snackbar message.
- `f615918` — Rethrow `CancellationException` and call `clearPendingCreateDoc()` on save fallback in `prepareSaveToSourceOrPrompt()`.
- `3e8d481` — Call `clearPendingCreateDoc()` before overwriting `pendingSaveFileForCreateDoc` in `prepareSaveAsPrompt()`.
- `67f7340` — Rethrow `CancellationException` and guard `FileProvider.getUriForFile()` in `shareSingleFile()`.
- `bc57265` — Make `reloadWorkingFile()` delete temp files and throw on non-`Success` inspect results; clear `annotations`/`undoStack`/`redoStack`/`selectedOverlayId` only *after* `reloadWorkingFile()` succeeds (and finalize pending state cleanly in `writePendingFileToUri()`).
- `cd3f337` — Deduplicate `customBookmarks` against existing `outline` when merging for save (`mergedOutlineForSave()`) so repeated saves never duplicate bookmarks while leaving `customBookmarks` intact.
- `8efc765` — Delete any replaced `pendingPasswordFile` when opening another encrypted PDF in `loadLocalPdf()`.
- `4cfc84d` — Guard `exportCurrentPagePng()`, `shareCurrentPagePng()`, and `exportAllPagesPngZip()` when `pages` is empty.

**Features (from [MILESTONES.md](MILESTONES.md)):**
- `3a7885e` — **`MS-035`** Show action label feedback (`"Undid: ..."`, `"Redid: ..."`) via `DocumentAnnotationState.describeDeltaFrom()`.
- `499a041` — **`MS-033`** Add per-card overflow menu (`Open`, `Copy Name`, `Copy URI`, `Remove`) on Home Recent Documents cards.
- `7017e28` — **`MS-005`** Add **Reload from Source** action in `TopAppBar` overflow menu with unsaved-changes confirmation dialog.
- `1485497` — **`MS-004`** Persist default `PageFitMode` (`Fit Width`, `Fit Page`, `100%`) in `SharedPreferences` and expose chips in the drawer **Theme** tab.
- `ef216d5` — **`MS-001`** Add searchable **Quick Commands** palette dialog (`CommandPaletteDialog`) accessible from the `TopAppBar` overflow menu.
- `e7ba286` — **`MS-012`** Add `ReviewStatus` (`None`, `Accepted`, `Rejected`, `Cancelled`, `Completed`) to Sticky Notes with status chips in `StickyNoteDialog` and status filter chips in the drawer **Notes** tab.
- `7e9ca84` — **`MS-028`** Add **Security & Permissions** inspector dialog (`SecurityInfoDialog`) capturing encryption filter/key length/version and `AccessPermission` flags before unlocking.
- `1559653` — **`MS-023`** Parse AcroForm `isRequired` and PDF defaults (`COSName.DV`), highlight empty required fields, show empty-required counts, and add **Defaults** reset button in `FormFillerDialog`.
- `7781eca` — **`MS-034`** Export and restore app settings (theme, accent, night mode, keep-screen-on, page fit mode, custom stamps, search history) as JSON via SAF.
- `05c3026` — **`MS-008`** Add **Sanitize Document** dialog (`SanitizeDocumentDialog`) and `PdfDocumentProcessor.sanitizeDocument()` stripping metadata/XMP, JavaScript/OpenActions/AA triggers (via `COSName.removeItem`), embedded attachments, and optional annotations.

### CI Build Fix, 10 Bug Fixes & 10 Milestone Features (`MS-003`, `MS-011`, `MS-015`, `MS-016`, `MS-017`, `MS-020`, `MS-024`, `MS-026`, `MS-029`, `MS-032`)
**Bug Fixes (including CI run `52187796027` fix):**
- `4634371` — Recycle uncropped bitmap in `SignatureProcessor.renderTypedSignature()` when `cropTransparentBounds()` allocates a new bitmap.
- `f2d09a2` — Check `scaled.compress()` return value in `PdfSuiteViewModel.prepareImageForPlacement()` so failed PNG encodes throw and clean up.
- `e950ce1` — Remove `statusFilter!!` force-unwrap in drawer **Notes** empty state (`PdfSuiteApp.kt`).
- `10404a2` — Remove `workingPdfFile.parentFile!!` force-unwraps in `exportPageToPng()` and `exportAllPagesToPngZip()`.
- `d7808c9` — Recycle uncropped bitmap in `SignatureProcessor.renderDrawnSignature()` when `cropTransparentBounds()` allocates a new bitmap.
- `f1d8d17` — Persist `StickyNoteItem.reviewStatus` via PDF `/State` and `/StateModel` (`"Review"`) dictionary entries in `addStickyNoteAnnotation()`.
- `97cf4e2` — Remove `workingFile!!` force-unwrap in `mergePdfUris()`.
- `18991ce` — Remove `selectedOverlayId!!` force-unwraps in `undo()`, `redo()`, and `eraseNear()`.
- `53d20c4` — **CI fix** (`52187796027`): replace `buildList` with `mutableListOf<String>()` in `importSettingsBackup()` to resolve Kotlin 2.5 `BUILDER_INFERENCE_STUB_RECEIVER` error; also ignore blank sticky notes in `saveStickyNote()`.
- `0ec2972` — Clamp `halfW`/`halfH` safely in `placeStampAt()` before center `coerceIn`.

**Features (from [MILESTONES.md](MILESTONES.md)):**
- `a59e8a1` — **`MS-003`** Parse `PDPageLabels` and display logical PDF page labels in `TopAppBar`, `FloatingPageZoomPill`, and drawer `Pages` thumbnails.
- `b4587c8` — **`MS-011`** Add threaded comment replies (`NoteReply`) to `StickyNoteItem`, `StickyNoteDialog`, Notes summary titles, and exported summary reports.
- `9eca353` — **`MS-020`** Export and import AcroForm field data as JSON via SAF (`FormFillerDialog`).
- `0532d08` — **`MS-016`** Add **Page Boxes Inspector** dialog (`MediaBox`, `CropBox`, `BleedBox`, `TrimBox`, `ArtBox` in `pt`/`mm`/`in`).
- `c10f374` — **`MS-015`** Add **Crop Pages** dialog with margin inputs, `18/36/72 pt` presets, Current/All scope, and **Reset Box** (`MediaBox`).
- `b20bd16` — **`MS-017`** Add **Resize / Scale Pages** dialog normalizing pages to `A4`, `Letter`, `Legal`, or `A5` via `LayerUtility` with aspect-fit centering.
- `be09575` — **`MS-024`** Add **Search & Redact** pattern finder dialog (`Emails`, `Phones`, `URLs`, `SSN`, `Cards`, or custom regex) calling `PdfTextSearch.searchRegexPages()`.
- `074c895` — **`MS-026`** Add **Digital Signatures (`/Sig`)** inspector dialog showing signer, reason, location, date, contact info, handler, and byte range.
- `84e153c` — **`MS-029`** Add **Compare Two PDFs** text diff dialog (`Same`/`Changed`/`Only in A`/`Only in B` counts, filter chips, snippets, and jump-to-page).
- `07179cd` — **`MS-032`** Persist SHA-256-keyed cover thumbnails in `filesDir/recent_thumbs` for Home Recent Documents cards (cleaned up on remove/clear).

### 10 Bug Fixes & 10 Milestone Features (`MS-002`, `MS-006`, `MS-007`, `MS-009`, `MS-010`, `MS-013`, `MS-014`, `MS-018`, `MS-019`, `MS-021`)
*(Following green CI build `52189872024` at `23a03ec` `fix(build): rename setPageFitMode to updatePageFitMode to resolve JVM clash`.)*

**Bug Fixes:**
- `ea7f25f` — Exclude literal `?` from the greedy `LigatureHealer` fallback rule (`([a-zA-Z])bad([a-zA-Z]) -> $1t$2`) so `"what?no"` / `"is?it"` isn't corrupted.
- `86d84a7` — Remove `range!!` force-unwrap inside `PdfCoordinateMapper.parsePageRanges()`.
- `53842ee` — Guard `cacheRecentCoverThumbnail()` when the working PDF file is missing/empty before rendering.
- `5c2eabb` — Guard `PdfDocumentProcessor.cropPages()` when `doc.numberOfPages <= 0`.
- `f608c5c` — Migrate deprecated `Icons.Filled.Comment` to `Icons.AutoMirrored.Filled.Comment` in `PdfSuiteApp.kt` and `PdfPageCanvas.kt`.
- `a19f54f` — Migrate deprecated `Icons.Filled.Comment` and `Icons.Filled.TextSnippet` to `Icons.AutoMirrored.Filled.*` in `ToolSheetsAndDialogs.kt`.
- `0e21beb` — Guard `PdfDocumentProcessor.inspectPageBoxes()` when `doc.numberOfPages <= 0`.
- `539d696` — Guard `PdfDocumentProcessor.writeOutlineTree()` when `doc.numberOfPages <= 0`.
- `8dec76a` — Skip redundant full-PDF temp copy in `exportPageToPng()` and `exportAllPagesToPngZip()` when no pending annotations exist.
- `d1fe62c` — Replace deprecated `AccessPermission.setCanPrintDegraded()` with `setCanPrintFaithful()` in `encryptPdfAes256()`.

**Features (from [MILESTONES.md](MILESTONES.md)):**
- `9738c8c` — **`MS-002`** Add **Two-Up Spread View** mode with separate centered Cover Page toggle (persisted in `SharedPreferences` & drawer **Theme** tab + Quick Commands).
- `0894ae1` — **`MS-006`** Add **PDF Layers (OCG)** dialog (`LayersDialog`) to inspect and toggle `PDOptionalContentProperties` layer visibility with live re-render.
- `f35c8f8` — **`MS-007`** Add **Embedded Attachments** manager (`AttachmentsDialog`) supporting list, attach (SAF), extract/save (SAF), and delete (with nested name tree walk).
- `2d0527b` — **`MS-009`** Add opt-in **Incremental Save Mode** toggle (`PDDocument.saveIncremental()`) with safe fallback to full rewrite in `updateMetadata()`.
- `f0442a4` — **`MS-010`** Add **Optimize / Compress PDF** dialog (`OptimizePdfDialog`) downsampling oversized opaque embedded images via `JPEGFactory` with before/after size feedback.
- `51fdbad` — **`MS-013`** Write explicit `/AP` appearance streams (`PDAppearanceDictionary` + `PDAppearanceStream`) for exported sticky note `PDAnnotationText` annotations.
- `93627f4` — **`MS-014`** Add full **Outline Tree Editor** dialog (`OutlineEditorDialog`) to add, rename, adjust target page, indent/outdent (`1..6`), reorder, and delete outline items.
- `d3554da` — **`MS-018`** Add **Booklet & N-Up Imposition** export (`ImpositionDialog`: `2-Up`, `4-Up`, folded `Booklet`) via `LayerUtility.importPageAsForm`.
- `99d6378` — **`MS-019`** Add **Mirror / Flip Pages** dialog (`MirrorPagesDialog`) with horizontal/vertical vector transform and Current/All scope.
- `2b7df1d` — **`MS-021`** Add **Form Field Properties** inspector & editor (`FormFieldPropertiesDialog`) for tooltip (`/TU`), required, read-only, max length, and choice options.

### 10 Bug Fixes & 10 Features (`MS-022`, `MS-025`, `MS-027`, `MS-031`, `MS-037`..`MS-042`)
*(Following green CI runs `52474748112` at `37252c0` and `52477036228` at `e5f8ada`.)*

**Bug Fixes:**
- `e4d0092` — Clear stale preview/editor dialog states (`pageBoxesPreview`, `digitalSignaturesPreview`, `compareReport`, `ocgLayersPreview`, `attachmentsPreview`, `extractedTextPreview`, note/text editors) in `closeDocument()`.
- `735ee3d` — Account for page rotation (`90°`/`270°`) when mirroring horizontally or vertically in `PdfDocumentProcessor.mirrorPages()`.
- `6171fa0` — Clear stale preview/editor dialog states in `loadLocalPdf()` when switching PDFs.
- `53e2cdb` — Orient rotated pages upright inside `2-Up`, `4-Up`, and `Booklet` imposition cells using 3-arg `Matrix.getRotateInstance(theta, 0f, 0f)`.
- `4d29def` — Enforce a 25 MB streaming size cap in `attachFileFromUri()` to prevent OOM on huge SAF files.
- `8047196` — Report honestly in `applyOptimizePdf()` when images were already compact and file size did not shrink.
- `efafb57` — Match PDF export stamp `fontSizePt` upper bound (`72f`) to the UI slider range.
- `f1dec33` — Delete partial `outputFile` if `PdfDocumentProcessor.extractAttachment()` fails mid-stream.
- `5ff3cb5` — Sync `two_up_mode`, `two_up_cover_page`, and `save_incremental_mode` in JSON settings backup/restore and `resetReadingPreferences()`.
- `0ca4e1a` — Include `viewModel.saveIncrementalMode` in `hasCustomPrefs` in the drawer **Theme** tab.

**Features (from [MILESTONES.md](MILESTONES.md)):**
- `3d3d377` — **`MS-022`** Add **Interactive Form Authoring** (`AddFormFieldDialog` + `addAcroFormField()`) to add new Text or CheckBox AcroForm fields onto any page.
- `20e9a1e` — **`MS-025`** Add **Find & Replace Text** overlay dialog (`FindReplaceDialog`) covering matches with whiteout and Helvetica replacement text overlays (undoable).
- `23a5e5f` — **`MS-027`** Add **Local PKCS#12 (`.pfx` / `.p12`) Digital Signing** (`PdfDigitalSigner.kt` + `SignPdfPkcs12Dialog`) using bundled BouncyCastle 1.87 + `addSignature()` / `saveIncremental()`.
- `29ae826` — **`MS-031`** Add **Calibrated 2D Measurements** dialog (`MeasureDialog` + `computeShapeMeasurements()`) calculating distances/perimeters/areas from drawn shapes with CSV export via SAF.
- `bcb8529` — **`MS-037`** Add **Header & Footer** generator dialog (`HeaderFooterDialog`) with Left/Center/Right slots and `{page}`, `{total}`, `{date}`, `{title}` placeholders.
- `f46a658` — **`MS-038`** Add **Reset to Page 1** action in Home Recent Documents card overflow menus when a saved resume page exists.
- `e54270a` — **`MS-039`** Add **Contact Sheet (`3×4`) PDF** export (`exportContactSheetPdf()`) generating labeled thumbnail overview sheets via SAF.
- `8b78d63` — **`MS-040`** Add **Copy Summary** icon button inside the drawer **Notes** tab header beside Share.
- `c133ea7` — **`MS-041`** Add **Zoom Presets** dialog (`60%–300%` slider + preset chips) accessible from overflow menu and Quick Commands.
- `cbb0265` — **`MS-042`** Add **Delete Pages by Range** dialog (`DeletePagesRangeDialog`) with live remaining-page count validation and bookmark remapping.

### 10 Bug Fixes & 10 Features (`MS-043`..`MS-052`)

**Bug Fixes:**
- `22a88c9` — Zero the PKCS#12 password `CharArray` after loading the keystore in `PdfDigitalSigner.kt`.
- `2ae2764` — Include `currentPageIndex`, `twoUpMode`, and `isDirty` in Quick Commands palette `remember` keys in `PdfSuiteApp.kt`.
- `7078885` — Guard `Select All` / `Deselect` label and toggle in `OrganizerDialog.kt` when the page list is empty.
- `a1c0e78` — Add a password visibility toggle icon button to `SignPdfPkcs12Dialog` in `ToolSheetsAndDialogs.kt`.
- `bcc8282` — Parse escaped commas properly when extracting the X.500 `CN` in `PdfDigitalSigner.kt`.
- `81b07c0` — Shift newly authored AcroForm fields into the next column after 10 stacked fields in `PdfDocumentProcessor.kt`.
- `71c0550` — CSV-escape unit and label cells when exporting measurements in `PdfSuiteViewModel.kt`.
- `7131452` — Pad Find & Replace whiteout boxes proportionally and guard box bounds in `PdfSuiteViewModel.kt`.
- `be2dd1e` — Skip writing an intermediate temp file when burning annotations without redactions, and truncate overly long header/footer text with `...` to fit slot width in `PdfDocumentProcessor.kt`.
- `1cdf36f` — Support IME **Done** submit inside `DeletePagesRangeDialog` in `ToolSheetsAndDialogs.kt`.
- `50b5337` — Restore `@OptIn(ExperimentalLayoutApi::class)` and `@Suppress("DEPRECATION")` onto `WatermarkDialog` after inserting `PageBackgroundDialog` in `ToolSheetsAndDialogs.kt`.

**Features (from [MILESTONES.md](MILESTONES.md)):**
- `63d684f` — **`MS-043`** Add **Extract Odd** and **Extract Even** quick exports (`extractParityPagesAsPdf()`).
- `ec5d7fd` — **`MS-044`** Show line count and estimated reading time in `ExtractTextDialog`.
- `abe8f46` — **`MS-045`** Add **Rotate Multiple Pages** (`All` / `Odd` / `Even`) dialog (`RotateAllPagesDialog` + `rotatePagesByScope()`).
- `c3fe81e` — **`MS-046`** Add one-tap **Reverse Page Order** action (`reversePageOrder()`).
- `a720727` — **`MS-047`** Add **Export Grayscale PDF** (`exportGrayscalePdf()`) via zero-saturation `ColorMatrix` rendering for B&W printing.
- `35c8782` — **`MS-048`** Add unit tests in `DocumentAnnotationStateTest.kt` for `PageInfo.displayLabel()`, `describeDeltaFrom()`, `computeShapeMeasurements()`, `HeaderFooterConfig`/`SanitizeOptions` flags, and review status/replies in `formatSummaryReport()`.
- `2fe29f6` — **`MS-049`** Add **Copy File Info** action to the `TopAppBar` overflow menu.
- `ed61eca` — **`MS-050`** Add **Copy** button to the drawer **Outline** header to copy combined TOC items as indented plain text.
- `03df5fd` — **`MS-051`** Add **Page Background Tint** dialog (`PageBackgroundDialog` + `applyPageBackground()`) using `PDPageContentStream.AppendMode.PREPEND`.
- `51ff0f6` — **`MS-052`** Add date-stamped quick presets (`Today`, `APPROVED + Date`, `RECEIVED + Date`, `PAID + Date`) to `CustomStampDialog`.

### 10 Bug Fixes & 10 Features (`MS-053`..`MS-062`)

**Bug Fixes:**
- `bff59ab` — Keep the original image XObject in `optimizePdfImages()` when the re-encoded JPEG stream is larger (`PdfDocumentProcessor.kt`).
- `7566fd4` — Collapse repeated whitespace and NBSP characters in `PdfTextSearch` snippets (`PdfTextExtractor.kt`).
- `c31f95c` — Add `OutOfMemoryError` half-resolution fallback inside `PdfRenderManager.renderPageFromRenderer()`.
- `9d02b1a` — Clear `cancellationSignal?.setOnCancelListener(null)` when `PdfPrintAdapter.onWrite()` exits.
- `a9468b0` — Set `acroForm.needAppearances = true` when authoring new AcroForm fields in `addAcroFormField()`.
- `49241f3` — Split words on `\u00A0` (NBSP) as well as `Char::isWhitespace` in `PageWordCollectorStripper.writeString()`.
- `b8a9940` — Validate `HeaderFooterDialog` font size input (`7..24 pt`) with inline error text and disable **Apply** when out of range.
- `0af1c2b` — Stream-cap reads with `readBoundedBytes()` in `importSettingsBackup()`, `importFormDataJson()`, and `signPdfWithPkcs12()` to avoid unbounded `readBytes()` OOMs.
- `56a362c` — Only increment `removedCount` for metadata in `sanitizeDocument()` when metadata fields or XMP were actually present.
- `c2b59d4` — Sanitize `PDTextField` (and fallback field) values with `LigatureHealer.toWinAnsiSafe()` inside `updateFormFields()`.
- `125a81a` — Add missing `AssistChip` and `LinearProgressIndicator` Material 3 imports in `ToolSheetsAndDialogs.kt`.

**Features (from [MILESTONES.md](MILESTONES.md)):**
- `eb4d330` — **`MS-053`** Add **Remove Blank Pages** detector and cleanup (`findBlankPageIndices()` + `removeBlankPages()`).
- `e282b74` — **`MS-054`** Add **Export Markdown (`.md`)** action (`saveExtractedTextAsMarkdown()`) in `ExtractTextDialog`.
- `02ae1a4` — **`MS-055`** Add **Insert Blank Page at Start** and **Insert Blank Page at End** Quick Commands.
- `86005d8` — **`MS-056`** Add **Document Statistics** dialog (`DocumentStatsDialog`) with **Copy** button in overflow menu and Quick Commands.
- `9538c09` — **`MS-057`** Add **Landscape** and **Portrait** orientation selection chips inside `OrganizerDialog`.
- `704c20d` — **`MS-058`** Add live **Password Strength Meter** (`Weak`/`Fair`/`Strong`/`Very Strong`) inside `ProtectPdfDialog`.
- `42a5dfd` — **`MS-059`** Add **Export Page Range as PDF** dialog (`ExportRangeDialog` + `exportPageRangeAsPdf()`).
- `b3a39cf` — **`MS-060`** Add toggleable **Top-10 Word Frequency** chips inside `ExtractTextDialog`.
- `9f73a17` — **`MS-061`** Add **`P.N Only`** current-page filter chip inside the drawer **Notes** tab.
- `4648077` — **`MS-062`** Add unit tests for NBSP normalization, snippet whitespace collapse, and `searchRegexPages()` email matching.

### 10 Bug Fixes & 10 Features (`MS-063`..`MS-072`)
*(Following green CI run `52657684600` at `3b1896c`.)*

**Bug Fixes:**
- `008d2c6` — Map visual crop margins across `90°`/`180°`/`270°` rotated pages in `PdfDocumentProcessor.cropPages()`.
- `287f44a` — Validate `Start # >= 1` and `Font pt (7–36)` with `singleLine` and inline errors in `BatesDialog`.
- `b7105c9` — Add `sanitizeDecimalInput()` to prevent multiple decimal points in `CropPagesDialog` margin fields.
- `bf1960a` — Reuse `sanitizeDecimalInput()` and show inline error / disable export on non-positive scale in `MeasureDialog`.
- `8f8c223` — Guard unchanged **Save** and deduplicate `Choice` options in `FormFieldPropertiesDialog`.
- `0f5b2fc` — Add confirmation dialog before deleting an embedded attachment in `AttachmentsDialog`.
- `3e09627` — Reflect and disable `All On` / `All Off` chips in `LayersDialog` when all layers are already in that state.
- `d2e5264` — Count actual matches (not raw line rects) and add IME **Next** / **Done** submit in `FindReplaceDialog`.
- `0a7f2c3` — Add IME **Done** bookmark submit, normalize `level = 1` when moving an item to index `0`, and guard unchanged **Apply** in `OutlineEditorDialog`.
- `47fcb89` — Trim whitespace before stripping `.pdf` extension in `PdfFileNames.stripPdfExtension()`.

**Features (from [MILESTONES.md](MILESTONES.md)):**
- `c6154ca` — **`MS-063`** Add **Move Current Page Earlier / Later** Quick Commands (`moveCurrentPage()`).
- `b6f98b3` — **`MS-064`** Add **Insert Blank Page Before Current** Quick Command (`insertBlankPageBeforeCurrent()`).
- `2f6ecf3` — **`MS-065`** Add **Jump to First / Last Bookmark** Quick Commands (and add outline/bookmark sizes to palette `remember` keys).
- `b5c034d` — **`MS-066`** Add **Copy MD** button exporting external URLs as Markdown bullet links in `DocumentLinksDialog`.
- `0422f55` — **`MS-067`** Add `View Only`, `Print Only`, and `Full Access` permission presets in `ProtectPdfDialog`.
- `8eb7eea` — **`MS-068`** Add current-page word count, remaining pages, and remaining estimated reading time to `DocumentStatsDialog`.
- `6446d0a` — **`MS-069`** Add **Copy Report** button in `ComparePdfsDialog`.
- `ed22c9d` — **`MS-070`** Add **Copy Values** chip in `FormFillerDialog`.
- `3928123` — **`MS-071`** Add **Use Filename** title auto-fill button in `MetadataDialog`.
- `4749441` — **`MS-072`** Add unit tests for trailing whitespace in `stripPdfExtension()` and duplicate-page remapping in `remapForOperations()`.

### 10 Bug Fixes & 10 Features (`MS-073`..`MS-082`)
*(Following green CI run `52755465109` at `d9da904`.)*

**Bug Fixes:**
- `16adbd0` — Skip overflow lines past the bottom page edge and strip CR/LF in `PdfDocumentProcessor.drawFloatingText()`.
- `9abb8d0` — Clamp displayed search match index (`1..matchCount`) in `SearchTopPanel` and disable Zoom Out/In buttons at `60%`/`350%` bounds in `FloatingPageZoomPill`.
- `ee8407e` — Show an inline error message in `SignatureStudioDialog` when an uploaded image fails to decode.
- `d4097a7` — Notify the user in `MainActivity` when multiple PDFs are shared via `ACTION_SEND_MULTIPLE`.
- `dc0548e` — Normalize CRLF/CR line endings before word-wrapping inside `PdfDocumentProcessor.wrapTextLines()`.
- `34425b7` — Apply `markup.opacity` to `strokingAlphaConstant` for exported underlines and strikethroughs in `PdfDocumentProcessor.drawTextMarkup()`.
- `cabf967` — Clamp arrowhead wing length proportionally (`<= 0.65 * segLen`) on short arrows in `PdfDocumentProcessor.drawShape()`.
- `23488e4` — Strip newlines and tabs from stamp labels before calling `getStringWidth()` in `PdfDocumentProcessor.drawStampOrSignature()`.
- `b6edd03` — Zero the `pfxBytes` buffer in `finally` after `signPdfPkcs12()` completes in `PdfSuiteViewModel.kt`.
- `14db5c7` — Preserve threaded `note.replies` inside exported PDF sticky note `/Contents` in `PdfDocumentProcessor.addStickyNoteAnnotation()`.

**Features (from [MILESTONES.md](MILESTONES.md)):**
- `82e0d3f` — **`MS-073`** Add **Delete All** button with confirmation dialog in the Signature Studio **Saved** tab (`deleteAllSavedSignatures()`).
- `3e47ffe` — **`MS-074`** Add **Copy Hits** chip copying all search snippets in `SearchTopPanel`.
- `6e1e5e8` — **`MS-075`** Add **Rotate Current Page 90° CW / 90° CCW / 180°** Quick Commands.
- `f2a7a4c` — **`MS-076`** Add **Duplicate Current Page** and **Export Current Page as PDF** Quick Commands.
- `c3d4f8e` — **`MS-077`** Add **0°** reset-rotation chip for rotated stamps inside `SelectedOverlayBar` (`resetSelectedStampRotation()`).
- `22c01ed` — **`MS-078`** Upgrade `AboutDialog` copy button to **Copy Diagnostics** (version, Android release/API, device model).
- `eeb65c1` — **`MS-079`** Add **Resume Latest PDF** button inside the `HomeWelcomeView` hero card.
- `f5d3dc1` — **`MS-080`** Add `LigatureHealer.toWinAnsiSingleLine()` helper for single-line PDFBox text measurement/rendering.
- `374c710` — **`MS-081`** Add **Next Page** chip inside `SelectedOverlayBar` to copy the selected overlay to the next page (`copySelectedOverlayToNextPage()`).
- `e254ffe` — **`MS-082`** Add unit tests for `toWinAnsiSingleLine()` and `DocumentTextStats` blank/400-word reading time estimates.

### 10 Bug Fixes & 10 Features (`MS-083`..`MS-092`)

**Bug Fixes:**
- `a027b77` — Disable delete button and show lock icon for locked items in the drawer **Notes** tab, and make `ThemeMode` chips horizontally scrollable on narrow phones (`PdfSuiteApp.kt`).
- `b5fc340` — Truncate long queued filenames with ellipsis in `MergeDialog` so Up/Down/Delete buttons stay visible.
- `a2bb4d1` — Make font family and `ColorSwatches` rows horizontally scrollable in `FloatingTextDialog` and `WatermarkDialog`.
- `cd3ad23` — Support IME **Done** to add a reply inside `StickyNoteDialog`.
- `2629905` — Disable **Save** in `StickyNoteDialog` when editing an existing note with no changes.
- `129f2a7` — Disable **Apply** in `ZoomPresetsDialog` when the selected zoom matches current zoom.
- `bd71e2c` — Disable **First (1)**, **Mid (M)**, and **Last (N)** buttons in `PageJumpDialog` when already on that page.
- `ea6ea1e` — Make the `ColorSwatches` row horizontally scrollable in `OverlayPropertiesDialog`.
- `a1e82c5` — Disable **Apply** in `OverlayPropertiesDialog` when no editable property changed.
- `0a0e2da` — Disable **Save** in `FloatingTextDialog` when editing an existing text box with no changes.

**Features (from [MILESTONES.md](MILESTONES.md)):**
- `88f9d25` — **`MS-083`** Add **Copy List** button in `SplitResultsDialog`.
- `b2c3d4d` — **`MS-084`** Add **Reverse** button for queued files in `MergeDialog`.
- `780c029` — **`MS-085`** Add quick font size preset chips (`12`–`36 pt`) in `FloatingTextDialog`.
- `37e6045` — **`MS-086`** Show live character count under the comment field in `StickyNoteDialog`.
- `e93aaac` — **`MS-087`** Add **`Mid (M)`** quick jump button in the drawer **Pages** tab when `pages.size > 6`.
- `9bd914d` — **`MS-088`** Show locked annotation count (`• N locked`) in the drawer **Notes** tab header.
- `bccd6f8` — **`MS-089`** Add **Quick Commands** menu entry inside the drawer **Theme/Menu** tab.
- `b2e12da` — **`MS-090`** Add Portrait/Landscape orientation breakdown to `DocumentStatsDialog`.
- `9825442` — **`MS-091`** Add `DocumentMetadata.formatSummary()` helper in `PdfModels.kt`.
- `5bd0083` — **`MS-092`** Add unit tests for `DocumentMetadata.formatSummary()` and `ToolMode` flags.

### 10 Bug Fixes & 10 Features (`MS-093`..`MS-102`)
*(Following green CI run `52847004641` at `c68bd87` — fixed `AnnotationSummaryItem.selectable` Boolean check.)*

**Bug Fixes:**
- `9934e0b` — Make the `ColorSwatches` row horizontally scrollable in `AnnotateBottomSheet`.
- `a0d399e` — Guard `updateStrokeWidth()`, `updateOpacity()`, and `updateFontSettings()` against non-finite values and clamp into valid bounds (`PdfSuiteViewModel.kt`).
- `762cdfb` — Add `weight(1f)` and single-line ellipsis on the Home `Recent Documents` header and card subtitles (`PdfSuiteApp.kt`).
- `8c400d7` — Mute the disabled **Fill Interactive Form Fields** row and update its subtitle when `formFieldCount == 0` in `SignEditBottomSheet`.
- `145679d` — Support IME **Go** to execute the first matching command in `CommandPaletteDialog`.
- `56d185b` — Weight permission labels in `SecurityInfoDialog` so long labels never crowd Allowed/Restricted text.
- `e2a41eb` — Display an inline error-tinted warning inside `SanitizeDocumentDialog` when removing annotations is checked.
- `6a8463f` — Clamp `currentPage1Based` into `1..totalPages` inside `PrintPageRangeDialog`.
- `6565faa` — Show an empty-state message inside `PageBoxesDialog` when no page box dimensions are reported.
- `a9b11c3` — Make the Clear actions row horizontally scrollable inside `AnnotateBottomSheet` so **Done** stays visible on narrow screens.

**Features (from [MILESTONES.md](MILESTONES.md)):**
- `ab9c523` — **`MS-093`** Add **Copy** button to `SecurityInfoDialog` using `DocumentSecurityInfo.formatSummary()`.
- `16fe882` — **`MS-094`** Add **Copy** button to `PageBoxesDialog`.
- `7d15365` — **`MS-095`** Add **Copy** button to `DigitalSignaturesDialog`.
- `342d278` — **`MS-096`** Show total / matching command count in `CommandPaletteDialog` title.
- `c359bc0` — **`MS-097`** Show `mm` dimensions beside page size presets in `ResizePagesDialog`.
- `9e93f24` — **`MS-098`** Add **Metadata Only**, **Safe Share**, and **Strip All** preset chips in `SanitizeDocumentDialog`.
- `9c09052` — **`MS-099`** Add **Odd** and **Even** quick chips inside `PrintPageRangeDialog`.
- `9a85e75` — **`MS-100`** Add quick stroke thickness preset chips inside `AnnotateBottomSheet`.
- `06a3bc0` — **`MS-101`** Add `DocumentSecurityInfo.formatSummary()` helper in `PdfModels.kt`.
- `e57e235` — **`MS-102`** Add unit tests for `DocumentSecurityInfo.formatSummary()`.

### 10 Bug Fixes & 10 Features (`MS-103`..`MS-112`)
*(Following green CI run `53051872771` at `3f18944`.)*

**Bug Fixes:**
- `6439455` — Mute the **Delete** chip icon tint when disabled in `OrganizerDialog`.
- `7101ecd` — Make `CustomStampDialog` vertically scrollable and add IME **Done** submit.
- `9d29836` — Prevent Organizer footer buttons (**Reset** / **Cancel** / **Apply**) from wrapping on narrow screens.
- `71b773f` — Add IME **Done** submit to both range and chunk fields in `SplitDialog`.
- `2cf8a0a` — Avoid adding duplicate custom bookmarks with the same title on the same page (`PdfSuiteViewModel.kt`).
- `3fc96af` — Display logical PDF page labels inside the Fullscreen Reader badge (`PdfSuiteApp.kt`).
- `4cce9cb` — Make the `ColorSwatches` row horizontally scrollable in `CustomStampDialog`.
- `0299355` — Show snackbar feedback when removing a single custom bookmark (`PdfSuiteViewModel.kt`).
- `0e5846c` — Weight header title/subtitle with ellipsis in `OrganizerDialog` so **Select All** is never crowded off-screen.
- `d31cc7d` — Enforce `field.maxLength` in `FormFillerDialog` text inputs.
- `a1690fa` — Add missing `Icons.Filled.LightMode` import in `PdfSuiteApp.kt`.

**Features (from [MILESTONES.md](MILESTONES.md)):**
- `ed2626a` — **`MS-103`** Show live `len/maxLength` counter inside `FormFillerDialog`.
- `0fb695e` — **`MS-104`** Add **Undo** snackbar action when clearing custom bookmarks (`clearCustomBookmarks()`).
- `36b1b99` — **`MS-105`** Add **Undo** snackbar action when removing a custom bookmark (`removeCustomBookmark()`).
- `2a6259c` — **`MS-106`** Add **Night Paper Mode** toggle icon inside the Fullscreen Reader pill.
- `54e1c2c` — **`MS-107`** Add **`Remove Blanks (N)`** chip inside `OrganizerDialog`.
- `8604ec0` — **`MS-108`** Add **`To Start`** and **`To End`** chips for selected pages in `OrganizerDialog`.
- `03f01be` — **`MS-109`** Add **`Rest & Last`** preset chip in `SplitDialog`.
- `c4c4b3a` — **`MS-110`** Add **`Clear Values`** chip in `FormFillerDialog`.
- `0cd38c9` — **`MS-111`** Add `PageBoxMetrics.formatDimensions()` helper in `PdfModels.kt` (reused in `PageBoxesDialog` via `ef5ea10`).
- `037c321` — **`MS-112`** Add unit test for `PageBoxMetrics.formatDimensions()`.

### 10 Bug Fixes & 10 Features (`MS-113`..`MS-122`)
*(Following green CI run `53054628286` at `9f10cfa`.)*

**Bug Fixes:**
- `baccd73` — Guard zero-sized Draw pad canvas inside `SignatureStudioDialog` drag gestures to avoid `NaN` coordinates.
- `0a8db29` — Guard empty `clearSearchHistory()` and show snackbar confirmation (`PdfSuiteViewModel.kt`).
- `f9bb234` — Reset `outlineFilter` when the active document changes (`PdfSuiteApp.kt`).
- `1369d4a` — Guard no-op `removeCustomStampLabel()` and provide an **Undo** snackbar action (`PdfSuiteViewModel.kt`).
- `efa3bfa` — Display logical PDF page labels in drawer **Outline** item subtitles (`PdfSuiteApp.kt`).
- `bcd52a1` — Make `SignatureStudioDialog` body vertically scrollable on compact/landscape phones.
- `151dd99` — Make typed signature style chips horizontally scrollable in `SignatureStudioDialog`.
- `6325990` — Truncate long saved signature labels with single-line ellipsis in `SignatureStudioDialog`.
- `2620474` — Make the ink color swatch row horizontally scrollable in `SignatureStudioDialog`.
- `eb922a3` — Clear `uploadError` when switching off Upload tab and label the **Saved** tab dismiss button **Close**.

**Features (from [MILESTONES.md](MILESTONES.md)):**
- `8144695` — **`MS-113`** Add **Clear** button inside the Signature Studio **Upload** tab.
- `07e9b30` — **`MS-114`** Add **Fine / Medium / Bold** stroke thickness presets (`4`/`7`/`11 px`) in the Draw tab.
- `bb6fc22` — **`MS-115`** Show formatted PNG file size on each saved signature card.
- `abe80f5` — **`MS-116`** Add **Copy MD** button in the drawer **Outline** header using `PdfOutlineHelper.formatTocMarkdown()`.
- `e565efa` — **`MS-117`** Add **`All` / `Bookmarks`** filter chips in the drawer **Outline** tab when both exist.
- `b19a29d` — **`MS-118`** Show current-page hit count badge (`"X on p. N"`) in `SearchTopPanel`.
- `897b809` — **`MS-119`** Display logical PDF page labels in drawer **Notes** tab item subtitles.
- `4505886` — **`MS-120`** Show live stroke count in the Signature Studio Draw tab header.
- `2f211a0` — **`MS-121`** Add `PdfOutlineHelper.formatTocMarkdown()` helper.
- `4815c76` — **`MS-122`** Add unit test for `PdfOutlineHelper.formatTocMarkdown()`.

### 10 Bug Fixes & 10 Features (`MS-123`..`MS-132`)

**Bug Fixes:**
- `7c0ddad` — Delete partial `shareCopy` file if `copyTo()` throws inside `shareCurrentDocument()` (`PdfSuiteViewModel.kt`).
- `2751743` — Normalize inverted rectangles inside `NormRect.contains()` (`PdfModels.kt`).
- `a8c940b` — Clamp negative saved last-page indices to `0` in `getSavedLastPage()` (`PdfSuiteViewModel.kt`).
- `bbbdf3f` — Normalize inverted rectangles inside `NormRect.intersects()` (`PdfModels.kt`).
- `9a72a70` — Skip redundant `SharedPreferences` writes in `saveLastPageForUri()` when the saved page did not change.
- `b6ed488` — Trim text box subtitle and fall back to `"Empty text box"` in `summaryItems()` (`PdfModels.kt`).
- `e51e37d` — Skip toast inside `resetSavedLastPage()` when the saved page is already page 1.
- `04e2112` — Collapse CR/LF newlines inside sticky note replies in `formatSummaryReport()` (`PdfModels.kt`).
- `846c8e3` — Wire interactive **Undo** buttons on `clearAllAnnotations()` / `clearCurrentPageAnnotations()` snackbars and clamp `currentPageIndex` in `printCurrentPage()`.
- `f1a0c66` — Normalize shape rects and trim blank unit label inside `computeShapeMeasurements()` (`PdfModels.kt`).

**Features (from [MILESTONES.md](MILESTONES.md)):**
- `6905e58` — **`MS-123`** Add **Undo** snackbar action when removing a single recent document (`removeRecentDocument()`).
- `a18aad2` — **`MS-124`** Add **Copy** button for recent PDF names in Home **Recent Documents** header.
- `3127552` — **`MS-125`** Add `NormRect.center()` and `NormRect.area()` helpers.
- `e8f3ccd` — **`MS-126`** Add `RecentDocumentEntry.formatSubtitle()` helper.
- `b40d8ad` — **`MS-127`** Add `DocumentAnnotationState.lockedCount()` helper.
- `7004d57` — **`MS-128`** Add `setAllOverlaysLocked(locked)` ViewModel helper with **Undo**.
- `38c4fb5` — **`MS-129`** Add **Lock All** and **Unlock All** buttons in the drawer **Notes** header strip.
- `4992ce8` — **`MS-130`** Add **Export Current Page as PNG** and **Print Current Page** to Quick Commands.
- `7614453` — **`MS-131`** Add `DocumentAnnotationState.annotatedPageIndices()` helper.
- `ff0dd1e` — **`MS-132`** Add unit tests for inverted `NormRect`, `center`/`area`, `lockedCount`, `annotatedPageIndices`, and `RecentDocumentEntry.formatSubtitle()`.

### 10 Bug Fixes & 10 Features (`MS-133`..`MS-142`)

**Bug Fixes:**
- `cee690a` — Use `Icons.Filled.LightMode` for **Standard Paper Mode** overflow menu item (`PdfSuiteApp.kt`).
- `19dbbd6` — Clamp text stamp preview font size to box height (`PdfPageCanvas.kt`).
- `f202b8a` — Include logical page label in **Copy File Info** (`PdfSuiteApp.kt`).
- `696c0a1` — Invert dark floating text colors by luminance (`< 50f`) in Night Mode (`PdfPageCanvas.kt`).
- `5b7d92b` — Apply markup opacity to underline and strikethrough previews (`PdfPageCanvas.kt`).
- `463daf9` — Remove duplicate **Redo** item from overflow menu (`PdfSuiteApp.kt`).
- `cad32f1` — Clamp short arrow head length (`<= 0.65 * segLen`) on canvas preview (`PdfPageCanvas.kt`).
- `63d5343` — Reset horizontal scroll when zooming back to fit width (`PdfSuiteApp.kt`).
- `2823a65` — Use logical page labels and note previews in canvas accessibility descriptions (`PdfPageCanvas.kt`).
- `f6bc69f` — Floor floating text box preview size at `4px` (`PdfPageCanvas.kt`).

**Features (from [MILESTONES.md](MILESTONES.md)):**
- `2ecb917` — **`MS-133`** Show reading progress percentage inside the Fullscreen Reader badge.
- `6833b54` — **`MS-134`** Add **Two-Up Spread View / Single-Page Scroll** toggle in overflow menu (with `GridView` icon import).
- `38cbbb2` — **`MS-135`** Add **Keep Screen On / Allow Screen Sleep** toggle in overflow menu.
- `502b544` — **`MS-136`** Show reply count badge on Sticky Note pins.
- `bf707cf` — **`MS-137`** Show review status dot on Sticky Note pins.
- `b01c190` — **`MS-138`** Add **Keep Screen On** toggle to Quick Commands palette (with reactive `keepScreenOn` key).
- `49816c6`, `d9a7647` — **`MS-139`** Add `jumpToAdjacentAnnotatedPage(forward)` helper and **Jump to Next / Previous Annotated Page** Quick Commands.
- `5b36d1f` — **`MS-140`** Add **`Next Marked`** quick jump button in drawer **Notes** header when 2+ pages are annotated.
- `6a113fa` — **`MS-141`** Add `ReviewStatus.badgeColorArgb` helper.
- `c2a00c2` — **`MS-142`** Add `ReviewStatus.badgeColorArgb` unit test.

### 10 Bug Fixes & 10 Features (`MS-143`..`MS-152`)

**Bug Fixes:**
- `a56d345` — Strip DEL control char (`\u007F`) in `PdfFileNames.sanitize()` (`PdfFileNames.kt`).
- `62889c9` — Escape brackets and collapse newlines in `PdfOutlineHelper.formatTocMarkdown()` (`PdfOutlineHelper.kt`).
- `ea48f32` — Guard `NaN` and `Infinity` inputs in `PdfCoordinateMapper.normToPdfPoint()` and `pdfToNormPoint()` (`PdfCoordinateMapper.kt`).
- `14e2552` — Map Unicode hyphens/dashes/minus (`\u2010`, `\u2011`, `\u2012`, `\u2212`) to ASCII `'-'` in `LigatureHealer.toWinAnsiSafe()` (`LigatureHealer.kt`).
- `83c5d3a` — Reject missing or 0-byte PDF files before launching print spooler in `PdfPrintAdapter.startPrintJob()` (`PdfPrintAdapter.kt`).
- `5939867` — Guard null `Bitmap.copy(...)` return in `SignatureProcessor.extractSignatureInk()` (`SignatureProcessor.kt`).
- `8bcc52c` — Guard `NaN` and `Infinity` inside `NormRect.normalized()` (`PdfModels.kt`).
- `febdad2` — Trim sanitized label before building saved signature PNG filename in `SignatureProcessor.saveSignature()` (`SignatureProcessor.kt`).
- `0e662df` — Compute absolute `width` and `height` on inverted `NormRect` (`PdfModels.kt`).
- `c4dab81` — Collapse CR/LF newlines inside `formatSummaryReport()` titles and subtitles (`PdfModels.kt`).

**Features (from [MILESTONES.md](MILESTONES.md)):**
- `7d46c65` — **`MS-143`** Add `PageInfo.isLandscape` and `orientationLabel()` helpers.
- `911b504` — **`MS-144`** Add `DocumentAnnotationState.countByPage()` helper.
- `0b8c3fa` — **`MS-145`** Add `DocumentAnnotationState.reviewStatusCounts()` helper.
- `fdb18fd` — **`MS-146`** Add `PdfFileNames.withSuffix()` export filename helper.
- `2d33622` — **`MS-147`** Add `PdfOutlineHelper.filterNodes()` helper matching title or 1-based page number.
- `4ddae53` — **`MS-148`** Wire `PdfOutlineHelper.filterNodes()` into drawer **Outline** live filter (`"Filter by title or page..."`).
- `75d9896` — **`MS-149`** Add colored dots and live per-status note counts to drawer **Notes** review status filter chips.
- `a87e8d6` — **`MS-150`** Show annotated page count (`N pp.`) in drawer **Notes** header.
- `da6a77e` — **`MS-151`** Add PDF helper unit tests (`PdfFileNamesTest`, `PdfOutlineHelperTest`, `PdfCoordinateMapperTest`, `LigatureHealerTest`).
- `18b0768` — **`MS-152`** Add model unit tests for `NormRect` guards, summary newline collapsing, orientation labels, `countByPage()`, and `reviewStatusCounts()`.

### 10 Bug Fixes & 10 Features (`MS-153`..`MS-162`)

**Bug Fixes:**
- `57b6aa8` — Delete partial `outputFile` when `PdfDigitalSigner.signPdfPkcs12()` throws (`PdfDigitalSigner.kt`).
- `1d4ef6d` — Fall back to `plainText` snippet matches when `page.words` is empty in `PdfTextSearch.searchRegexPages()` (`PdfTextExtractor.kt`).
- `a162276` — Use `1f` orientation tolerance in `OrganizerDialog.selectByOrientation()` so square pages are not misclassified as portrait (`OrganizerDialog.kt`).
- `eccda5e` — Require `typedName.isNotBlank()` alongside `typedPreview != null` before enabling **Save & Place** on `SignatureStudioDialog` **Type** tab (`SignatureStudioDialog.kt`).
- `e8e83fc` — Collapse CR/LF newlines inside `DocumentMetadata.formatSummary()` values (`PdfModels.kt`).
- `2bc0160` — Replace non-BouncyCastle `"BC"` security provider inside `PdfDigitalSigner.ensureBouncyCastle()` (`PdfDigitalSigner.kt`).
- `9a4dcc2` — Normalize inverted `NormRect` items before sorting inside `PdfTextSearch.mergeLineRects()` (`PdfTextExtractor.kt`).
- `fc532c7` — Add TalkBack `contentDescription` semantics to `SignatureInkColorRow` color swatches (`SignatureStudioDialog.kt`).
- `8398886` — Collapse CR/LF newlines inside extracted PDF outline titles in `PdfTextExtractor.extractOutline()` (`PdfTextExtractor.kt`).
- `91439eb` — Ellipsize long tab labels in `SignatureStudioDialog` (`SignatureStudioDialog.kt`).

**Features (from [MILESTONES.md](MILESTONES.md)):**
- `6ca18d9` — **`MS-153`** Extract `PdfDigitalSigner.parseSignerNameFromDn()` helper.
- `92212a6` — **`MS-154`** Extract `PdfDigitalSigner.resolveSignatureAlgorithm()` helper.
- `abb4af8` — **`MS-155`** Add `PdfTextSearch.countMatchesByPage()` helper.
- `7f3abf3` — **`MS-156`** Add `DocumentMetadata.hasEditableFields` property.
- `ac4d4dc` — **`MS-157`** Add `DocumentSecurityInfo.restrictedPermissionLabels()` helper.
- `39f83b5` — **`MS-158`** Add `CompareDiffReport.changedPageIndices()` helper.
- `eed1fa4` — **`MS-159`** Add `DocumentTextStats.formatBadge()` helper.
- `4ca5eb9` — **`MS-160`** Add `PdfTextSearch.hasMatchOnPage()` helper.
- `7a4bf02` — **`MS-161`** Add `PdfTextSearchTest` coverage for regex fallback, inverted `mergeLineRects()`, and page hit counts.
- `b02b98a` — **`MS-162`** Add model & new `PdfDigitalSignerTest` unit tests.
- `1f1a69a` — Fix expected sanitized filenames (`my_doc_split_1.pdf`, `document.pdf`) in `PdfFileNamesTest.withSuffix_buildsSanitizedExportFilename()` (CI runs `53219591338` and `53221175930`).

## Audited Code Areas (Up to `1f1a69a`)
- `ui/PdfSuiteApp.kt`: Navigation drawer close/Back/header/tabs (`Outline (N)`, `Notes (N)`), Outline search filter, Notes Show All button, `SelectedOverlayBar`, `HomeWelcomeView` recents header/actions/last-page/Clear Filter, `SearchTopPanel` (with history), `FloatingPageZoomPill`, `TopAppBar` subtitle & Redo button, pinch-zoom guard, snackbar action delivery, Add/Rename Bookmark dialogs, Clear All annotations confirmation.
- `ui/PdfSuiteViewModel.kt`: **fully audited** core flows (`selectTool`/`selectStamp`/`selectSignatureForPlacement`, `adjustZoom`, `openLinkHotspot`, `closeDocument`, `runSearch`/`searchHistory`, `undo`/`redo`, `eraseNear`, `rotateSelectedOverlay`, `deleteSelectedOverlay`, `deleteAnnotationById`, `bringSelectedToFront`/`sendSelectedToBack`, `saveStickyNote`, `saveFloatingTextBox`, `updateSelectedOverlayProperties`, `addCustomBookmark`/`renameCustomBookmark`/`clearCustomBookmarks`, `applyPageOperations`, `applyWatermark`, `applyBatesNumbering`, `updateMetadata`, `updateFormFields`, `encryptAndExportPdf`, `exportCurrentPagePng`, `exportAllPagesPngZip`, `saveUnencryptedCopy`, `extractPagesAsNewPdf`, `exportCurrentPageAsPdf`, `splitDocument`, `extractAllTextPreview`, `saveExtractedTextAsTxt`, `shareExtractedText`, `shareAnnotationsSummary`, `printCurrentDocument`, `printCurrentPage`, `printPageRange`, `prepareSaveToSourceOrPrompt`, `writePendingFileToUri`, `clearPendingCreateDoc`, `triggerSaveSplitFile`, `dismissSplitResults`, `runBusy`, `loadRecentDocuments`, `clearRecentDocuments`, `getSavedLastPageForUri`, `customStampLabels`, snackbar actions).
- `ui/components/SignatureStudioDialog.kt`: Draw tab (Undo/Redo/Clear/Save/hint), Type tab (trim/clear), Upload tab (loading state/threshold presets).
- `ui/components/OrganizerDialog.kt`: Header (`hasChanges`, `Modified`), Move edge guards, Rotate 180°, Select Rotated / Reset Rotations chips, Extract/Delete counts, Reset/Apply guards.
- `ui/components/ToolSheetsAndDialogs.kt`: `WatermarkDialog`, `BatesNumberingDialog`, `SplitDialog`, `SplitResultsDialog`, `MergeDialog`, `ProtectPdfDialog`, `PrintPageRangeDialog`, `MetadataDialog` (with Clear & reading time), `FormFillerDialog` (with search filter, Reset, Apply guard), `FloatingTextDialog`, `StickyNoteDialog`, `CustomStampDialog` (with saved labels), `ExtractTextDialog`, `PageJumpDialog`, `DocumentLinksDialog`, `AboutDialog`, `OverlayPropertiesDialog`, Tools Hub sheet.
- `model/PdfModels.kt`: `NormRect`, `DocumentAnnotationState` (`countOnPage`, `summaryItems`, `formatSummaryReport`), `DocumentTextStats` (`estimatedReadingMinutes`), `PageOperation`.
- `pdf/PdfCoordinateMapper.kt`, `pdf/PdfFileNames.kt`, `pdf/PdfOutlineHelper.kt`.
- `pdf/PdfRenderManager.kt` (`openDocument`, `close`, LRU cache, OOM fallback, `withPdfRenderer`, `renderPageFromRenderer`).
- `pdf/PdfPrintAdapter.kt` (`onLayout`, `onWrite`, `onFinish`, `startPrintJob`).
- `MainActivity.kt` (`ACTION_NEW_BLANK`, `ACTION_OPEN_SAMPLE`, `ACTION_VIEW`, `ACTION_SEND`, `ACTION_SEND_MULTIPLE`).
- `pdf/SignatureProcessor.kt` (`extractSignatureInk`, `saveSignature`, `listSavedSignatures`, `renderTypedSignature`, `renderDrawnSignature`, `cropTransparentBounds`).
- `pdf/LigatureHealer.kt` (`heal`, `toWinAnsiSafe`).
- `ui/theme/PdfTheme.kt` (Light/Dark/System color schemes, 7 `AccentPreset`s, `AMBER` & dark `onError` contrast).
- `pdf/PdfDocumentProcessor.kt`: **fully audited**.
- `ui/components/PdfPageCanvas.kt`: **fully audited** (including rotated stamp/signature hit-testing).
- `pdf/PdfTextExtractor.kt`: **fully audited** (including `PageWordCollectorStripper` bbox init & empty glyph fix).

## Not Yet Audited (Good Next Targets)
- Entire primary source tree under `app/src/main/java/com/personal/pdfsuite/` has now been audited. Future audits should focus on edge cases discovered during real-device testing and new feature additions.

## Planned Bugs & Features (To Do)

### Candidate Bug Fixes & Hardening (To Verify / Remaining)
- [x] `PdfTextExtractor.kt` (`PageWordCollectorStripper`): fixed `maxX`/`maxY` init to `-Float.MAX_VALUE` (`1bbe81a`) and empty glyph word splitting (`3dc6d79`).
- [x] `PdfPageCanvas.kt`: added aspect-corrected rotated hit-testing for rotated stamps/signatures (`203be68`).
- [x] `PdfSuiteViewModel.kt` / `PdfSuiteApp.kt`: guarded `adjustZoom()` and `calculateZoom()` against `NaN`/`Infinity` (`d89317d`, `03b988c`), rethrew `CancellationException` in `runBusy()` (`fb36f29`), guarded lock state in `deleteAnnotationById()` (`1613c4c`), and eliminated no-op undo/rename snapshots (`65b1ba9`, `45441e1`, `c7479fd`, `b26e377`).
- [x] Build fix: added missing `PrintPageRangeDialog` and `PdfCoordinateMapper` imports (`ab0f5d4`).
- [x] `PdfSuiteApp.kt`: detect end-of-document scroll (when `!canScrollForward` or last page bottom is fully visible after scrolling) so the reading progress bar fills to 100% and `currentPageIndex` advances to the last page (`cd7296b`).
- [x] `PdfSuiteApp.kt`: keep drawer tabs (`Pages`, `Outline`, `Notes`, `Theme`) single-line and split **Outline**/**Notes** headers into title + scrollable action rows so `"Clear All"` never wraps one letter per line (`a972ad8`).
- [x] `PdfPageCanvas.kt`: hide selection/text borders and resize handles when an overlay is **locked** (showing only a neutral lock badge), and switch unlocked selection outline from harsh red accent to neutral selection blue (`#2563EB`) so stamps/signatures don't get a red frame (`f481b20`).
- [x] `PdfSuiteViewModel.kt` / `PdfSuiteApp.kt` / `ToolSheetsAndDialogs.kt`: add **`A-` / `A+`** font size chips in `SelectedOverlayBar`, a **Font Size** slider (`8..72 pt` + presets) in `OverlayPropertiesDialog`, and **`-2` / `+2`** steppers (`8..72 pt`) in `FloatingTextDialog` for text boxes and text stamps (`5935f8a`).
- [ ] **Real-device testing**: verify rotated text extraction, multi-column reading order, rotated stamp dragging/resizing, and `PrintPageRangeDialog` output on physical Android devices across API 26–37.
- [ ] **Deprecation cleanup (remaining CI warnings)**: migrate Compose Material 3 `ListItem` trailing-`content` overload, `rememberModalBottomSheetState`, and `PasswordVisualTransformation`/`VisualTransformation` (`BasicSecureTextField`). (`setCanPrintDegraded` fixed in `d1fe62c`; `Comment` and `TextSnippet` icons migrated in `f608c5c`, `a19f54f`.)
- [ ] **Performance**: consider caching thumbnail bitmaps across orientation changes or app restarts if large PDFs reopen slowly.

### Planned Features (Not Yet Added)
> **Roadmap moved to [MILESTONES.md](MILESTONES.md)** (`MS-001`..`MS-036`, derived from `personal-pdf-windows`). Pull new `feat(...)` tasks from open `MS-XXX` items there and mirror completed commits here.
- [x] **Page Mirror / Flip Support** — shipped as **`MS-019`** (`99d6378`).
- [x] **Home Recents "Open / Copy Name / Copy URI / Remove" Overflow Menu** — shipped as **`MS-033`** (`499a041`).
- [x] **Document Thumbnail Caching** — shipped as **`MS-032`** (`07179cd`).
- [x] **Backup / Export App Settings & Saved Stamps** — shipped as **`MS-034`** (`7781eca`).
- [x] **Quick Annotation Undo/Redo Toast Feedback** — shipped as **`MS-035`** (`3a7885e`).
- [x] **Outline & Form Search Filters**: added live filter bars when 6+ items exist (`328bccb`, `51151aa`).
- [x] **TopAppBar Redo Button**: shown when `canRedo` is true (`f495c64`).
- [x] **Estimated Reading Time**: displayed in `MetadataDialog` via `DocumentTextStats.estimatedReadingMinutes` (`a407a3b`).
- [x] **Select Rotated in Organizer**: added **Select Rotated** chip when pages have non-zero rotation delta (`0b62d42`).
- [x] **Empty-State Reset Buttons**: added **Clear Filter** (Recents) and **Show All** (Notes) (`fa5b30d`, `68b78cc`).
- [x] **Unit Tests**: added `DocumentTextStats.estimatedReadingMinutes` and `PdfOutlineHelper.buildRotatePageOps` edge tests (`69568e6`).
