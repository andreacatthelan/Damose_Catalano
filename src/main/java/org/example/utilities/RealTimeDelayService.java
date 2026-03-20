package org.example.utilities;

import com.google.transit.realtime.GtfsRealtime.FeedEntity;
import com.google.transit.realtime.GtfsRealtime.FeedMessage;
import com.google.transit.realtime.GtfsRealtime.TripUpdate;
import org.example.model.Routes;
import org.example.model.SearchModel;
import org.example.model.Trips;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servizio che elabora i ritardi GTFS-realtime (TripUpdate) e li collega ai dati statici GTFS.
 * <p>
 * Funzionalità principali:
 * <ul>
 *     <li>Scarica i feed GTFS-RT con caching (30 secondi)</li>
 *     <li>Calcola ritardi per una fermata specifica, raggruppati per linea</li>
 *     <li>Applica fallback quando mancano StopTimeUpdate</li>
 *     <li>Calcola statistiche globali di puntualità per tutte le linee</li>
 * </ul>
 *
 * Utilizza:
 * <ul>
 *     <li>{@link RealTimeFetcher} per scaricare i feed protobuf</li>
 *     <li>{@link RealTimeParser} per decodificare i TripUpdate</li>
 *     <li>{@link SearchModel} per collegare trip_id → route e stop_id</li>
 * </ul>
 */
public class RealTimeDelayService {

    /** Componente che scarica i feed GTFS-realtime */
    private final RealTimeFetcher fetcher;

    /** Parser protobuf per TripUpdate */
    private final RealTimeParser parser;

    /** Modello statico GTFS per lookup di trip, route e stop */
    private final SearchModel searchModel;

    /** Cache dei dati TripUpdate (per evitare richieste troppo frequenti) */
    private byte[] lastTripData;
    private long lastFetchEpochMillis = 0;
    private static final long CACHE_MS = 30_000;

    /** Lookup veloce: trip_id → Trips */
    private final Map<String, Trips> tripsById;

    /** Lookup veloce: route_id → Routes */
    private final Map<String, Routes> routesById;

    /** Set delle coppie valide (trip_id + stop_id) dai dati statici */
    private final Set<String> validTripStopPairs;

    /**
     * Costruttore.
     * <p>
     * Prepara tutte le strutture dati necessarie per collegare feed realtime e dati statici.
     *
     * @param fetcher componente che scarica i feed GTFS-RT
     * @param parser parser protobuf per TripUpdate
     * @param searchModel modello statico GTFS
     */
    public RealTimeDelayService(RealTimeFetcher fetcher,
                                RealTimeParser parser,
                                SearchModel searchModel) {
        this.fetcher = fetcher;
        this.parser = parser;
        this.searchModel = searchModel;

        this.tripsById = searchModel.tripsList.stream()
                .collect(Collectors.toMap(Trips::getTrip_id, t -> t, (a, b) -> a));

        this.routesById = searchModel.routesList.stream()
                .collect(Collectors.toMap(Routes::getRoute_id, r -> r, (a, b) -> a));

        this.validTripStopPairs = searchModel.stopTimesList.stream()
                .map(st -> st.getTrip_id() + "#" + st.getStopId())
                .collect(Collectors.toSet());
    }

    /**
     * Scarica i dati GTFS-realtime TripUpdate con caching di 30 secondi.
     *
     * @return byte[] protobuf del feed
     */
    private byte[] getTripDataCached() throws IOException, InterruptedException {
        long now = System.currentTimeMillis();
        if (lastTripData == null || now - lastFetchEpochMillis > CACHE_MS) {
            lastTripData = fetcher.fetchTripFeed();
            lastFetchEpochMillis = now;
            System.out.println(">>> FETCH GTFS-RT (nuovo)");
        } else {
            System.out.println(">>> RIUSO GTFS-RT (cache)");
        }
        return lastTripData;
    }

    /** Cache temporanea: trip_id → delay in secondi */
    Map<String, Integer> delayByTrip = new HashMap<>();

    /**
     * Restituisce i ritardi realtime per una fermata specifica, raggruppati per linea.
     * <p>
     * Logica:
     * <ul>
     *     <li>Scarica TripUpdate (con cache)</li>
     *     <li>Calcola un ritardo "di fallback" per ogni trip</li>
     *     <li>Per ogni StopTimeUpdate, cerca match esatto con stopId</li>
     *     <li>Se non c’è match, usa il ritardo del trip come fallback</li>
     * </ul>
     *
     * @param stopId fermata da analizzare
     * @return mappa route_short_name → lista ritardi in secondi, oppure null in caso di errore
     */
    public Map<String, List<Integer>> getAllDelaysForStop(String stopId) {
        Map<String, List<Integer>> delays = new HashMap<>();

        byte[] tripData;
        try {
            tripData = getTripDataCached();
        } catch (Exception e) {
            System.err.println("Errore fetch realtime: " + e.getMessage());
            return null;
        }

        try {
            FeedMessage feed = parser.parseTripFeed(tripData);

            // ===== PASSAGGIO 1: delay aggregato per trip =====
            for (FeedEntity entity : feed.getEntityList()) {
                if (!entity.hasTripUpdate()) continue;

                TripUpdate tripUpdate = entity.getTripUpdate();
                String tripId = tripUpdate.getTrip().getTripId();
                if (tripId == null || tripId.isEmpty()) continue;

                for (TripUpdate.StopTimeUpdate stu : tripUpdate.getStopTimeUpdateList()) {
                    int delaySeconds = 0;
                    if (stu.hasArrival() && stu.getArrival().hasDelay()) {
                        delaySeconds = stu.getArrival().getDelay();
                    } else if (stu.hasDeparture() && stu.getDeparture().hasDelay()) {
                        delaySeconds = stu.getDeparture().getDelay();
                    } else {
                        continue;
                    }
                    delayByTrip.put(tripId, delaySeconds);
                    break;
                }
            }

            // ===== PASSAGGIO 2: ritardi per stop specifico =====
            for (FeedEntity entity : feed.getEntityList()) {
                if (!entity.hasTripUpdate()) continue;

                TripUpdate tripUpdate = entity.getTripUpdate();
                String tripId = tripUpdate.getTrip().getTripId();
                if (tripId == null || tripId.isEmpty()) continue;

                Trips staticTrip = tripsById.get(tripId);
                if (staticTrip == null) continue;

                Routes route = routesById.get(staticTrip.getRoute_id());
                if (route == null || route.getRoute_short_name() == null) continue;

                String routeShortName = route.getRoute_short_name();
                boolean foundExactStop = false;

                for (TripUpdate.StopTimeUpdate stu : tripUpdate.getStopTimeUpdateList()) {

                    if (stu.hasStopId() && stopId.equals(stu.getStopId())) {

                        int delaySeconds = 0;
                        if (stu.hasArrival() && stu.getArrival().hasDelay()) {
                            delaySeconds = stu.getArrival().getDelay();
                        } else if (stu.hasDeparture() && stu.getDeparture().hasDelay()) {
                            delaySeconds = stu.getDeparture().getDelay();
                        }

                        delays.computeIfAbsent(routeShortName, k -> new ArrayList<>())
                                .add(delaySeconds);

                        foundExactStop = true;
                    }
                }

                if (!foundExactStop && delayByTrip.containsKey(tripId)) {
                    int delaySeconds = delayByTrip.get(tripId);
                    delays.computeIfAbsent(routeShortName, k -> new ArrayList<>())
                            .add(delaySeconds);
                }
            }

        } catch (IOException e) {
            System.err.println("Errore parse realtime: " + e.getMessage());
            return null;
        }

        return delays;
    }

    /**
     * DTO che rappresenta statistiche aggregate di ritardo per una linea.
     */
    public static class LineDelayStats {
        public final String routeShortName;
        public final double onTimePercent;
        public final double latePercent;
        public final double avgDelayMinutes;

        public LineDelayStats(String routeShortName,
                              double onTimePercent,
                              double latePercent,
                              double avgDelayMinutes) {
            this.routeShortName = routeShortName;
            this.onTimePercent = onTimePercent;
            this.latePercent = latePercent;
            this.avgDelayMinutes = avgDelayMinutes;
        }
    }

    /**
     * Calcola statistiche globali di puntualità per tutte le linee presenti nel feed.
     * <p>
     * Per ogni linea calcola:
     * <ul>
     *     <li>% corse in orario (±5 minuti)</li>
     *     <li>% corse in ritardo</li>
     *     <li>ritardo medio in minuti</li>
     * </ul>
     *
     * @return lista di statistiche per linea
     */
    public List<LineDelayStats> computeGlobalStats() {
        List<LineDelayStats> stats = new ArrayList<>();

        byte[] tripData;
        try {
            tripData = getTripDataCached();
        } catch (Exception e) {
            System.err.println("Errore fetch realtime: " + e.getMessage());
            return stats;
        }

        try {
            FeedMessage feed = parser.parseTripFeed(tripData);
            Map<String, List<Integer>> delaysByRoute = new HashMap<>();

            final int THRESHOLD_SEC = 5 * 60;

            for (FeedEntity entity : feed.getEntityList()) {
                if (!entity.hasTripUpdate()) continue;

                TripUpdate tripUpdate = entity.getTripUpdate();
                String tripId = tripUpdate.getTrip().getTripId();
                if (tripId == null || tripId.isEmpty()) continue;

                Trips staticTrip = tripsById.get(tripId);
                if (staticTrip == null) continue;

                Routes route = routesById.get(staticTrip.getRoute_id());
                if (route == null || route.getRoute_short_name() == null) continue;

                String routeShortName = route.getRoute_short_name();

                for (TripUpdate.StopTimeUpdate stu : tripUpdate.getStopTimeUpdateList()) {
                    int delaySeconds = 0;
                    if (stu.hasArrival() && stu.getArrival().hasDelay()) {
                        delaySeconds = stu.getArrival().getDelay();
                    } else if (stu.hasDeparture() && stu.getDeparture().hasDelay()) {
                        delaySeconds = stu.getDeparture().getDelay();
                    } else {
                        continue;
                    }

                    delaysByRoute
                            .computeIfAbsent(routeShortName, k -> new ArrayList<>())
                            .add(delaySeconds);
                }
            }

            for (Map.Entry<String, List<Integer>> e : delaysByRoute.entrySet()) {
                String route = e.getKey();
                List<Integer> delays = e.getValue();
                if (delays.isEmpty()) continue;

                int total = delays.size();
                int onTime = 0;
                int late = 0;
                long sum = 0;

                for (int d : delays) {
                    sum += d;
                    if (Math.abs(d) <= THRESHOLD_SEC) {
                        onTime++;
                    } else {
                        late++;
                    }
                }

                double onTimePct   = 100.0 * onTime / total;
                double latePct     = 100.0 * late  / total;
                double avgDelayMin = (sum / (double) total) / 60.0;

                stats.add(new LineDelayStats(route, onTimePct, latePct, avgDelayMin));
            }

        } catch (IOException e) {
            System.err.println("Errore parse realtime: " + e.getMessage());
        }

        return stats;
    }
}
