package org.example.view;

import org.example.controller.StatusController;
import org.example.utilities.TilesUtilities;
import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.OSMTileFactoryInfo;
import org.jxmapviewer.cache.FileBasedLocalCache;
import org.jxmapviewer.input.CenterMapListener;
import org.jxmapviewer.input.PanKeyListener;
import org.jxmapviewer.input.PanMouseInputListener;
import org.jxmapviewer.input.ZoomMouseWheelListenerCursor;
import org.jxmapviewer.viewer.DefaultTileFactory;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.TileFactoryInfo;

import javax.swing.event.MouseInputListener;
import java.io.File;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Classe di utilità responsabile dell’inizializzazione della mappa JXMapViewer.
 * <p>
 * Funzionalità principali:
 * <ul>
 *     <li>Configurazione TileFactory OpenStreetMap (HTTPS)</li>
 *     <li>Cache locale su disco per migliorare le performance</li>
 *     <li>Impostazione posizione e zoom iniziali</li>
 *     <li>Abilitazione controlli di navigazione (zoom, pan, center)</li>
 *     <li>Monitor periodico della connettività tramite {@link StatusController}</li>
 * </ul>
 *
 * La mappa viene restituita già pronta per essere inserita nella UI.
 */
public class MapInitializer {

    /**
     * Crea e configura una mappa JXMapViewer con:
     * <ul>
     *     <li>Tile OpenStreetMap</li>
     *     <li>Cache locale</li>
     *     <li>Zoom e posizione iniziali (Roma)</li>
     *     <li>Controlli mouse e tastiera</li>
     *     <li>Monitor connettività ogni 30 secondi</li>
     * </ul>
     *
     * @param statusController controller che fornisce informazioni sulla connessione
     * @return JXMapViewer configurato e pronto all’uso
     */
    public static JXMapViewer creaMappaBase(StatusController statusController) {

        // Configura OpenStreetMap tiles (HTTPS)
        TileFactoryInfo info = new OSMTileFactoryInfo(
                "OpenStreetMap",
                "https://tile.openstreetmap.org"
        );

        DefaultTileFactory tileFactory = new DefaultTileFactory(info);

        // Cache locale in tmpdir
        File cacheDir = new File(System.getProperty("java.io.tmpdir"), "jxmapviewer2");
        tileFactory.setLocalCache(new FileBasedLocalCache(cacheDir, false));

        // Inizializza viewer
        JXMapViewer mapViewer = new JXMapViewer();
        mapViewer.setTileFactory(tileFactory);

        // Utility per calcoli tiles
        TilesUtilities tilesUtilities = new TilesUtilities();

        // Esempio calcolo tile iniziale Roma (zoom 7)
        GeoPosition roma = new GeoPosition(41.8902, 12.4922);
        int zoomIniziale = 7;
        int[] tileXY = TilesUtilities.latLonToTile(
                roma.getLatitude(),
                roma.getLongitude(),
                zoomIniziale
        );
        System.out.println("Tile iniziale (zoom " + zoomIniziale + "): x=" + tileXY[0] + ", y=" + tileXY[1]);

        // Posizione e zoom iniziali
        mapViewer.setZoom(zoomIniziale);
        mapViewer.setAddressLocation(roma);

        // Listener zoom e pan (mouse + tastiera)
        mapViewer.addMouseWheelListener(new ZoomMouseWheelListenerCursor(mapViewer));
        MouseInputListener panListener = new PanMouseInputListener(mapViewer);
        mapViewer.addMouseListener(panListener);
        mapViewer.addMouseMotionListener(panListener);
        mapViewer.addKeyListener(new PanKeyListener(mapViewer));
        mapViewer.addMouseListener(new CenterMapListener(mapViewer));

        // Monitor connettività ogni 30s
        Timer timer = new Timer(true);
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                boolean online = statusController.isOnline();
                System.out.println("Stato connessione: " + statusController.getStatusText()
                        + " (online=" + online + ")");
            }
        }, 0, 30000);

        return mapViewer;
    }
}
