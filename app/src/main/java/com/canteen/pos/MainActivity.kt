package com.canteen.pos

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import org.json.JSONObject

class MainActivity : ComponentActivity() {

    companion object {
        const val EDC_PACKAGE = "com.paytm.pos"   // use "com.paytm.pos.debug" for the debug EDC app
        const val CALLBACK_ACTION = "com.paytm.pos.payment.CALL_BACK_RESULT"
    }

    private lateinit var web: WebView
    private var filePathCallback: ValueCallback<Array<Uri>>? = null

    private val picker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        filePathCallback?.onReceiveValue(uri?.let { arrayOf(it) })
        filePathCallback = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        setContentView(web)

        web.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
        }
        web.webViewClient = WebViewClient()
        web.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(
                view: WebView?,
                callback: ValueCallback<Array<Uri>>?,
                params: FileChooserParams?
            ): Boolean {
                filePathCallback?.onReceiveValue(null)
                filePathCallback = callback
                picker.launch("image/*")
                return true
            }
        }
        web.addJavascriptInterface(PaytmBridge(), "AndroidPaytm")
        web.loadUrl("file:///android_asset/index.html")
        handlePaytmResult(intent)
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handlePaytmResult(intent)
    }

    // Paytm returns the payment result as an intent on CALLBACK_ACTION.
    // All extras are forwarded to the web page as a JSON object.
    private fun handlePaytmResult(intent: Intent?) {
        if (intent?.action != CALLBACK_ACTION) return
        val json = JSONObject()
        intent.extras?.keySet()?.forEach { k ->
            json.put(k, intent.extras?.get(k)?.toString() ?: "")
        }
        notifyWeb(json)
    }

    private fun notifyWeb(json: JSONObject) {
        web.post { web.evaluateJavascript("window.onPaytmResult($json)", null) }
    }

    inner class PaytmBridge {

        @JavascriptInterface
        fun isAvailable(): Boolean = try {
            packageManager.getPackageInfo(EDC_PACKAGE, 0)
            true
        } catch (e: Exception) {
            false
        }

        @JavascriptInterface
        fun pay(amountRupees: String, invoiceNo: String) {
            val paise = Math.round(amountRupees.toDouble() * 100)
            // TODO: replace these placeholder keys with the exact extras from Paytm's
            // App Invoke spec (amount in paise, invoice number, callback action).
            val intent = Intent(Intent.ACTION_MAIN).apply {
                setPackage(EDC_PACKAGE)
                putExtra("TODO_AMOUNT_PAISE", paise)
                putExtra("TODO_INVOICE_NO", invoiceNo)
                putExtra("TODO_CALLBACK_ACTION", CALLBACK_ACTION)
            }
            runOnUiThread {
                try {
                    startActivity(intent)
                } catch (e: ActivityNotFoundException) {
                    notifyWeb(JSONObject().put("STATUS", "NOT_AVAILABLE"))
                }
            }
        }
    }
}
