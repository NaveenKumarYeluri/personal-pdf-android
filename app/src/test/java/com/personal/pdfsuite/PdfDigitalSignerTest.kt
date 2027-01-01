package com.personal.pdfsuite.pdf

import org.junit.Assert.assertEquals
import org.junit.Test

class PdfDigitalSignerTest {

    @Test
    fun parseSignerNameFromDn_extractsCnUnescapesAndFallsBack() {
        assertEquals("Jane Doe", PdfDigitalSigner.parseSignerNameFromDn("CN=Jane Doe,O=Acme,C=US", "alias1"))
        assertEquals("Doe, Jane", PdfDigitalSigner.parseSignerNameFromDn("O=Acme, CN=Doe\\, Jane, C=US", "alias1"))
        assertEquals("alias1", PdfDigitalSigner.parseSignerNameFromDn("O=Acme,C=US", "alias1"))
        assertEquals("alias1", PdfDigitalSigner.parseSignerNameFromDn("CN=   ,O=Acme", "alias1"))
    }

    @Test
    fun resolveSignatureAlgorithm_mapsKeyTypesToSha256() {
        assertEquals("SHA256withECDSA", PdfDigitalSigner.resolveSignatureAlgorithm("EC"))
        assertEquals("SHA256withECDSA", PdfDigitalSigner.resolveSignatureAlgorithm("ecdsa"))
        assertEquals("SHA256withDSA", PdfDigitalSigner.resolveSignatureAlgorithm("DSA"))
        assertEquals("SHA256withRSA", PdfDigitalSigner.resolveSignatureAlgorithm("RSA"))
        assertEquals("SHA256withRSA", PdfDigitalSigner.resolveSignatureAlgorithm(null))
    }
}
