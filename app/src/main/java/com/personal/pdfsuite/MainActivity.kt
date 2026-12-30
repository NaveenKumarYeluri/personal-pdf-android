package com.personal.pdfsuite

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.personal.pdfsuite.ui.PdfSuiteApp
import com.personal.pdfsuite.ui.PdfSuiteViewModel

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: PdfSuiteViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel = ViewModelProvider(this)[PdfSuiteViewModel::class.java]
        if (savedInstanceState == null) {
            handleIncomingIntent(intent)
        }
        setContent {
            PdfSuiteApp(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        when (intent.action) {
            ACTION_NEW_BLANK -> {
                viewModel.createBlankDocument()
                return
            }
            ACTION_OPEN_SAMPLE -> {
                viewModel.loadSampleDocument()
                return
            }
        }
        val clipUri: Uri? = intent.clipData
            ?.takeIf { it.itemCount > 0 }
            ?.getItemAt(0)
            ?.uri
        val uri: Uri? = when (intent.action) {
            Intent.ACTION_VIEW -> intent.data ?: clipUri
            Intent.ACTION_SEND -> {
                val streamUri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_STREAM)
                }
                streamUri ?: clipUri
            }
            Intent.ACTION_SEND_MULTIPLE -> {
                val streamUris = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM)
                }
                if (streamUris != null && streamUris.size > 1) {
                    viewModel.showMessage("Opened first of ${streamUris.size} shared PDFs. Use Merge to combine them.")
                }
                streamUris?.firstOrNull() ?: clipUri
            }
            else -> null
        }
        if (uri != null) {
            viewModel.openPdfUri(uri)
        }
    }

    companion object {
        const val ACTION_NEW_BLANK = "com.personal.pdfsuite.action.NEW_BLANK"
        const val ACTION_OPEN_SAMPLE = "com.personal.pdfsuite.action.OPEN_SAMPLE"
    }
}
