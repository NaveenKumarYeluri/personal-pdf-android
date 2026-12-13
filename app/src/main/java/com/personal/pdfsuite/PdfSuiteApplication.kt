package com.personal.pdfsuite

import android.app.Application
import com.personal.pdfsuite.pdf.PdfBoxBootstrap

class PdfSuiteApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        PdfBoxBootstrap.warmUpAsync(applicationContext)
    }
}
