package org.example.utilities;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Servizio responsabile del download dei feed GTFS-realtime tramite HTTP.
 * <p>
 * Questa classe:
 * <ul>
 *     <li>Gestisce richieste HTTP verso endpoint GTFS-RT (TripUpdate, VehiclePositions)</li>
 *     <li>Configura timeout, redirect e gestione degli header</li>
 *     <li>Restituisce il body protobuf come array di byte</li>
 *     <li>Fornisce metodi shortcut per TripUpdate e VehiclePositions</li>
 * </ul>
 */
public class RealTimeFetcher {

    /** URL del feed GTFS-realtime TripUpdate (ritardi) */
    private final String tripUrl;

    /** URL del feed GTFS-realtime VehiclePositions (posizioni bus) */
    private final String vehicleUrl;

    /** Client HTTP configurato con timeout e redirect */
    private final HttpClient httpClient;

    /**
     * Costruttore.
     * <p>
     * Inizializza un {@link HttpClient} ottimizzato per richieste GTFS-realtime:
     * <ul>
     *     <li>Redirect automatici</li>
     *     <li>Timeout connessione 10s</li>
     * </ul>
     *
     * @param tripUrl URL del feed TripUpdate
     * @param vehicleUrl URL del feed VehiclePositions
     */
    public RealTimeFetcher(String tripUrl, String vehicleUrl) {
        this.tripUrl = tripUrl;
        this.vehicleUrl = vehicleUrl;

        this.httpClient = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.ALWAYS)
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * Scarica un feed GTFS-realtime generico tramite HTTP GET.
     * <p>
     * Restituisce il body della risposta come array di byte (protobuf).
     * <br>
     * Include log di debug su header e primi byte del feed.
     *
     * @param url URL del feed da scaricare
     * @return contenuto protobuf del feed
     * @throws IOException errore di rete o risposta non valida
     * @throws InterruptedException se la richiesta viene interrotta
     */
    public byte[] fetch(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build();

        HttpResponse<byte[]> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofByteArray()
        );

        System.out.println("GTFS-RT Content-Type: " +
                response.headers().firstValue("Content-Type").orElse("?"));
        System.out.println("GTFS-RT Content-Encoding: " +
                response.headers().firstValue("Content-Encoding").orElse("?"));
        System.out.println("GTFS-RT Status: " + response.statusCode());

        byte[] body = response.body();
        System.out.println("RAW BYTES (primi 80):");
        for (int i = 0; i < Math.min(80, body.length); i++) {
            System.out.printf("%02X ", body[i]);
        }
        System.out.println("\n");

        if (response.statusCode() < 200 || response.statusCode() >= 400) {
            throw new IOException("HTTP error " + response.statusCode());
        }

        return body;
    }

    /**
     * Shortcut per scaricare il feed TripUpdate (ritardi).
     *
     * @return byte[] protobuf del feed TripUpdate
     */
    public byte[] fetchTripFeed() throws IOException, InterruptedException {
        return fetch(tripUrl);
    }

    /**
     * Shortcut per scaricare il feed VehiclePositions (posizioni bus).
     *
     * @return byte[] protobuf del feed VehiclePositions
     */
    public byte[] fetchVehicleFeed() throws IOException, InterruptedException {
        return fetch(vehicleUrl);
    }

    /**
     * Restituisce l’URL del feed VehiclePositions.
     *
     * @return URL del feed posizioni bus
     */
    public String getVehicleUrl() { return vehicleUrl; }
}
