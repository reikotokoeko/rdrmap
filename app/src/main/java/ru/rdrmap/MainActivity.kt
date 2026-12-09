package ru.rdrmap

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.json.JSONArray
import org.json.JSONObject
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.location.LocationComponentActivationOptions
import org.maplibre.android.location.modes.RenderMode
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.sources.GeoJsonSource
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {
    private lateinit var mapView: MapView
    private var map: MapLibreMap? = null
    private var style: Style? = null
    private lateinit var list: LinearLayout
    private lateinit var input: EditText
    private var pending = 0

    private val paper = Color.parseColor("#E8D5A8")
    private val ink = Color.parseColor("#3B2C1C")
    private val red = Color.parseColor("#8C2B17")

    private fun dp(v: Int) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics).toInt()

    private fun frame(fill: Int = paper): GradientDrawable = GradientDrawable().apply {
        setColor(fill); cornerRadius = dp(3).toFloat(); setStroke(dp(2), ink)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapLibre.getInstance(this)

        val root = FrameLayout(this)
        mapView = MapView(this)
        mapView.onCreate(savedInstanceState)
        root.addView(mapView, ViewGroup.LayoutParams(-1, -1))

        val top = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        input = EditText(this).apply {
            hint = "Поиск мест и адресов"
            setHintTextColor(Color.parseColor("#7A6446"))
            setTextColor(ink)
            textSize = 16f
            isSingleLine = true
            imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH
            background = frame()
            setPadding(dp(14), 0, dp(14), 0)
        }
        top.addView(input, LinearLayout.LayoutParams(-1, dp(48)))
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = frame(); visibility = View.GONE }
        val scroll = ScrollView(this).apply { addView(list) }
        top.addView(scroll, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(6) })
        val topLp = FrameLayout.LayoutParams(-1, -2, Gravity.TOP).apply { setMargins(dp(12), dp(12), dp(12), 0) }
        root.addView(top, topLp)

        val me = TextView(this).apply {
            text = "◎"; textSize = 24f; gravity = Gravity.CENTER; setTextColor(ink); background = frame()
            setOnClickListener { goToMe() }
        }
        val meLp = FrameLayout.LayoutParams(dp(48), dp(48), Gravity.BOTTOM or Gravity.END).apply { setMargins(0, 0, dp(12), dp(28)) }
        root.addView(me, meLp)

        val attr = TextView(this).apply {
            text = "© OpenStreetMap, OpenMapTiles, OpenFreeMap"; textSize = 10f; setTextColor(ink)
            setPadding(dp(6), dp(2), dp(6), dp(2)); setBackgroundColor(Color.parseColor("#AAE8D5A8"))
        }
        root.addView(attr, FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM or Gravity.START))

        setContentView(root)
        ViewCompat.setOnApplyWindowInsetsListener(root) { _, ins ->
            val b = ins.getInsets(WindowInsetsCompat.Type.systemBars())
            topLp.topMargin = dp(12) + b.top; top.layoutParams = topLp
            meLp.bottomMargin = dp(28) + b.bottom; me.layoutParams = meLp
            ins
        }

        input.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { search(s?.toString().orEmpty()) }
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        })

        mapView.getMapAsync { m ->
            map = m
            val lat = intent.getDoubleExtra("lat", 56.0153)
            val lon = intent.getDoubleExtra("lon", 92.8932)
            val zoom = intent.getDoubleExtra("zoom", 16.5)
            m.cameraPosition = org.maplibre.android.camera.CameraPosition.Builder().target(LatLng(lat, lon)).zoom(zoom).build()
            loadStyle(m)
        }
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 1)
    }

    private fun loadStyle(m: MapLibreMap) {
        thread {
            try {
                val base = JSONObject(httpGet("https://tiles.openfreemap.org/styles/liberty"))
                val sources = base.getJSONObject("sources")
                val src = sources.keys().next()
                val layers = assets.open("rdr2-layers.json").bufferedReader().readText().replace("__SRC__", src)
                val st = JSONObject()
                st.put("version", 8)
                st.put("sources", sources)
                st.put("glyphs", base.getString("glyphs"))
                st.put("layers", JSONArray(layers))
                runOnUiThread {
                    m.setStyle(Style.Builder().fromJson(st.toString())) { s ->
                        style = s
                        s.addSource(GeoJsonSource("sel"))
                        s.addLayer(CircleLayer("sel-dot", "sel").withProperties(
                            PropertyFactory.circleRadius(9f), PropertyFactory.circleColor(red),
                            PropertyFactory.circleStrokeColor("#E8D5A8"), PropertyFactory.circleStrokeWidth(3f)))
                        enableLocation()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread { Toast.makeText(this, "Не удалось загрузить карту. Проверьте интернет.", Toast.LENGTH_LONG).show() }
            }
        }
    }

    private fun enableLocation() {
        val m = map ?: return; val s = style ?: return
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) return
        try {
            val lc = m.locationComponent
            lc.activateLocationComponent(LocationComponentActivationOptions.builder(this, s).build())
            lc.isLocationComponentEnabled = true
            lc.renderMode = RenderMode.COMPASS
            lc.lastKnownLocation?.let { m.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(it.latitude, it.longitude), 15.0)) }
        } catch (_: Exception) {}
    }

    private fun goToMe() {
        val m = map ?: return
        enableLocation()
        val loc = try { m.locationComponent.lastKnownLocation } catch (_: Exception) { null }
        if (loc != null) m.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(loc.latitude, loc.longitude), 16.0))
        else Toast.makeText(this, "Местоположение пока не определено", Toast.LENGTH_SHORT).show()
    }

    override fun onRequestPermissionsResult(code: Int, p: Array<out String>, r: IntArray) {
        super.onRequestPermissionsResult(code, p, r)
        enableLocation()
    }

    private fun httpGet(url: String): String {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 15000; c.readTimeout = 15000
        c.setRequestProperty("User-Agent", "RDRMap/0.1 (Android)")
        return c.inputStream.bufferedReader().use { it.readText() }
    }

    private fun search(q: String) {
        val text = q.trim()
        val id = ++pending
        if (text.length < 2) { list.visibility = View.GONE; list.removeAllViews(); return }
        thread {
            Thread.sleep(350)
            if (id != pending) return@thread
            try {
                val c = map?.cameraPosition?.target
                var url = "https://photon.komoot.io/api/?limit=7&lang=default&q=" + URLEncoder.encode(text, "UTF-8")
                if (c != null) url += String.format(Locale.US, "&lat=%.5f&lon=%.5f", c.latitude, c.longitude)
                val feats = JSONObject(httpGet(url)).getJSONArray("features")
                if (id != pending) return@thread
                runOnUiThread { showResults(feats) }
            } catch (_: Exception) {}
        }
    }

    private fun showResults(feats: JSONArray) {
        list.removeAllViews()
        if (feats.length() == 0) {
            list.addView(TextView(this).apply { text = "Ничего не найдено"; setTextColor(ink); setPadding(dp(14), dp(12), dp(14), dp(12)) })
        }
        for (i in 0 until feats.length()) {
            val f = feats.getJSONObject(i)
            val p = f.getJSONObject("properties")
            val co = f.getJSONObject("geometry").getJSONArray("coordinates")
            val name = p.optString("name", p.optString("street", "Место"))
            val sub = listOf(p.optString("street"), p.optString("housenumber"), p.optString("city"), p.optString("country"))
                .filter { it.isNotEmpty() && it != name }.joinToString(", ")
            val row = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(10), dp(14), dp(10)) }
            row.addView(TextView(this).apply { text = name; textSize = 16f; setTextColor(ink); setTypeface(typeface, Typeface.BOLD) })
            if (sub.isNotEmpty()) row.addView(TextView(this).apply { text = sub; textSize = 13f; setTextColor(Color.parseColor("#74593B")) })
            row.setOnClickListener {
                val ll = LatLng(co.getDouble(1), co.getDouble(0))
                style?.getSourceAs<GeoJsonSource>("sel")?.setGeoJson("""{"type":"Point","coordinates":[${ll.longitude},${ll.latitude}]}""")
                map?.animateCamera(CameraUpdateFactory.newLatLngZoom(ll, 16.0))
                list.visibility = View.GONE
                (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow(input.windowToken, 0)
            }
            list.addView(row)
        }
        list.visibility = View.VISIBLE
    }

    override fun onStart() { super.onStart(); mapView.onStart() }
    override fun onResume() { super.onResume(); mapView.onResume() }
    override fun onPause() { mapView.onPause(); super.onPause() }
    override fun onStop() { mapView.onStop(); super.onStop() }
    override fun onLowMemory() { super.onLowMemory(); mapView.onLowMemory() }
    override fun onDestroy() { mapView.onDestroy(); super.onDestroy() }
    override fun onSaveInstanceState(outState: Bundle) { super.onSaveInstanceState(outState); mapView.onSaveInstanceState(outState) }
}
