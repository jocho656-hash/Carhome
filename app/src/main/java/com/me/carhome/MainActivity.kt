package com.me.carhome

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.provider.Settings
import android.util.Base64
import java.io.ByteArrayOutputStream
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.media.AudioManager
import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import android.webkit.*
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : Activity(), LocationListener {
    private lateinit var web: WebView
    private var picker: ValueCallback<Array<Uri>>? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.textZoom = 100
        web.addJavascriptInterface(Bridge(), "Car")
        web.webViewClient = object : WebViewClient() {
            // keep the bridge for our own page only
            override fun shouldOverrideUrlLoading(v: WebView, r: WebResourceRequest) = true
        }
        web.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(v: WebView, cb: ValueCallback<Array<Uri>>, p: FileChooserParams): Boolean {
                picker?.onReceiveValue(null)
                picker = cb
                return try { startActivityForResult(p.createIntent().putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true), 1); true }
                catch (e: Exception) { picker = null; false }
            }
            override fun onJsPrompt(v: WebView, u: String, m: String, d: String?, r: JsPromptResult) = false
        }
        setContentView(web)
        web.loadUrl("file:///android_asset/index.html")
        requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 2)
    }

    override fun onActivityResult(req: Int, res: Int, data: Intent?) {
        val clip = data?.clipData
        picker?.onReceiveValue(
            if (res == RESULT_OK && clip != null) Array(clip.itemCount) { clip.getItemAt(it).uri }
            else WebChromeClient.FileChooserParams.parseResult(res, data))
        picker = null
    }

    override fun onResume() {
        super.onResume()
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            val lm = getSystemService(LOCATION_SERVICE) as LocationManager
            if (lm.allProviders.contains(LocationManager.GPS_PROVIDER))
                lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 0f, this)
        }
    }

    override fun onPause() {
        super.onPause()
        (getSystemService(LOCATION_SERVICE) as LocationManager).removeUpdates(this)
    }

    override fun onLocationChanged(l: Location) {
        val kmh = if (l.hasSpeed()) Math.round(l.speed * 3.6f) else 0
        web.evaluateJavascript("onGps($kmh,${l.latitude},${l.longitude})", null)
    }
    override fun onProviderEnabled(p: String) {}
    override fun onProviderDisabled(p: String) {}

    @Deprecated("launcher stays on home")
    override fun onBackPressed() {}

    private fun start(i: Intent) = runOnUiThread {
        try { startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        catch (e: Exception) { android.widget.Toast.makeText(this, "เปิดไม่ได้", 0).show() }
    }

    inner class Bridge {
        @JavascriptInterface fun apps(): String {
            val q = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val list = packageManager.queryIntentActivities(q, 0)
                .sortedBy { it.loadLabel(packageManager).toString().lowercase() }
            return JSONArray(list.map {
                JSONObject().put("n", it.loadLabel(packageManager).toString())
                    .put("p", it.activityInfo.packageName)
                    .put("i", icon(it.loadIcon(packageManager)))
            }).toString()
        }
        private fun icon(d: Drawable): String {
            val b = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888)
            d.setBounds(0, 0, 96, 96)
            d.draw(Canvas(b))
            val out = ByteArrayOutputStream()
            b.compress(Bitmap.CompressFormat.PNG, 100, out)
            return "data:image/png;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        }
        @JavascriptInterface fun wifi() = runOnUiThread {
            try { startActivity(Intent(Settings.ACTION_WIFI_SETTINGS)) }
            catch (e: Exception) { start(Intent(Settings.ACTION_SETTINGS)) }
        }
        @JavascriptInterface fun open(pkg: String) {
            packageManager.getLaunchIntentForPackage(pkg)?.let { start(it) }
        }
        @JavascriptInterface fun youtube() = start(
            packageManager.getLaunchIntentForPackage("com.google.android.youtube")
                ?: Intent(Intent.ACTION_VIEW, Uri.parse("https://youtube.com")))
        @JavascriptInterface fun map(dest: String) =
            start(Intent(Intent.ACTION_VIEW, Uri.parse(
                if (dest.isEmpty()) "geo:0,0" else "google.navigation:q=" + Uri.encode(dest))))
        @JavascriptInterface fun media(code: Int) {
            val am = getSystemService(AUDIO_SERVICE) as AudioManager
            am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code))
            am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code))
        }
    }
}
