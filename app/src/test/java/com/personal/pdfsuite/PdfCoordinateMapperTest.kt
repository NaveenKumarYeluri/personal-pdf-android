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
}
