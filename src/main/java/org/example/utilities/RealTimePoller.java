package org.example.utilities;

import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Poller ciclico per feed GTFS-realtime.
 * <p>
 * Questa classe permette di:
 * <ul>
 *     <li>Scaricare periodicamente TripUpdate e VehiclePositions</li>
 *     <li>Inviare i dati scaricati a callback (consumer) definiti dal chiamante</li>
 *     <li>Gestire errori senza interrompere il ciclo di polling</li>
 *     <li>Impostare un intervallo fisso tra un ciclo e l'altro</li>
 * </ul>
 *
 * È utile per aggiornare periodicamente:
 * <ul>
 *     <li>la mappa con i bus in tempo reale</li>
 *     <li>le statistiche di ritardo</li>
 *     <li>la UI che mostra informazioni dinamiche</li>
 * </ul>
 */
public class RealTimePoller {

    /** Fetcher che effettua le richieste HTTP ai feed GTFS-RT */
    private final RealTimeFetcher fetcher;

    /** Intervallo tra una richiesta e l'altra (in secondi) */
    private final long intervalSeconds;

    /**
     * Costruttore.
     *
     * @param fetcher componente che scarica i feed GTFS-realtime
     * @param intervalSeconds intervallo tra i cicli di polling
     */
    public RealTimePoller(RealTimeFetcher fetcher, long intervalSeconds) {
        this.fetcher = fetcher;
        this.intervalSeconds = intervalSeconds;
    }

    /**
     * Avvia il polling per un numero definito di cicli.
     * <p>
     * Per ogni ciclo:
     * <ul>
     *     <li>Scarica TripUpdate (ritardi)</li>
     *     <li>Scarica VehiclePositions (posizioni bus)</li>
     *     <li>Invoca i consumer forniti dal chiamante</li>
     *     <li>Attende l'intervallo configurato prima del ciclo successivo</li>
     * </ul>
     *
     * Il polling continua anche in caso di errori temporanei.
     *
     * @param cycles numero di iterazioni da eseguire
     * @param tripFeedConsumer callback che riceve i byte del feed TripUpdate
     * @param vehicleFeedConsumer callback che riceve i byte del feed VehiclePositions
     * @throws InterruptedException se il thread viene interrotto durante la pausa
     */
    public void poll(int cycles,
                     Consumer<byte[]> tripFeedConsumer,
                     Consumer<byte[]> vehicleFeedConsumer)
            throws InterruptedException {

        for (int i = 0; i < cycles; i++) {
            try {
                byte[] tripData = fetcher.fetchTripFeed();
                byte[] vehicleData = fetcher.fetchVehicleFeed();

                if (tripFeedConsumer != null) {
                    tripFeedConsumer.accept(tripData);
                }
                if (vehicleFeedConsumer != null) {
                    vehicleFeedConsumer.accept(vehicleData);
                }

            } catch (Exception e) {
                System.err.println("Fetch error during poll: " + e.getMessage());
            }

            if (i < cycles - 1) {
                TimeUnit.SECONDS.sleep(intervalSeconds);
            }
        }
    }
}
