package com.personal.pdfsuite

import android.app.Application
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import org.bouncycastle.jce.provider.BouncyCastleProvider
import java.security.Security

class PdfSuiteApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        PDFBoxResourceLoader.init(applicationContext)
        Security.removeProvider(BouncyCastleProvider.PROVIDER_NAME)
        Security.addProvider(BouncyCastleProvider())
    }
}
