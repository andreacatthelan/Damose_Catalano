package org.example.utilities;

import com.google.transit.realtime.GtfsRealtime;
import org.example.model.Routes;
import org.example.model.SearchModel;
import org.example.model.Trips;
import org.jxmapviewer.viewer.GeoPosition;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Servizio che gestisce il download e il filtraggio dei dati GTFS-realtime
 * relativi alle posizioni dei veicoli (VehiclePositions).
 * <p>
 * Questo componente:
 * <ul>
 *     <li>Scarica i dati protobuf tramite {@link RealTimeFetcher}</li>
 *     <li>Collega i dati realtime ai dati statici GTFS (Trips, Routes)</li>
 *     <li>Filtra i bus per linea e shape</li>
 *     <li>Restituisce oggetti semplici e utilizzabili per la mappa</li>
 * </ul>
 */
public class RealTimeBusService {

    /** Fetcher che scarica i dati GTFS-realtime (VehiclePositions) */
    private final RealTimeFetcher realTimeFetcher;

    /** Modello statico GTFS per lookup di trip, route e shape */
    private final SearchModel searchModel;

    /** Mappa veloce: trip_id → Trips */
    private final Map<String, Trips> tripsById;

    /** Mappa veloce: route_id → Routes */
    private final Map<String, Routes> routesById;

    /**
     * Costruttore.
     * <p>
     * Prepara lookup veloci per trip e route basati sui dati statici GTFS.
     *
     * @param realTimeFetcher componente che scarica i feed realtime
     * @param searchModel modello statico GTFS
     */
    public RealTimeBusService(RealTimeFetcher realTimeFetcher, SearchModel searchModel) {
        this.realTimeFetcher = realTimeFetcher;
        this.searchModel = searchModel;

        this.tripsById = searchModel.tripsList.stream()
                .collect(Collectors.toMap(Trips::getTrip_id, t -> t, (a, b) -> a));

        this.routesById = searchModel.routesList.stream()
                .collect(Collectors.toMap(Routes::getRoute_id, r -> r, (a, b) -> a));
    }

    /**
     * DTO semplice che rappresenta un bus in tempo reale.
     * <p>
     * Contiene:
     * <ul>
     *     <li>Numero linea (route_short_name)</li>
     *     <li>ID del trip</li>
     *     <li>Posizione GPS corrente</li>
     * </ul>
     */
    public static class RealTimeBus {
        public final String routeShortName;
        public final String tripId;
        public final GeoPosition position;

        public RealTimeBus(String routeShortName, String tripId, GeoPosition position) {
            this.routeShortName = routeShortName;
            this.tripId = tripId;
            this.position = position;
        }
    }

    /**
     * Metodo principale del servizio.
     * <p>
     * Scarica tutti i veicoli dal feed GTFS-realtime e restituisce solo quelli
     * che appartengono alla linea e alla shape specificate.
     *
     * <p>Filtri applicati:
     * <ul>
     *     <li>Il veicolo deve avere posizione GPS valida</li>
     *     <li>Il veicolo deve avere un trip_id valido</li>
     *     <li>Il trip deve esistere nei dati statici GTFS</li>
     *     <li>Se shapeIdFilter è impostato → il trip deve usare quella shape</li>
     *     <li>Se routeShortNameFilter è impostato → il trip deve appartenere a quella linea</li>
     * </ul>
     *
     * @param routeShortNameFilter numero linea da filtrare (es. "73"), oppure null per nessun filtro
     * @param shapeIdFilter shape_id da filtrare, oppure null per nessun filtro
     * @return lista di bus realtime filtrati
     *
     * @throws IOException se il feed non è scaricabile
     * @throws InterruptedException se il download viene interrotto
     */
    public List<RealTimeBus> getBusesForRouteAndShape(String routeShortNameFilter,
                                                      String shapeIdFilter)
            throws IOException, InterruptedException {

        byte[] vehicleData = realTimeFetcher.fetch(realTimeFetcher.getVehicleUrl());
        List<RealTimeBus> result = new ArrayList<>();

        GtfsRealtime.FeedMessage feed = GtfsRealtime.FeedMessage.parseFrom(vehicleData);

        for (GtfsRealtime.FeedEntity entity : feed.getEntityList()) {

            if (!entity.hasVehicle()) continue;

            GtfsRealtime.VehiclePosition vp = entity.getVehicle();

            if (!vp.hasPosition()) continue;
            GtfsRealtime.Position pos = vp.getPosition();
            if (!pos.hasLatitude() || !pos.hasLongitude()) continue;

            if (!vp.hasTrip() || !vp.getTrip().hasTripId()) continue;
            String tripId = vp.getTrip().getTripId();

            Trips staticTrip = tripsById.get(tripId);
            if (staticTrip == null) continue;

            // Filtro shape
            if (shapeIdFilter != null &&
                    (staticTrip.getShape_id() == null ||
                            !shapeIdFilter.equals(staticTrip.getShape_id()))) {
                continue;
            }

            // Trova la linea associata
            Routes route = routesById.get(staticTrip.getRoute_id());
            if (route == null || route.getRoute_short_name() == null) continue;

            String routeShortName = route.getRoute_short_name();

            // Filtro linea
            if (routeShortNameFilter != null &&
                    !routeShortNameFilter.equals(routeShortName)) {
                continue;
            }

            GeoPosition gp = new GeoPosition(pos.getLatitude(), pos.getLongitude());

            result.add(new RealTimeBus(routeShortName, tripId, gp));
        }

        return result;
    }
}
