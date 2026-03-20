package org.example.controller;

import org.example.model.Routes;
import org.example.model.Stops;
import org.example.model.WayPointModel;
import org.example.utilities.RealTimeBusService;
import org.example.utilities.RealTimeDelayService;
import org.example.view.InfoTimeView;
import org.example.view.HomeView;

import org.jxmapviewer.viewer.*;

import javax.swing.*;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Controller responsabile della gestione della mappa principale.
 * Si occupa di:
 * <ul>
 *     <li>Mostrare waypoint singoli o multipli</li>
 *     <li>Disegnare shape di percorsi e fermate</li>
 *     <li>Visualizzare bus in tempo reale</li>
 *     <li>Mostrare statistiche sui ritardi tramite popup</li>
 * </ul>
 */
public class MapController {

    /** Vista principale della mappa */
    private final HomeView homeView;

    /** Servizio che fornisce dati sui ritardi in tempo reale */
    private final RealTimeDelayService delayService;

    /** Frame principale dell'applicazione */
    private final JFrame mainFrame;

    /**
     * Costruttore del controller della mappa.
     * Inizializza la vista, i servizi e registra i listener necessari.
     *
     * @param homeView vista principale della mappa
     * @param delayService servizio realtime per i ritardi
     * @param mainFrame frame principale dell'applicazione
     */
    public MapController(HomeView homeView,
                         RealTimeDelayService delayService,
                         JFrame mainFrame) {

        this.homeView = homeView;
        this.delayService = delayService;
        this.mainFrame = mainFrame;

        homeView.getInfoTimeButton().addActionListener(e -> onInfoTimeClicked());
    }

    /**
     * Mostra un singolo waypoint sulla mappa e centra la visuale su di esso.
     *
     * @param wp waypoint da visualizzare
     */
    public void showWaypoint(WayPointModel wp) {
        homeView.setSingleWaypoint(wp);
        homeView.getMapViewer().setCenterPosition(wp.getPosition());
        homeView.getMapViewer().setZoom(4);
    }

    /**
     * Trova il punto della shape più vicino alla posizione di una fermata.
     * Se nessun punto è disponibile, restituisce la posizione originale.
     *
     * @param stopPos posizione della fermata
     * @param routeShape lista dei punti della shape del percorso
     * @return punto più vicino sulla shape
     */
    public GeoPosition snapToShape(GeoPosition stopPos, List<GeoPosition> routeShape) {
        GeoPosition best = null;
        double bestDist = Double.MAX_VALUE;

        for (GeoPosition gp : routeShape) {
            double dLat = gp.getLatitude()  - stopPos.getLatitude();
            double dLon = gp.getLongitude() - stopPos.getLongitude();
            double dist2 = dLat*dLat + dLon*dLon;

            if (dist2 < bestDist) {
                bestDist = dist2;
                best = gp;
            }
        }

        return (best != null) ? best : stopPos;
    }

    /**
     * Mostra sulla mappa la shape di una rotta e le fermate associate.
     * Se disponibili, le fermate vengono allineate alla shape tramite snap.
     *
     * @param routeShape lista dei punti della shape del percorso
     * @param stopsOnTrip fermate appartenenti al trip
     * @param route rotta GTFS associata
     */
    public void showRouteWithStops(List<GeoPosition> routeShape, List<Stops> stopsOnTrip, Routes route) {

        System.out.println("DEBUG showRouteWithStops: stopsOnTrip = "
                + (stopsOnTrip == null ? 0 : stopsOnTrip.size()));

        if (routeShape != null && !routeShape.isEmpty()) {
            homeView.showRoute(routeShape, route);
            homeView.getMapViewer().setCenterPosition(routeShape.get(0));
            homeView.getMapViewer().setZoom(6);
        }

        if (stopsOnTrip != null && !stopsOnTrip.isEmpty()) {
            LinkedHashSet<WayPointModel> waypoints = new LinkedHashSet<>();

            for (Stops stop : stopsOnTrip) {
                GeoPosition stopPos = new GeoPosition(stop.getStop_lat(), stop.getStop_lon());
                GeoPosition placePos = (routeShape != null && !routeShape.isEmpty())
                        ? snapToShape(stopPos, routeShape)
                        : stopPos;

                WayPointModel wp = new WayPointModel(stop.getStop_id(), stop.getStop_name(), placePos);
                waypoints.add(wp);
            }

            homeView.setWaypoints(waypoints);

            WayPointModel firstWp = waypoints.iterator().next();
            if (firstWp != null) {
                homeView.getMapViewer().setCenterPosition(firstWp.getPosition());
                homeView.getMapViewer().setZoom(6);
            }
        } else {
            if (routeShape != null && !routeShape.isEmpty()) {
                homeView.setWaypoints(new LinkedHashSet<>());
                homeView.getMapViewer().setCenterPosition(routeShape.get(0));
                homeView.getMapViewer().setZoom(6);
            }
        }
    }

    /**
     * Mostra i bus in tempo reale sulla mappa come waypoint.
     *
     * @param buses lista dei bus realtime
     */
    public void showRealTimeBuses(List<RealTimeBusService.RealTimeBus> buses) {
        LinkedHashSet<WayPointModel> waypoints = new LinkedHashSet<>();

        for (RealTimeBusService.RealTimeBus bus : buses) {
            WayPointModel wp = new WayPointModel(null, bus.routeShortName, bus.position);
            wp.setLabel(bus.routeShortName);
            waypoints.add(wp);
        }

        System.out.println("DEBUG bus waypoints n=" + waypoints.size());

        homeView.setBusWaypoints(waypoints);
    }

    /**
     * Gestisce il click sul pulsante delle informazioni sui ritardi.
     * Recupera le statistiche globali e le mostra in una finestra dedicata.
     */
    private void onInfoTimeClicked() {
        List<RealTimeDelayService.LineDelayStats> stats =
                delayService.computeGlobalStats();

        if (stats.isEmpty()) {
            JOptionPane.showMessageDialog(mainFrame,
                    "Nessun dato realtime disponibile.",
                    "Info ritardi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        InfoTimeView dialog = new InfoTimeView(mainFrame);
        dialog.updateData(stats);
        dialog.setVisible(true);
    }

    /**
     * Restituisce la vista principale della mappa.
     *
     * @return istanza di {@link HomeView}
     */
    public HomeView getMapView() {
        return homeView;
    }

}
