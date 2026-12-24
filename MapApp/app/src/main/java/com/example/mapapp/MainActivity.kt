package com.example.mapapp

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import com.yandex.mapkit.Animation
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.geometry.Geometry
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.geometry.Polyline
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.map.InputListener
import com.yandex.mapkit.map.Map
import com.yandex.mapkit.map.MapObjectCollection
import com.yandex.mapkit.map.PolylineMapObject
import com.yandex.mapkit.mapview.MapView
import com.yandex.mapkit.search.Response
import com.yandex.mapkit.search.SearchFactory
import com.yandex.mapkit.search.SearchManagerType
import com.yandex.mapkit.search.SearchOptions
import com.yandex.mapkit.search.Session
import com.yandex.runtime.Error
import com.yandex.runtime.image.ImageProvider
import java.util.Locale
import kotlin.math.*

class MainActivity : Activity(), InputListener {
    private lateinit var mapView: MapView
    private lateinit var objects: MapObjectCollection
    private lateinit var address: EditText
    private lateinit var distance: TextView
    private val points = mutableListOf<Point>()
    private var line: PolylineMapObject? = null
    private val searchManager by lazy { SearchFactory.getInstance().createSearchManager(SearchManagerType.COMBINED) }
    private var session: Session? = null
    private var searchVersion = 0
    private val marker by lazy {
        val bitmap = Bitmap.createBitmap(48, 48, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = Color.WHITE
        canvas.drawCircle(24f, 24f, 22f, paint)
        paint.color = Color.rgb(220, 48, 48)
        canvas.drawCircle(24f, 24f, 18f, paint)
        ImageProvider.fromBitmap(bitmap)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapKitFactory.setApiKey("ef4f7ca9-1e42-4f73-bb35-99c405056aea")
        MapKitFactory.initialize(this)
        setContentView(R.layout.activity_main)
        mapView = findViewById(R.id.mapview)
        address = findViewById(R.id.address)
        distance = findViewById(R.id.distance)
        objects = mapView.map.mapObjects.addCollection()
        mapView.map.addInputListener(this)
        mapView.map.move(CameraPosition(Point(55.751, 37.618), 10f, 0f, 0f))
        findViewById<Button>(R.id.search).setOnClickListener { search() }
        findViewById<Button>(R.id.clear).setOnClickListener {
            searchVersion++
            session?.cancel()
            objects.clear()
            points.clear()
            line = null
            distance.text = "Поставьте две точки"
            address.text.clear()
        }
    }
    override fun onStart() {
        super.onStart()
        MapKitFactory.getInstance().onStart()
        mapView.onStart()
    }
    override fun onStop() {
        mapView.onStop()
        MapKitFactory.getInstance().onStop()
        super.onStop()
    }
    override fun onMapTap(map: Map, point: Point) { addPoint(point) }
    override fun onMapLongTap(map: Map, point: Point) {}
    private fun addPoint(point: Point) {
        points.add(point)
        objects.addPlacemark(point, marker)
        line?.let { objects.remove(it) }
        line = null
        if (points.size < 2) { distance.text = "Поставьте вторую точку"; return }
        val a = points[points.size - 2]
        val b = points.last()
        line = objects.addPolyline(Polyline(listOf(a, b))).apply {
            setStrokeColor(Color.rgb(38, 105, 230))
            setStrokeWidth(4f)
        }
        val meters = metersBetween(a, b)
        distance.text = if (meters < 1000) String.format(Locale.getDefault(), "Расстояние: %.0f м", meters)
        else String.format(Locale.getDefault(), "Расстояние: %.2f км", meters / 1000)
    }
    private fun metersBetween(a: Point, b: Point): Double {
        val lat1 = Math.toRadians(a.latitude)
        val lat2 = Math.toRadians(b.latitude)
        val dLat = lat2 - lat1
        val dLon = Math.toRadians(b.longitude - a.longitude)
        val h = sin(dLat / 2).pow(2) + cos(lat1) * cos(lat2) * sin(dLon / 2).pow(2)
        return 6371000.0 * 2 * asin(sqrt(h.coerceIn(0.0, 1.0)))
    }
    private fun search() {
        val query = address.text.toString().trim()
        if (query.isEmpty()) { address.error = "Введите адрес"; return }
        (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow(address.windowToken, 0)
        session?.cancel()
        val version = ++searchVersion
        session = searchManager.submit(query, Geometry.fromPoint(mapView.map.cameraPosition.target), SearchOptions(), object : Session.SearchListener {
            override fun onSearchResponse(response: Response) {
                if (version != searchVersion) return
                val result = response.collection.children.firstOrNull()?.obj
                val point = result?.geometry?.firstOrNull { it.point != null }?.point
                if (point == null) { Toast.makeText(this@MainActivity, "Адрес не найден", Toast.LENGTH_SHORT).show(); return }
                addPoint(point)
                mapView.map.move(CameraPosition(point, 15f, 0f, 0f), Animation(Animation.Type.SMOOTH, 0.5f), null)
            }
            override fun onSearchError(error: Error) {
                if (version == searchVersion) Toast.makeText(this@MainActivity, "Ошибка поиска. Проверьте сеть и API-ключ", Toast.LENGTH_LONG).show()
            }
        })
    }
}
