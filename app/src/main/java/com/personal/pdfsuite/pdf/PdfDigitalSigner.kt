package com.personal.pdfsuite.pdf

import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.interactive.digitalsignature.PDSignature
import com.tom_roush.pdfbox.pdmodel.interactive.digitalsignature.SignatureInterface
import org.bouncycastle.cert.jcajce.JcaCertStore
import org.bouncycastle.cms.CMSProcessableByteArray
import org.bouncycastle.cms.CMSSignedDataGenerator
import org.bouncycastle.cms.jcajce.JcaSignerInfoGeneratorBuilder
import org.bouncycastle.jce.provider.BouncyCastleProvider
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder
import org.bouncycastle.operator.jcajce.JcaDigestCalculatorProviderBuilder
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.security.KeyStore
import java.security.PrivateKey
import java.security.Security
import java.security.cert.X509Certificate
import java.util.Calendar

object PdfDigitalSigner {

    private fun ensureBouncyCastle() {
        val existing = Security.getProvider(BouncyCastleProvider.PROVIDER_NAME)
        if (existing !is BouncyCastleProvider) {
            Security.removeProvider(BouncyCastleProvider.PROVIDER_NAME)
            Security.addProvider(BouncyCastleProvider())
        }
    }

    fun signPdfPkcs12(
        sourceFile: File,
        outputFile: File,
        pfxBytes: ByteArray,
        password: String,
        reason: String = "",
        location: String = ""
    ): String {
        ensureBouncyCastle()
        val passChars = password.toCharArray()
        val ks = KeyStore.getInstance("PKCS12")
        val alias: String
        val privateKey: PrivateKey
        val chain: List<X509Certificate>
        try {
            ByteArrayInputStream(pfxBytes).use { input ->
                ks.load(input, passChars)
            }
            alias = ks.aliases().toList().firstOrNull { ks.isKeyEntry(it) }
                ?: throw IllegalStateException("No signing key found inside the selected PKCS#12 file.")
            privateKey = ks.getKey(alias, passChars) as? PrivateKey
                ?: throw IllegalStateException("Unable to read private key from PKCS#12 certificate.")
            chain = ks.getCertificateChain(alias)?.filterIsInstance<X509Certificate>()
                ?.takeIf { it.isNotEmpty() }
                ?: listOfNotNull(ks.getCertificate(alias) as? X509Certificate)
        } finally {
            passChars.fill('\u0000')
        }
        require(chain.isNotEmpty()) { "No X.509 certificate found in the PKCS#12 file." }

        val signingCert = chain.first()
        val rawDn = signingCert.subjectX500Principal?.name.orEmpty()
        val signerName = parseSignerNameFromDn(rawDn, fallback = alias)

        val sigAlg = resolveSignatureAlgorithm(privateKey.algorithm)

        val sigInterface = SignatureInterface { content: InputStream ->
            val data = content.readBytes()
            val gen = CMSSignedDataGenerator()
            val contentSigner = JcaContentSignerBuilder(sigAlg)
                .setProvider(BouncyCastleProvider.PROVIDER_NAME)
                .build(privateKey)
            val digestProvider = JcaDigestCalculatorProviderBuilder()
                .setProvider(BouncyCastleProvider.PROVIDER_NAME)
                .build()
            gen.addSignerInfoGenerator(
                JcaSignerInfoGeneratorBuilder(digestProvider).build(contentSigner, signingCert)
            )
            gen.addCertificates(JcaCertStore(chain))
            val signedData = gen.generate(CMSProcessableByteArray(data), false)
            signedData.encoded
        }

        val pdSig = PDSignature().apply {
            setFilter(PDSignature.FILTER_ADOBE_PPKLITE)
            setSubFilter(PDSignature.SUBFILTER_ADBE_PKCS7_DETACHED)
            name = signerName
            if (reason.isNotBlank()) this.reason = reason.trim()
            if (location.isNotBlank()) this.location = location.trim()
            signDate = Calendar.getInstance()
        }

        try {
            PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
                doc.addSignature(pdSig, sigInterface)
                FileOutputStream(outputFile).use { out ->
                    doc.saveIncremental(out)
                }
            }
        } catch (t: Throwable) {
            outputFile.delete()
            throw t
        }
        return signerName
    }

    internal fun parseSignerNameFromDn(rawDn: String, fallback: String): String {
        val cnMatch = Regex("""(?:^|,)\s*CN=((?:\\.|[^,])+)""", RegexOption.IGNORE_CASE).find(rawDn)
        return cnMatch?.groupValues?.get(1)
            ?.replace(Regex("""\\(.)"""), "$1")
            ?.trim()
            ?.ifEmpty { fallback }
            ?: fallback
    }

    internal fun resolveSignatureAlgorithm(keyAlgorithm: String?): String = when {
        keyAlgorithm.equals("EC", ignoreCase = true) ||
            keyAlgorithm.equals("ECDSA", ignoreCase = true) -> "SHA256withECDSA"
        keyAlgorithm.equals("DSA", ignoreCase = true) -> "SHA256withDSA"
        else -> "SHA256withRSA"
    }
}
