package com.personal.pdfsuite.pdf

import com.personal.pdfsuite.model.NormRect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class PdfCoordinateMapperTest {

    @Test
    fun normToPdfPoint_rotation0_mapsTopLeftToTopLeftPdf() {
        val bounds = PdfBoxBounds(10f, 20f, 600f, 800f, 0)
        val topLeft = PdfCoordinateMapper.normToPdfPoint(0f, 0f, bounds)
        val bottomRight = PdfCoordinateMapper.normToPdfPoint(1f, 1f, bounds)

        assertEquals(10f, topLeft.x, 0.01f)
        assertEquals(820f, topLeft.y, 0.01f)
        assertEquals(610f, bottomRight.x, 0.01f)
        assertEquals(20f, bottomRight.y, 0.01f)
    }

    @Test
    fun normToPdfPoint_rotation90_mapsVisualCornersCorrectly() {
        val bounds = PdfBoxBounds(0f, 0f, 600f, 800f, 90)
        val visTopLeft = PdfCoordinateMapper.normToPdfPoint(0f, 0f, bounds)
        val visTopRight = PdfCoordinateMapper.normToPdfPoint(1f, 0f, bounds)
        val visBottomLeft = PdfCoordinateMapper.normToPdfPoint(0f, 1f, bounds)

        assertEquals(0f, visTopLeft.x, 0.01f)
        assertEquals(0f, visTopLeft.y, 0.01f)
        assertEquals(0f, visTopRight.x, 0.01f)
        assertEquals(800f, visTopRight.y, 0.01f)
        assertEquals(600f, visBottomLeft.x, 0.01f)
        assertEquals(0f, visBottomLeft.y, 0.01f)
    }

    @Test
    fun normToPdfPoint_rotation180And270_mapsVisualCornersCorrectly() {
        val b180 = PdfBoxBounds(0f, 0f, 600f, 800f, 180)
        val tl180 = PdfCoordinateMapper.normToPdfPoint(0f, 0f, b180)
        assertEquals(600f, tl180.x, 0.01f)
        assertEquals(0f, tl180.y, 0.01f)

        val b270 = PdfBoxBounds(0f, 0f, 600f, 800f, 270)
        val tl270 = PdfCoordinateMapper.normToPdfPoint(0f, 0f, b270)
        assertEquals(600f, tl270.x, 0.01f)
        assertEquals(800f, tl270.y, 0.01f)
    }

    @Test
    fun normRectToPdfRect_clampsAndNormalizesInvertedRect() {
        val bounds = PdfBoxBounds(0f, 0f, 500f, 1000f, 0)
        val rect = PdfCoordinateMapper.normRectToPdfRect(
            NormRect(left = 0.8f, top = 0.9f, right = 0.2f, bottom = 0.1f),
            bounds
        )
        assertEquals(100f, rect.minX, 0.01f)
        assertEquals(400f, rect.maxX, 0.01f)
        assertEquals(100f, rect.minY, 0.01f)
        assertEquals(900f, rect.maxY, 0.01f)
    }

    @Test
    fun pdfCcwRotationDegrees_combinesPageRotationAndVisualTilt() {
        assertEquals(8.0, PdfCoordinateMapper.pdfCcwRotationDegrees(0, -8f), 0.001)
        assertEquals(98.0, PdfCoordinateMapper.pdfCcwRotationDegrees(90, -8f), 0.001)
        assertEquals(180.0, PdfCoordinateMapper.pdfCcwRotationDegrees(180, 0f), 0.001)
        assertEquals(270.0, PdfCoordinateMapper.pdfCcwRotationDegrees(-90, 0f), 0.001)
    }

    @Test
    fun parsePageRanges_parsesValidAndRejectsInvalidInputs() {
        val parsed = PdfCoordinateMapper.parsePageRanges("1-3, 5, 7 - 8", totalPages = 10)
        assertEquals(listOf(1..3, 5..5, 7..8), parsed)

        assertThrows(IllegalArgumentException::class.java) {
            PdfCoordinateMapper.parsePageRanges("", 10)
        }
        assertThrows(IllegalArgumentException::class.java) {
            PdfCoordinateMapper.parsePageRanges("6-2", 10)
        }
        assertThrows(IllegalArgumentException::class.java) {
            PdfCoordinateMapper.parsePageRanges("1-11", 10)
        }
        assertThrows(IllegalArgumentException::class.java) {
            PdfCoordinateMapper.parsePageRanges("0-3", 10)
        }
        assertThrows(IllegalArgumentException::class.java) {
            PdfCoordinateMapper.parsePageRanges("1-a", 10)
        }
    }

    @Test
    fun pdfToNormPoint_roundTripsAcrossAllRotations() {
        val samplePoints = listOf(0.15f to 0.25f, 0.8f to 0.35f, 0.5f to 0.5f)
        for (rot in listOf(0, 90, 180, 270)) {
            val bounds = PdfBoxBounds(12f, 24f, 600f, 800f, rot)
            for ((nx, ny) in samplePoints) {
                val pdfPt = PdfCoordinateMapper.normToPdfPoint(nx, ny, bounds)
                val back = PdfCoordinateMapper.pdfToNormPoint(pdfPt.x, pdfPt.y, bounds)
                assertEquals("rot=$rot x", nx, back.x, 0.002f)
                assertEquals("rot=$rot y", ny, back.y, 0.002f)
            }
        }
    }

    @Test
    fun pdfRectToNormRect_mapsLinkBoundsOnRotatedPage() {
        val bounds = PdfBoxBounds(0f, 0f, 600f, 800f, 90)
        val norm = PdfCoordinateMapper.pdfRectToNormRect(
            minX = 60f,
            minY = 160f,
            maxX = 180f,
            maxY = 400f,
            bounds = bounds
        )
        assertEquals(0.20f, norm.left, 0.002f)
        assertEquals(0.50f, norm.right, 0.002f)
        assertEquals(0.10f, norm.top, 0.002f)
        assertEquals(0.30f, norm.bottom, 0.002f)
    }

    @Test
    fun parsePageRanges_rejectsOverflowAndFormatsSinglePageBoundsError() {
        val overflow = assertThrows(IllegalArgumentException::class.java) {
            PdfCoordinateMapper.parsePageRanges("99999999999999", 10)
        }
        assertEquals("Page number \"99999999999999\" is too large.", overflow.message)

        val singleOut = assertThrows(IllegalArgumentException::class.java) {
            PdfCoordinateMapper.parsePageRanges("15", 10)
        }
        assertEquals("Page 15 exceeds document total pages (10).", singleOut.message)
    }

    @Test
    fun coordinateConversions_guardNaNAndInfinity() {
        val bounds = PdfBoxBounds(0f, 0f, 600f, 800f, 0)
        val fromNan = PdfCoordinateMapper.normToPdfPoint(Float.NaN, Float.POSITIVE_INFINITY, bounds)
        assertEquals(0f, fromNan.x, 0.001f)
        assertEquals(800f, fromNan.y, 0.001f)

        val toNan = PdfCoordinateMapper.pdfToNormPoint(Float.NaN, Float.NEGATIVE_INFINITY, bounds)
        assertEquals(0f, toNan.x, 0.001f)
        assertEquals(1f, toNan.y, 0.001f)
    }
}
