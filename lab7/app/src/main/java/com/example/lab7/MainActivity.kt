package com.example.lab7

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.DisplayMetrics
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.util.GeoPoint
import org.osmdroid.util.MapTileIndex
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.ItemizedIconOverlay
import org.osmdroid.views.overlay.ItemizedOverlayWithFocus
import org.osmdroid.views.overlay.OverlayItem
import org.osmdroid.views.overlay.ScaleBarOverlay
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import java.io.File

class MainActivity : AppCompatActivity() {
    private val REQUEST_PERMISSIONS_REQUEST_CODE = 1
    private lateinit var map: MapView
    private var locationOverlay: MyLocationNewOverlay? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ---------- настройка osmdroid (ДО setContentView) ----------
        val config = Configuration.getInstance()
        config.load(applicationContext, getSharedPreferences("osmdroid", MODE_PRIVATE))
        config.userAgentValue = "Lab7StudentMapApp/1.0 (educational project)"

        // кэш плиток на диске: повторные запуски открывают карту мгновенно
        config.osmdroidBasePath = File(filesDir, "osmdroid")
        config.osmdroidTileCache = File(filesDir, "osmdroid/tiles")
        config.tileFileSystemCacheMaxBytes = 200L * 1024 * 1024
        config.tileFileSystemCacheTrimBytes = 150L * 1024 * 1024

        // больше потоков загрузки = плитки появляются быстрее
        config.tileDownloadThreads = 8
        config.tileFileSystemThreads = 8
        config.tileDownloadMaxQueueSize = 100
        config.tileFileSystemMaxQueueSize = 100

        setContentView(R.layout.activity_main)

        // ---------- разрешение на местоположение ----------
        if (!hasLocationPermission()) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                REQUEST_PERMISSIONS_REQUEST_CODE
            )
        }

        // ---------- карта ----------
        map = findViewById(R.id.map)
        map.setMultiTouchControls(true)

        // источник плиток Esri (обычная дорожная карта, ключ не нужен)
        map.setTileSource(object : OnlineTileSourceBase(
            "EsriStreet", 0, 19, 256, "",
            arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/")
        ) {
            override fun getTileURLString(pMapTileIndex: Long): String {
                return baseUrl +
                        MapTileIndex.getZoom(pMapTileIndex) + "/" +
                        MapTileIndex.getY(pMapTileIndex) + "/" +
                        MapTileIndex.getX(pMapTileIndex)
            }
        })

        // стартовая точка (Москва); если есть GPS, карта переедет на вас
        val mapController = map.controller
        mapController.setZoom(16.0)
        mapController.setCenter(GeoPoint(55.751225, 37.62954))

        // ---------- метка на карте ----------
        val point = GeoPoint(55.751225, 37.62954)
        val items = ArrayList<OverlayItem>()
        items.add(OverlayItem("I am here", "", point))

        val overlay = ItemizedOverlayWithFocus(
            items,
            object : ItemizedIconOverlay.OnItemGestureListener<OverlayItem> {
                override fun onItemSingleTapUp(index: Int, item: OverlayItem): Boolean {
                    Toast.makeText(
                        this@MainActivity,
                        "Tapped the point (${point.latitude}, ${point.longitude})",
                        Toast.LENGTH_SHORT
                    ).show()
                    return true
                }

                override fun onItemLongPress(index: Int, item: OverlayItem): Boolean = false
            },
            this
        )
        overlay.setFocusItemsOnTap(true)
        map.overlays.add(overlay)

        // ---------- масштабная линейка ----------
        val dm: DisplayMetrics = this.resources.displayMetrics
        val scaleBarOverlay = ScaleBarOverlay(map)
        scaleBarOverlay.setCentred(true)
        scaleBarOverlay.setScaleBarOffset(dm.widthPixels / 2, 10)
        map.overlays.add(scaleBarOverlay)

        // ---------- «я на карте»: реальное положение ----------
        locationOverlay = MyLocationNewOverlay(GpsMyLocationProvider(this), map)
        map.overlays.add(locationOverlay)
        if (hasLocationPermission()) {
            enableLocation()
        }
    }

    private fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun enableLocation() {
        locationOverlay?.enableMyLocation()
        // карта сама переедет на вас, как только появятся координаты
        locationOverlay?.enableFollowLocation()
    }

    // сюда приходит ответ пользователя на запрос разрешения
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_PERMISSIONS_REQUEST_CODE && hasLocationPermission()) {
            enableLocation()
        }
    }

    override fun onResume() {
        super.onResume()
        map.onResume()
        if (hasLocationPermission()) {
            locationOverlay?.enableMyLocation()
        }
    }

    override fun onPause() {
        locationOverlay?.disableMyLocation()
        map.onPause()
        super.onPause()
    }
}