package com.personal.pdfsuite.pdf

import android.content.Context
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.bouncycastle.jce.provider.BouncyCastleProvider
import java.security.Security

object PdfBoxBootstrap {
    @Volatile
    private var initialized = false
    private val lock = Any()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun warmUpAsync(context: Context) {
        val appCtx = context.applicationContext
        scope.launch {
            ensureInitialized(appCtx)
        }
    }

    fun ensureInitialized(context: Context) {
        if (initialized) return
        synchronized(lock) {
            if (initialized) return
            PDFBoxResourceLoader.init(context.applicationContext)
            Security.removeProvider(BouncyCastleProvider.PROVIDER_NAME)
            Security.addProvider(BouncyCastleProvider())
            initialized = true
        }
    }
}
