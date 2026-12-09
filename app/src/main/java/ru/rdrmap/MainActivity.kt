package ru.rdrmap

import android.Manifest
import android.os.Bundle
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import ru.dgis.sdk.File
import ru.dgis.sdk.coordinates.GeoPoint
import ru.dgis.sdk.map.CameraPosition
import ru.dgis.sdk.map.Zoom
import ru.dgis.sdk.map.MapView
import ru.dgis.sdk.map.DefaultMapControllerViewModel
import ru.dgis.sdk.map.MapControllerOptions

class MainActivity : AppCompatActivity() {
    private lateinit var mapViewModel: DefaultMapControllerViewModel
    private lateinit var mapView: MapView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        ActivityCompat.requestPermissions(
            this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 1
        )

        // Стиль в духе RDR 2: файл rdr2.2gis из редактора стилей 2ГИС кладётся в assets.
        // Если файла ещё нет, карта открывается со стандартным стилем 2ГИС.
        val hasStyle = assets.list("")?.contains("rdr2.2gis") == true
        val options = MapControllerOptions(
            position = CameraPosition(GeoPoint(55.0084, 82.9357), Zoom(15.5f)),
            styleFile = if (hasStyle) File.fromAsset(App.sdkContext, "rdr2.2gis") else null
        )
        mapViewModel = DefaultMapControllerViewModel(App.sdkContext, options)
        mapView = MapView(this).also { it.setMapControllerViewModel(mapViewModel) }
        findViewById<FrameLayout>(R.id.mapContainer).addView(mapView)
    }

    override fun onDestroy() {
        mapViewModel.close()
        super.onDestroy()
    }
}
