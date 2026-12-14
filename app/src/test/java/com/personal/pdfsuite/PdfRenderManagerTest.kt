package com.personal.pdfsuite.pdf

import org.junit.Assert.assertEquals
import org.junit.Test

class PdfRenderManagerTest {

    @Test
    fun computeRenderDimensions_preservesPortraitAndLandscapeAspect() {
        val (pw, ph) = PdfRenderManager.computeRenderDimensions(
            pageWidth = 595f,
            pageHeight = 842f,
            targetWidthPx = 1080
        )
        assertEquals(1080, pw)
        assertEquals(1528, ph)

        val (lw, lh) = PdfRenderManager.computeRenderDimensions(
            pageWidth = 842f,
            pageHeight = 595f,
            targetWidthPx = 1440
        )
        assertEquals(1440, lw)
        assertEquals(1018, lh)
    }

    @Test
    fun computeRenderDimensions_scalesWidthDownForTallStripPages() {
        val (w, h) = PdfRenderManager.computeRenderDimensions(
            pageWidth = 400f,
            pageHeight = 2000f,
            targetWidthPx = 1080,
            maxWidthPx = 2400,
            maxHeightPx = 3400
        )
        assertEquals(680, w)
        assertEquals(3400, h)
    }

    @Test
    fun computeRenderDimensions_handlesInvalidAndOversizedInputs() {
        val (iw, ih) = PdfRenderManager.computeRenderDimensions(
            pageWidth = 0f,
            pageHeight = Float.NaN,
            targetWidthPx = 1080
        )
        assertEquals(1080, iw)
        assertEquals(1080, ih)

        val (ow, oh) = PdfRenderManager.computeRenderDimensions(
            pageWidth = 600f,
            pageHeight = 600f,
            targetWidthPx = 5000,
            maxWidthPx = 2400,
            maxHeightPx = 3400
        )
        assertEquals(2400, ow)
        assertEquals(2400, oh)
    }
}
