package org.example.utilities;

import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URL;
import java.nio.file.*;
import javax.imageio.ImageIO;
import java.util.concurrent.*;

/**
 * Utility per la gestione delle tile OpenStreetMap.
 * <p>
 * Questa classe fornisce:
 * <ul>
 *     <li>Cache in memoria delle tile (thread-safe)</li>
 *     <li>Cache su disco per evitare download ripetuti</li>
 *     <li>Download asincrono delle tile tramite thread pool</li>
 *     <li>Conversione tra coordinate geografiche e coordinate tile</li>
 * </ul>
 *
 * Funziona come un sistema a tre livelli:
 * <ol>
 *     <li><b>Cache memoria</b> → accesso immediato</li>
 *     <li><b>Cache disco</b> → caricamento rapido senza rete</li>
 *     <li><b>Download asincrono</b> → evita blocchi della UI</li>
 * </ol>
 */
public class TilesUtilities {

    /** URL del server OpenStreetMap da cui scaricare le tile */
    private static final String TILE_SERVER = "https://tile.openstreetmap.org";

    /** Cartella locale dove salvare le tile scaricate */
    private static final String TILES_DIR = "tiles";

    /** Dimensione standard delle tile OSM (256x256 px) */
    private static final int TILE_SIZE = 256;

    /** Zoom minimo consentito */
    public static final int MIN_ZOOM = 10;

    /** Zoom massimo consentito */
    public static final int MAX_ZOOM = 16;

    /** Thread pool per download paralleli delle tile */
    private final ExecutorService downloadExecutor;

    /** Cache in memoria delle tile (thread-safe) */
    private final ConcurrentHashMap<String, BufferedImage> cache;

    /**
     * Costruttore.
     * <p>
     * Inizializza:
     * <ul>
     *     <li>Thread pool per download</li>
     *     <li>Cache in memoria</li>
     *     <li>Cartella locale per le tile</li>
     * </ul>
     */
    public TilesUtilities() {
        this.downloadExecutor = Executors.newFixedThreadPool(4);
        this.cache = new ConcurrentHashMap<>();

        try {
            Files.createDirectories(Paths.get(TILES_DIR));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Restituisce una tile OSM seguendo la pipeline:
     * <ol>
     *     <li>Cache memoria</li>
     *     <li>Cache disco</li>
     *     <li>Download asincrono</li>
     * </ol>
     *
     * @param zoom livello di zoom
     * @param x coordinata X della tile
     * @param y coordinata Y della tile
     * @return la tile se disponibile, altrimenti null (download in corso)
     */
    public BufferedImage getTile(int zoom, int x, int y) {
        zoom = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, zoom));

        String key = getTileKey(zoom, x, y);

        if (cache.containsKey(key)) {
            return cache.get(key);
        }

        File tileFile = getTileFile(zoom, x, y);
        if (tileFile.exists()) {
            try {
                BufferedImage img = ImageIO.read(tileFile);
                cache.put(key, img);
                return img;
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        downloadTileAsync(zoom, x, y);
        return null;
    }

    /**
     * Avvia il download di una tile in un thread separato.
     */
    private void downloadTileAsync(int zoom, int x, int y) {
        downloadExecutor.submit(() -> downloadTile(zoom, x, y));
    }

    /**
     * Scarica una tile dal server OSM, la salva su disco e la inserisce in cache.
     *
     * @param zoom livello di zoom
     * @param x coordinata X
     * @param y coordinata Y
     */
    private void downloadTile(int zoom, int x, int y) {
        String key = getTileKey(zoom, x, y);

        if (cache.containsKey(key)) {
            return;
        }

        try {
            File tileFile = getTileFile(zoom, x, y);
            tileFile.getParentFile().mkdirs();

            String urlString = String.format("%s/%d/%d/%d.png", TILE_SERVER, zoom, x, y);
            URL url = new URL(urlString);

            java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
            conn.setRequestProperty("User-Agent", "JavaMapViewer/1.0");

            BufferedImage img = ImageIO.read(conn.getInputStream());

            if (img != null) {
                ImageIO.write(img, "png", tileFile);
                cache.put(key, img);
            }

            Thread.sleep(100);

        } catch (Exception e) {
            System.err.println("Errore scaricamento tile " + zoom + "/" + x + "/" + y + ": " + e.getMessage());
        }
    }

    /**
     * Converte latitudine/longitudine in coordinate tile OSM.
     *
     * @param lat latitudine
     * @param lon longitudine
     * @param zoom livello di zoom
     * @return array {x, y}
     */
    public static int[] latLonToTile(double lat, double lon, int zoom) {
        int x = (int) Math.floor((lon + 180) / 360 * (1 << zoom));
        int y = (int) Math.floor((1 - Math.log(Math.tan(Math.toRadians(lat)) + 1 / Math.cos(Math.toRadians(lat))) / Math.PI) / 2 * (1 << zoom));
        return new int[]{x, y};
    }

    /**
     * Converte coordinate tile OSM in latitudine/longitudine (angolo alto-sinistra).
     *
     * @param x coordinata X
     * @param y coordinata Y
     * @param zoom livello di zoom
     * @return array {lat, lon}
     */
    public static double[] tileToLatLon(int x, int y, int zoom) {
        double n = Math.PI - 2 * Math.PI * y / (1 << zoom);
        double lat = Math.toDegrees(Math.atan(Math.sinh(n)));
        double lon = x / (double) (1 << zoom) * 360.0 - 180.0;
        return new double[]{lat, lon};
    }

    /**
     * Genera una chiave univoca per la cache in memoria.
     */
    private String getTileKey(int zoom, int x, int y) {
        return zoom + "" + x + "" + y;
    }

    /**
     * Restituisce il file locale corrispondente alla tile.
     */
    private File getTileFile(int zoom, int x, int y) {
        return new File(TILES_DIR + File.separator + zoom + File.separator + x + File.separator + y + ".png");
    }

    /**
     * Chiude il thread pool usato per i download.
     * Da chiamare alla chiusura dell'applicazione.
     */
    public void shutdown() {
        downloadExecutor.shutdown();
        try {
            downloadExecutor.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    /**
     * Restituisce la dimensione standard delle tile OSM.
     *
     * @return 256
     */
    public static int getTileSize() {
        return TILE_SIZE;
    }
}
