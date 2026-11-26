package ink.blavingad.colis.ui.map

import androidx.compose.animation.core.*
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import ink.blavingad.colis.data.ParcelStatus
import kotlinx.serialization.json.*
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.*
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.PropertyFactory

data class MapPoint(
    val lat: Double,
    val lon: Double,
    val label: String,
    val description: String = "",
    val location: String = "",
    val timestamp: Long = 0L,
    val status: ParcelStatus? = null,
)

/** Style MapLibre généré à partir du ColorScheme : la carte suit Material You, clair comme sombre. */
object ThemedMapStyle {
    private fun Color.hex() = String.format("#%06X", 0xFFFFFF and toArgb())

    fun build(c: ColorScheme, points: List<MapPoint>): String {
        val dark = c.surface.luminance() < 0.5f
        val geo = buildJsonObject {
            put("type", "FeatureCollection")
            putJsonArray("features") {
                if (points.size >= 2) addJsonObject {
                    put("type", "Feature"); putJsonObject("properties") {}
                    putJsonObject("geometry") {
                        put("type", "LineString")
                        putJsonArray("coordinates") { points.forEach { p -> addJsonArray { add(p.lon); add(p.lat) } } }
                    }
                }
                points.forEachIndexed { i, p ->
                    addJsonObject {
                        put("type", "Feature")
                        putJsonObject("properties") { put("current", i == points.lastIndex); put("label", p.label); put("lat", p.lat); put("lon", p.lon) }
                        putJsonObject("geometry") { put("type", "Point"); putJsonArray("coordinates") { add(p.lon); add(p.lat) } }
                    }
                }
            }
        }
        val T = "\$type"
        // Water: tertiaryContainer — clearly distinct from the background, no harsh white in dark mode
        val water = c.tertiaryContainer
        val road = if (dark) c.outlineVariant else c.surfaceContainerHighest
        return """
        {"version":8,
         "glyphs":"https://tiles.openfreemap.org/fonts/{fontstack}/{range}.pbf",
         "sources":{
           "omt":{"type":"vector","url":"https://tiles.openfreemap.org/planet"},
           "route":{"type":"geojson","data":$geo}
         },
         "layers":[
          {"id":"bg","type":"background","paint":{"background-color":"${c.surfaceContainer.hex()}"}},
          {"id":"water","type":"fill","source":"omt","source-layer":"water","paint":{"fill-color":"${water.hex()}"}},
          {"id":"waterway","type":"line","source":"omt","source-layer":"waterway","paint":{"line-color":"${water.hex()}","line-width":1.2}},
          {"id":"road-minor","type":"line","source":"omt","source-layer":"transportation",
             "filter":["in","class","minor","service","tertiary","secondary"],
             "paint":{"line-color":"${road.hex()}","line-width":["interpolate",["linear"],["zoom"],10,0.5,16,4]}},
          {"id":"road-major","type":"line","source":"omt","source-layer":"transportation",
             "filter":["in","class","motorway","trunk","primary"],
             "paint":{"line-color":"${road.hex()}","line-width":["interpolate",["linear"],["zoom"],5,0.6,16,7]}},
          {"id":"route","type":"line","source":"route","filter":["==","$T","LineString"],
             "layout":{"line-cap":"round","line-join":"round"},
             "paint":{"line-color":"${c.primary.hex()}","line-width":4,"line-dasharray":[1,1.6]}},
          {"id":"stops","type":"circle","source":"route","filter":["all",["==","$T","Point"],["!=","current",true]],
             "paint":{"circle-radius":5,"circle-color":"${c.secondary.hex()}","circle-stroke-width":2,"circle-stroke-color":"${c.surface.hex()}"}},
          {"id":"current-halo","type":"circle","source":"route","filter":["==","current",true],
             "paint":{"circle-radius":16,"circle-color":"${c.primary.hex()}","circle-opacity":0.25}},
          {"id":"current","type":"circle","source":"route","filter":["==","current",true],
             "paint":{"circle-radius":8,"circle-color":"${c.primary.hex()}","circle-stroke-width":3,"circle-stroke-color":"${c.onPrimary.hex()}"}},
          {"id":"places","type":"symbol","source":"omt","source-layer":"place","filter":["in","class","city","town"],
             "layout":{"text-field":["coalesce",["get","name:fr"],["get","name"]],"text-font":["Noto Sans Regular"],
                "text-size":["interpolate",["linear"],["zoom"],4,10,12,15]},
             "paint":{"text-color":"${c.onSurfaceVariant.hex()}","text-halo-color":"${c.surface.hex()}","text-halo-width":1.5}}
  ]}
        """.trimIndent()
    }
}

@Composable
fun ParcelMap(
    points: List<MapPoint>,
    interactive: Boolean,
    modifier: Modifier = Modifier,
    onPointClick: ((MapPoint?) -> Unit)? = null,
    focusIndex: Int? = null,
) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val style = remember(scheme, points) { ThemedMapStyle.build(scheme, points) }
    val mapView = remember {
        MapLibre.getInstance(context)
        // textureMode : permet l'arrondi des coins et les transitions partagées
        MapView(context, MapLibreMapOptions.createFromAttributes(context).textureMode(true)).apply { onCreate(null) }
    }
    var map by remember { mutableStateOf<MapLibreMap?>(null) }
    var loaded by remember { mutableStateOf<Style?>(null) }

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val obs = LifecycleEventObserver { _, e ->
            when (e) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                else -> Unit
            }
        }
        lifecycle.addObserver(obs)
        onDispose {
            lifecycle.removeObserver(obs)
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) mapView.onPause()
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) mapView.onStop()
            mapView.onDestroy()
        }
    }

    LaunchedEffect(Unit) {
        mapView.getMapAsync { m ->
            m.uiSettings.apply {
                isCompassEnabled = false; isRotateGesturesEnabled = false; isTiltGesturesEnabled = false
                isLogoEnabled = false; isAttributionEnabled = false; setAllGesturesEnabled(interactive)
            }
            map = m
        }
    }
    LaunchedEffect(map, style) {
        val m = map ?: return@LaunchedEffect
        m.setStyle(Style.Builder().fromJson(style)) { s -> loaded = s; fitCamera(m, points) }
    }

    // Clic sur un point → étape associée (via queryRenderedFeatures sur la couche des points)
    LaunchedEffect(map, loaded, onPointClick) {
        val m = map ?: return@LaunchedEffect
        val click = onPointClick ?: return@LaunchedEffect
        val listener = object : MapLibreMap.OnMapClickListener {
            override fun onMapClick(latLng: LatLng): Boolean {
                val screen = m.projection.toScreenLocation(latLng)
                val feats = m.queryRenderedFeatures(screen, "stops", "current", "current-halo")
                val f = feats.firstOrNull() ?: run { click(null); return false }
                val lat = f.getNumberProperty("lat")?.toDouble()
                val lon = f.getNumberProperty("lon")?.toDouble()
                val p = points.firstOrNull { it.lat == lat && it.lon == lon } ?: run { click(null); return false }
                click(p)
                return true
            }
        }
        m.addOnMapClickListener(listener)
    }

    // Étape ciblée par les flèches ‹ › : traveling caméra vers le lieu
    LaunchedEffect(map, loaded, focusIndex) {
        val m = map ?: return@LaunchedEffect
        val i = focusIndex ?: return@LaunchedEffect
        val p = points.getOrNull(i) ?: return@LaunchedEffect
        m.easeCamera(CameraUpdateFactory.newLatLngZoom(LatLng(p.lat, p.lon), 12.0), 900)
    }

    // Halo « pulsant » sur la position actuelle
    val pulse = rememberInfiniteTransition(label = "pulse").animateFloat(
        10f, 22f, infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "r"
    )
    LaunchedEffect(loaded) {
        val s = loaded ?: return@LaunchedEffect
        snapshotFlow { pulse.value }.collect { v ->
            (s.getLayer("current-halo") as? CircleLayer)?.setProperties(PropertyFactory.circleRadius(v))
        }
    }

    AndroidView(factory = { mapView }, modifier = modifier)
}

private fun fitCamera(m: MapLibreMap, points: List<MapPoint>) {
    when (points.size) {
        0 -> m.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(46.6, 2.4), 4.2))
        1 -> m.easeCamera(CameraUpdateFactory.newLatLngZoom(LatLng(points[0].lat, points[0].lon), 10.0), 1400)
        else -> m.easeCamera(
            CameraUpdateFactory.newLatLngBounds(LatLngBounds.Builder().includes(points.map { LatLng(it.lat, it.lon) }).build(), 120),
            1400
        )
    }
}
