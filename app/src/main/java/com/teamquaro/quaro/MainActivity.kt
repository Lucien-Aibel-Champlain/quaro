package com.teamquaro.quaro

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import org.mapsforge.core.model.LatLong
import org.mapsforge.map.android.graphics.AndroidGraphicFactory
import org.mapsforge.map.android.util.AndroidUtil
import org.mapsforge.map.android.view.MapView
import org.mapsforge.map.datastore.MapDataStore
import org.mapsforge.map.layer.renderer.TileRendererLayer
import org.mapsforge.map.reader.MapFile
import org.mapsforge.map.rendertheme.internal.MapsforgeThemes
import java.io.FileInputStream
import android.widget.Button

/**
 * A very basic Android app example.
 *
 *
 * You'll need a map with filename berlin.map from download.mapsforge.org in device storage.
 */
class MainActivity : Activity() {
    private var mapView: MapView? = null
    private lateinit var next_Activity_button: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        /*
         * Before you make any calls on the mapsforge library, you need to initialize the
         * AndroidGraphicFactory. Behind the scenes, this initialization process gathers a bit of
         * information on your device, such as the screen resolution, that allows mapsforge to
         * automatically adapt the rendering for the device.
         * If you forget this step, your app will crash. You can place this code, like in the
         * Samples app, in the Android Application class. This ensures it is created before any
         * specific activity. But it can also be created in the onCreate() method in your activity.
         */
        AndroidGraphicFactory.createInstance(getApplication())

        /*
         * A MapView is an Android View (or ViewGroup) that displays a mapsforge map. You can have
         * multiple MapViews in your app or even a single Activity. Have a look at the mapviewer.xml
         * on how to create a MapView using the Android XML Layout definitions.
         */
        setContentView(R.layout.mapviewer)
        mapView = findViewById<MapView?>(R.id.mapView)

        // by ID we can use each component which id is assign in xml file
        // use findViewById() to get the Button
        next_Activity_button = findViewById(R.id.camera_screen_button)

        // Add_button add clicklistener
        next_Activity_button.setOnClickListener {
            // Intents are objects of the android.content.Intent type. Your code can send them to the Android system defining
            // the components you are targeting. Intent to start an activity called SecondActivity with the following code.
            val intent = Intent(this, CameraActivity::class.java)
            // start the activity connect to the specified class
            startActivity(intent)
        }

        /*
         * Open map.
         */
        val intent =
            Intent(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) Intent.ACTION_OPEN_DOCUMENT else Intent.ACTION_GET_CONTENT)
        intent.addCategory(Intent.CATEGORY_OPENABLE)
        intent.setType("*/*")
        startActivityForResult(intent, SELECT_MAP_FILE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == SELECT_MAP_FILE && resultCode == RESULT_OK) {
            if (data != null) {
                val uri = data.getData()
                openMap(uri!!)
            }
        }
    }

    private fun openMap(uri: Uri) {
        try {
            /*
             * We then make some simple adjustments, such as showing a scale bar and zoom controls.
             */
            mapView!!.getMapScaleBar().setVisible(true)
            mapView!!.setBuiltInZoomControls(true)

            /*
             * To avoid redrawing all the tiles all the time, we need to set up a tile cache with an
             * utility method.
             */
            val tileCache = AndroidUtil.createTileCache(
                this, "mapcache",
                mapView!!.getModel().displayModel.getTileSize(), 1f,
                mapView!!.getModel().frameBufferModel.getOverdrawFactor()
            )

            /*
             * Now we need to set up the process of displaying a map. A map can have several layers,
             * stacked on top of each other. A layer can be a map or some visual elements, such as
             * markers. Here we only show a map based on a mapsforge map file. For this we need a
             * TileRendererLayer. A TileRendererLayer needs a TileCache to hold the generated map
             * tiles, a map file from which the tiles are generated and Rendertheme that defines the
             * appearance of the map.
             */
            val fis = getContentResolver().openInputStream(uri) as FileInputStream?
            val mapDataStore: MapDataStore = MapFile(fis)
            val tileRendererLayer = TileRendererLayer(
                tileCache, mapDataStore,
                mapView!!.getModel().mapViewPosition, AndroidGraphicFactory.INSTANCE
            )
            tileRendererLayer.setXmlRenderTheme(MapsforgeThemes.MOTORIDER)

            /*
             * On its own a tileRendererLayer does not know where to display the map, so we need to
             * associate it with our mapView.
             */
            mapView!!.getLayerManager().getLayers().add(tileRendererLayer)

            /*
             * The map also needs to know which area to display and at what zoom level.
             * Note: this map position is specific to Berlin area.
             */
            mapView!!.setCenter(LatLong(44.4210, -72.5894))
            mapView!!.setZoomLevel(12.toByte())
        } catch (e: Exception) {
            /*
             * In case of map file errors avoid crash, but developers should handle these cases!
             */
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        /*
         * Whenever your activity exits, some cleanup operations have to be performed lest your app
         * runs out of memory.
         */
        mapView!!.destroyAll()
        AndroidGraphicFactory.clearResourceMemoryCache()
        super.onDestroy()
    }

    companion object {
        // Request code for selecting a map file
        private const val SELECT_MAP_FILE = 0
    }
}