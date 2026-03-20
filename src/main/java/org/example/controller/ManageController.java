package org.example.controller;

import org.example.utilities.RealTimeBusService;
import org.example.utilities.RealTimeDelayService;
import org.example.model.*;
import org.example.utilities.RealTimeFetcher;
import org.example.utilities.RealTimePoller;
import org.example.view.ManageView;
import org.example.view.HomeView;
import org.jxmapviewer.viewer.GeoPosition;

import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import javax.swing.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.*;
import java.util.List;

/**
 * Controller responsabile della gestione dei popup informativi relativi a fermate e linee,
 * della sincronizzazione con la mappa, del recupero dei dati realtime e della gestione dei preferiti.
 * <p>
 * Coordina:
 * <ul>
 *     <li>Popup fermata</li>
 *     <li>Popup linea</li>
 *     <li>Waypoint e shape sulla mappa</li>
 *     <li>Orari statici e realtime</li>
 *     <li>Polling dei veicoli in tempo reale</li>
 *     <li>Preferiti (linee e fermate)</li>
 * </ul>
 */
public class ManageController {

    /** Vista popup per la gestione delle fermate */
    private ManageView stopManageView;

    /** Vista popup per la gestione delle linee */
    private ManageView routeManageView;

    /** Modello dati principale (GTFS statico) */
    private SearchModel searchModel;

    /** Frame principale dell'applicazione */
    private JFrame parentFrame;

    /** Controller della mappa */
    private MapController mapController;

    /** Vista principale della mappa */
    private HomeView homeView;

    /** Controller dello stato online/offline */
    private StatusController statusController;

    /** Servizio per il recupero dei dati realtime */
    private RealTimeFetcher realTimeFetcher;

    /** Servizio per il calcolo dei ritardi realtime */
    private RealTimeDelayService realTimeDelayService;

    /** Servizio per il recupero dei veicoli realtime */
    private RealTimeBusService realTimeBusService;

    /** ID dell’ultimo trip mostrato */
    private String lastChosenTripId;

    /** Lista delle fermate dell’ultimo trip mostrato */
    private List<Stops> lastStopsForTrip = List.of();

    /** ID dell’ultima fermata mostrata */
    private String lastStopId;

    /** Controller dei preferiti */
    private FavoriteController favoriteController;

    /** Timer per aggiornamenti veicoli (non utilizzato direttamente) */
    private javax.swing.Timer vehicleTimer;

    /** Poller per aggiornamenti realtime */
    private RealTimePoller realTimePoller;

    /** Thread dedicato al polling dei veicoli realtime */
    private Thread vehiclePollThread;

    /** Flag per evitare ripetizioni di messaggi di errore realtime */
    private boolean realtimeWarningShown = false;

    /** Flag che indica se il popup fermata è visibile */
    private boolean stopPopupVisible = false;

    /** Flag che indica se il popup linea è visibile */
    private boolean routePopupVisible = false;

    /**
     * Costruttore principale del ManageController.
     * Inizializza viste, servizi, listener e poller realtime.
     *
     * @param parentFrame frame principale dell’applicazione
     * @param searchModel modello GTFS statico
     * @param favoriteController controller dei preferiti (può essere null)
     * @param mapController controller della mappa
     * @param homeView vista principale della mappa
     * @param statusController controller dello stato online/offline
     * @param realTimeFetcher servizio per il fetch realtime
     * @param realTimeDelayService servizio per il calcolo ritardi realtime
     * @param realTimeBusService servizio per i veicoli realtime
     */
    public ManageController(JFrame parentFrame, SearchModel searchModel, FavoriteController favoriteController,
                            MapController mapController, HomeView homeView, StatusController statusController,
                            RealTimeFetcher realTimeFetcher, RealTimeDelayService realTimeDelayService,
                            RealTimeBusService realTimeBusService) {

        this.parentFrame = parentFrame;
        this.searchModel = searchModel;
        this.favoriteController = favoriteController;
        this.mapController = mapController;
        this.homeView = homeView;
        this.statusController = statusController;
        this.realTimeFetcher = realTimeFetcher;
        this.realTimeDelayService = realTimeDelayService;
        this.realTimeBusService = realTimeBusService;
        this.realTimePoller = new RealTimePoller(realTimeFetcher, 30);

        this.stopManageView = new ManageView(parentFrame, searchModel);
        this.routeManageView = new ManageView(parentFrame, searchModel);

        if (favoriteController != null) {
            setFavoriteController(favoriteController);
        }

        parentFrame.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentMoved(ComponentEvent e) {
                updatePopupPositions();
            }

            @Override
            public void componentResized(ComponentEvent e) {
                updatePopupPositions();
            }
        });
    }

    /**
     * Collega il controller dei preferiti ai popup fermata e linea.
     * Registra i listener per aggiunta/rimozione preferiti.
     *
     * @param favoriteController controller dei preferiti
     */
    public void setFavoriteController(FavoriteController favoriteController) {
        this.favoriteController = favoriteController;

        stopManageView.setFavoriteButtonListener(new ManageView.FavoriteButtonListener() {
            @Override
            public void onFavoriteAdded(String itemId, String itemType) {
                if ("line".equals(itemType)) {
                    String[] parts = itemId.split("\\|", 2);
                    String lineNumber = parts[0];
                    String directionId = (parts.length > 1) ? parts[1] : "0";
                    favoriteController.addFavoriteLine(lineNumber, directionId);
                } else if ("stop".equals(itemType)) {
                    String stopName = itemId.startsWith("stop_")
                            ? itemId.substring("stop_".length())
                            : itemId;
                    favoriteController.addFavoriteStop(stopName);
                }
            }

            @Override
            public void onFavoriteRemoved(String itemId, String itemType) {
                if ("line".equals(itemType)) {
                    String[] parts = itemId.split("\\|", 2);
                    favoriteController.removeFavoriteLine(parts[0], parts.length > 1 ? parts[1] : "");
                } else if ("stop".equals(itemType)) {
                    String stopName = itemId.startsWith("stop_")
                            ? itemId.substring("stop_".length())
                            : itemId;
                    favoriteController.removeFavoriteStop(stopName);
                }
            }
        });

        routeManageView.setFavoriteButtonListener(new ManageView.FavoriteButtonListener() {
            @Override
            public void onFavoriteAdded(String itemId, String itemType) {
                if ("line".equals(itemType)) {
                    String[] parts = itemId.split("\\|", 2);
                    favoriteController.addFavoriteLine(parts[0], parts.length > 1 ? parts[1] : "");
                } else if ("stop".equals(itemType)) {
                    favoriteController.addFavoriteStop(itemId);
                }
            }

            @Override
            public void onFavoriteRemoved(String itemId, String itemType) {
                if ("line".equals(itemType)) {
                    String[] parts = itemId.split("\\|", 2);
                    favoriteController.removeFavoriteLine(parts[0], parts.length > 1 ? parts[1] : "");
                } else if ("stop".equals(itemType)) {
                    favoriteController.removeFavoriteStop(itemId);
                }
            }
        });

        parentFrame.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentMoved(ComponentEvent e) {
                updatePopupPositions();
            }

            @Override
            public void componentResized(ComponentEvent e) {
                updatePopupPositions();
            }
        });
    }

    /**
     * Metodo di fallback per mostrare i dettagli di una fermata tramite nome.
     * Se la fermata esiste, viene mostrata con zoom automatico.
     *
     * @param stopName nome della fermata
     */
    public void showStopDetailsWithZoom(String stopName) {
        Stops stop = searchModel.stopsList.stream()
                .filter(s -> s.getStop_name().equalsIgnoreCase(stopName))
                .findFirst()
                .orElse(null);

        if (stop == null) return;

        showStopDetails(stop.getStop_id());
    }


    /**
     * Mostra i dettagli completi di una linea (route), incluse:
     * <ul>
     *     <li>Fermate del percorso</li>
     *     <li>Orari programmati</li>
     *     <li>Orari realtime (se disponibili)</li>
     *     <li>Shape del percorso sulla mappa</li>
     *     <li>Stato preferito della linea</li>
     * </ul>
     *
     * @param routeDisplay stringa formattata della linea (es. "Linea 73 → Centro")
     * @param originStopId ID della fermata di origine (può essere null)
     */
    public void showRouteDetails(String routeDisplay, String originStopId) {
        // Estrae numero linea e direzione dal display
        String[] parts = routeDisplay.split(" → | ← ");
        String routeNumber = parts[0].replace("Linea ", "").trim();
        String direction = parts.length > 1 ? parts[1] : "";

        // Recupera directionId
        String directionId = searchModel.getDirectionIdFromRoute(routeNumber, direction);

        // Recupera fermate associate
        List<Stops> stops = searchModel.getStopsByRouteObjects(routeNumber, direction, originStopId);

        // Trova l'oggetto Route
        Routes route = searchModel.routesList.stream()
                .filter(r -> r.getRoute_short_name().equals(routeNumber))
                .findFirst()
                .orElse(null);
        if (route == null) return;

        // Trova i trip candidati
        List<Trips> candidateTrips = searchModel.tripsList.stream()
                .filter(t -> t.getRoute_id().equals(route.getRoute_id()))
                .toList();

        // Filtra per headsign
        candidateTrips = candidateTrips.stream()
                .filter(t -> direction.equalsIgnoreCase(t.getTrip_headsign()))
                .toList();

        // Filtra per fermata origine se necessario
        if (originStopId != null && candidateTrips.size() > 1) {
            candidateTrips = candidateTrips.stream()
                    .filter(t -> {
                        List<StopTimes> sts = searchModel.tripIdToStopTimes
                                .getOrDefault(t.getTrip_id(), List.of());
                        return sts.stream().anyMatch(st -> originStopId.equals(st.getStopId()));
                    })
                    .toList();
        }

        // Ora corrente
        LocalTime now = LocalTime.now();
        DateTimeFormatter parser = DateTimeFormatter.ofPattern("H:mm:ss");

        // Selezione del trip migliore
        Trips chosenTrip = null;
        long minFutureDiff = Long.MAX_VALUE;
        Trips nextFutureTrip = null;

        for (Trips trip : candidateTrips) {
            List<StopTimes> tripArrivi = searchModel.tripIdToStopTimes
                    .getOrDefault(trip.getTrip_id(), Collections.emptyList())
                    .stream()
                    .sorted(Comparator.comparingInt(StopTimes::getStopSequenceAsInt))
                    .toList();

            if (!tripArrivi.isEmpty()) {
                try {
                    LocalTime firstArr = LocalTime.parse(tripArrivi.get(0).getArrival_time(), parser);
                    LocalTime lastArr = LocalTime.parse(tripArrivi.get(tripArrivi.size() - 1).getArrival_time(), parser);

                    if (!now.isBefore(firstArr) && !now.isAfter(lastArr)) {
                        chosenTrip = trip;
                        break;
                    }

                    long futureDiff = java.time.Duration.between(now, firstArr).toMinutes();
                    if (futureDiff >= 0 && futureDiff < minFutureDiff) {
                        minFutureDiff = futureDiff;
                        nextFutureTrip = trip;
                    }
                } catch (Exception ignored) {}
            }
        }

        // Se non trovi un trip attuale, scegli quello con shape più completa
        if (chosenTrip == null && !candidateTrips.isEmpty()) {
            chosenTrip = candidateTrips.stream()
                    .filter(t -> t.getShape_id() != null)
                    .max(Comparator.comparingInt(t ->
                            searchModel.getShapePointCount(t.getShape_id())
                    ))
                    .orElse(candidateTrips.get(0));
        }

        // Memorizza ID trip scelto
        lastChosenTripId = (chosenTrip != null) ? chosenTrip.getTrip_id() : null;

        // Costruzione lista fermate con orari
        List<String> stopsWithTimes = new ArrayList<>();
        List<String> stopIdsForList = new ArrayList<>();
        int currentStopIndex = -1;

        if (chosenTrip != null) {
            List<StopTimes> orderedStopTimes = searchModel.tripIdToStopTimes
                    .getOrDefault(chosenTrip.getTrip_id(), Collections.emptyList())
                    .stream()
                    .sorted(Comparator.comparingInt(StopTimes::getStopSequenceAsInt))
                    .toList();

            for (int i = 0; i < orderedStopTimes.size(); i++) {
                StopTimes st = orderedStopTimes.get(i);
                try {
                    LocalTime tripTime = LocalTime.parse(st.getArrival_time(), parser);
                    if (!tripTime.isAfter(now)) {
                        currentStopIndex = i;
                    } else break;
                } catch (Exception ignored) {}
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
            Map<String, Stops> stopIdToStop = searchModel.stopIdToStop;
            List<Stops> stopsForTrip = new ArrayList<>();

            for (StopTimes st : orderedStopTimes) {
                Stops stop = stopIdToStop.get(st.getStopId());
                if (stop != null) {
                    String arr;
                    boolean isPassed = false;
                    try {
                        LocalTime tripTime = LocalTime.parse(st.getArrival_time(), parser);
                        arr = tripTime.format(formatter);
                        isPassed = !tripTime.isAfter(now);
                    } catch (Exception e) {
                        arr = "-";
                    }

                    stopsWithTimes.add(stop.getStop_name() + " - " + arr + (isPassed ? " (passata)" : ""));
                    stopIdsForList.add(stop.getStop_id());
                    stopsForTrip.add(stop);
                }
            }

            lastStopsForTrip = stopsForTrip;

        } else {
            for (Stops stop : stops) {
                stopsWithTimes.add(stop.getStop_name() + " - -");
                stopIdsForList.add(stop.getStop_id());
            }
        }

        // Aggiorna stato preferito
        String uniqueLineId = routeNumber + "|" + directionId;
        boolean isFavorited = favoriteController.isLineFavorited(routeNumber, directionId);
        routeManageView.setFavoriteState(uniqueLineId, "line", isFavorited);

        // Mostra popup linea
        routeManageView.showRouteInfo(
                routeNumber,
                direction,
                directionId,
                stopsWithTimes,
                currentStopIndex,
                clickedStopName -> {
                    int index = routeManageView.getSelectedStopIndex();
                    if (index >= 0 && index < stopIdsForList.size()) {
                        showStopDetails(stopIdsForList.get(index));
                    } else {
                        showStopDetailsWithZoom(clickedStopName);
                    }
                },
                isFavorited
        );

        routePopupVisible = true;
        positionRoutePopup();
    }

    /**
     * Aggiorna la posizione dei popup quando il frame viene spostato o ridimensionato.
     */
    private void updatePopupPositions() {
        if (stopPopupVisible && stopManageView.isVisible()) {
            positionStopPopup();
        }
        if (routePopupVisible && routeManageView.isVisible()) {
            positionRoutePopup();
        }
    }

    /**
     * Posiziona il popup della fermata in basso a sinistra del frame.
     */
    private void positionStopPopup() {
        int frameX = parentFrame.getLocationOnScreen().x;
        int frameY = parentFrame.getLocationOnScreen().y;
        int frameHeight = parentFrame.getHeight();

        int popupWidth = 350;
        int popupHeight = 400;
        stopManageView.setSize(popupWidth, popupHeight);

        int x = frameX + 20;
        int y = frameY + frameHeight - popupHeight - 60;

        x = Math.max(frameX, x);
        y = Math.max(frameY + 100, y);

        stopManageView.showAt(x, y);
    }

    /**
     * Posiziona il popup della linea evitando sovrapposizioni con quello della fermata.
     */
    private void positionRoutePopup() {
        int frameX = parentFrame.getLocationOnScreen().x;
        int frameY = parentFrame.getLocationOnScreen().y;
        int frameHeight = parentFrame.getHeight();
        int frameWidth = parentFrame.getWidth();

        int popupWidth = 350;
        int popupHeight = 400;
        routeManageView.setSize(popupWidth, popupHeight);

        int x = frameX + 20 + popupWidth + 10;
        int y = frameY + frameHeight - popupHeight - 60;

        if (x + popupWidth > frameX + frameWidth) {
            x = frameX + 20;
            y = frameY + frameHeight - (popupHeight * 2) - 70;
        }

        y = Math.max(frameY + 100, y);

        routeManageView.showAt(x, y);
    }

    /**
     * Mostra i dettagli completi di una fermata selezionata, aggiornando:
     * <ul>
     *     <li>Centro e zoom della mappa</li>
     *     <li>Waypoint della fermata</li>
     *     <li>Linee che la servono</li>
     *     <li>Orari programmati e realtime (se disponibili)</li>
     *     <li>Stato di preferito nel popup</li>
     * </ul>
     *
     * @param stopId ID della fermata da visualizzare
     */
    public void showStopDetails(String stopId) {

        // Se la fermata è la stessa dell'ultima mostrata e il popup è già visibile → non fare nulla
        if (stopId != null && stopId.equals(lastStopId) && stopPopupVisible) {
            return;
        }

        // 0) Recupera l'oggetto fermata dal modello, usando l'ID
        Stops stop = searchModel.stopIdToStop.get(stopId);
        if (stop == null) return; // Se non esiste, esci

        lastStopId = stopId;  // aggiorna cache

        // centra e zooma sulla fermata cliccata
        GeoPosition pos = new GeoPosition(stop.getStop_lat(), stop.getStop_lon());
        mapController.getMapView().getMapViewer().setCenterPosition(pos);  // oppure un wrapper
        mapController.getMapView().getMapViewer().setZoom(2);              // scegli il livello che preferisci

        // 🔹 AGGIUNGI QUI il waypoint con targhetta
        WayPointModel waypoint = new WayPointModel(
                stop.getStop_id(),
                stop.getStop_name(),
                pos
        );
        homeView.setSingleWaypoint(waypoint);

        // 1) Ottieni le linee che servono questa fermata (es. "31", "771", ...)
        List<String> routes = searchModel.getRoutesByStopId(stopId);

        Color placeholderColor = Color.GRAY;
        if (!routes.isEmpty()) {
            placeholderColor = searchModel.getRouteColor(routes.get(0));
        }

        // 2) Recupera i ritardi in tempo reale (solo se online)
        Map<String, List<Integer>> delaysByRoute = Map.of();
        boolean online = statusController != null && statusController.isOnline();
        boolean rtError = false;

        if (online) {
            Map<String, List<Integer>> result = realTimeDelayService.getAllDelaysForStop(stopId);
            if (result == null) {
                rtError = true;
                online = false;
                delaysByRoute = Map.of();
            } else {
                delaysByRoute = result;
            }
        }

        System.out.println("DEBUG realtime delays (byId) for stop " + stopId + ": " + delaysByRoute);

        if (rtError && !realtimeWarningShown) {
            realtimeWarningShown = true;   // da ora in poi non lo mostri più
            JOptionPane.showMessageDialog(
                    null,
                    "ERRORE NEL CARICAMENTO DEI DATI GTFS REALTIME.\n" +
                            "Gli orari mostrati sono relativi ai dati statici programmati\n" +
                            "e non considerano eventuali variazioni.",
                    "Avviso dati realtime",
                    JOptionPane.WARNING_MESSAGE
            );
        }

        // 3) Costruisci lista "linea - orario" con eventuali ritardi
        List<String> routeWithTimes = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        LocalTime now = LocalTime.now();

        for (String routeShortName : routes) {

            String sched = searchModel.getFirstTimeNext24hForStopAndRoute(stopId, routeShortName);

            List<Integer> delaysForRoute = online ? delaysByRoute.get(routeShortName) : null;
            int delayForNext = (delaysForRoute != null && !delaysForRoute.isEmpty())
                    ? delaysForRoute.get(0)
                    : 0;
            boolean hasDelayForNext = delaysForRoute != null && !delaysForRoute.isEmpty();

            String label;

            if (sched == null) {
                label = routeShortName + " - non ci sono corse attive";
            } else {
                LocalTime staticTime = LocalTime.parse(sched, fmt);

                if (!staticTime.isBefore(now)) {
                    // ✅ corsa futura OGGI → posso applicare il ritardo della corsa corrente
                    LocalTime rtTime = hasDelayForNext
                            ? staticTime.plusSeconds(delayForNext)
                            : staticTime;
                    String shownTime = rtTime.format(fmt);

                    if (hasDelayForNext) {
                        int delaySec = delayForNext;
                        int absDelay = Math.abs(delaySec);

                        // opzionale: filtra ritardi assurdi
                        if (absDelay > 90 * 60) {   // > 90 min → ignora realtime
                            label = routeShortName + " - " + shownTime + " (SCHEDULED)";
                        } else {
                            String extraText;
                            if (delaySec == 0 || absDelay < 20) {
                                extraText = "in orario";
                            } else if (absDelay < 60) {
                                extraText = delaySec > 0
                                        ? "ritardo di qualche secondo"
                                        : "anticipo di qualche secondo";
                            } else {
                                int minutes = absDelay / 60;
                                String tipo = delaySec > 0 ? "ritardo" : "anticipo";
                                extraText = tipo + " di " + minutes + " min";
                            }
                            label = routeShortName + " - " + shownTime + " (" + extraText + ")";
                        }
                    } else {
                        label = routeShortName + " - " + shownTime + " (SCHEDULED)";
                    }

                } else {
                    // ✅ sched è la prima corsa del giro successivo (domani) → NIENTE realtime
                    label = routeShortName
                            + " - attualmente non ci sono corse attive"
                            + " (SCHEDULED: " + sched + ")";
                }
            }

            routeWithTimes.add(label);
        }

        // 4) Controlla se la fermata è tra i preferiti e aggiorna lo stato nel popup
        boolean isFavorited = favoriteController.isStopFavorited(stop.getStop_name());
        stopManageView.setFavoriteState("stop_" + stop.getStop_name(), "stop", isFavorited);

        // Se non ci sono linee mostra un messaggio placeholder
        if (routes.isEmpty()) {
            stopManageView.showStopInfo(
                    stop.getStop_name(),
                    List.of("Nessuna linea - -"),
                    placeholderColor,
                    clickedRouteNumber -> { /* callback vuota */ },
                    isFavorited
            );
            return;
        }

        // 5) Mostra popup con info fermata e lista linee
        stopManageView.showStopInfo(stop.getStop_name(), routeWithTimes, null, clickedRouteNumber -> {
                    List<String> allRoutes = searchModel.searchRoutesWithDirections(clickedRouteNumber);
                    String exactRoute = allRoutes.stream()
                            .filter(r -> r.startsWith("Linea " + clickedRouteNumber + " "))
                            .findFirst()
                            .orElse(allRoutes.isEmpty() ? null : allRoutes.get(0));

                    if (exactRoute != null) {
                        showRouteDetails(exactRoute, null);
                    }

                    if (lastChosenTripId != null) {
                        Trips chosenTrip = searchModel.tripsList.stream()
                                .filter(t -> t.getTrip_id().equals(lastChosenTripId))
                                .findFirst()
                                .orElse(null);

                        if (chosenTrip != null && chosenTrip.getShape_id() != null) {
                            String[] parts = exactRoute.split(" → | ← ");
                            String routeNumber = parts[0].replace("Linea ", "").trim();

                            String shapeId = chosenTrip.getShape_id();
                            List<GeoPosition> routeShape = searchModel.getShapeById(shapeId);
                            List<Stops> stopsOnTrip = searchModel.tripIdToStopTimes
                                    .getOrDefault(chosenTrip.getTrip_id(), List.of())
                                    .stream()
                                    .sorted(Comparator.comparingInt(StopTimes::getStopSequenceAsInt))
                                    .map(st -> searchModel.stopIdToStop.get(st.getStopId()))
                                    .filter(Objects::nonNull)
                                    .toList();

                            Routes route = searchModel.getRouteByShortName(routeNumber);
                            mapController.showRouteWithStops(routeShape, stopsOnTrip, route);

                            startVehicleUpdates(routeNumber, shapeId);
                            if (realTimeBusService != null) {
                                try {
                                    List<RealTimeBusService.RealTimeBus> buses =
                                            realTimeBusService.getBusesForRouteAndShape(routeNumber, shapeId);
                                    mapController.showRealTimeBuses(buses);
                                } catch (Exception e) {
                                    System.err.println("Errore realtime vehicle positions: " + e.getMessage());
                                }
                            }
                        }
                    }

                }, isFavorited
        );

        // Segna che il popup è visibile e posizionalo
        stopPopupVisible = true;
        positionStopPopup();
        stopManageView.setVisible(true);
    }

    /**
     * Mostra i dettagli di una linea selezionata dalla ricerca e,
     * se disponibile un trip scelto, disegna sulla mappa la shape e le fermate relative,
     * avviando anche l’aggiornamento realtime dei veicoli.
     *
     * @param routeDisplay stringa formattata della linea (es. "Linea 73 → Centro")
     */
    public void showRouteFromSearch(String routeDisplay) {
        // Mostra dettagli della linea selezionata dalla ricerca
        showRouteDetails(routeDisplay, null);

        // Se c’è un viaggio scelto e fermate associate
        if (lastChosenTripId != null && lastStopsForTrip != null && !lastStopsForTrip.isEmpty()) {

            Trips chosenTrip = searchModel.tripsList.stream()
                    .filter(t -> t.getTrip_id().equals(lastChosenTripId))
                    .findFirst()
                    .orElse(null);
            if (chosenTrip == null) return;

            String[] parts = routeDisplay.split(" → | ← ");
            String routeNumber = parts[0].replace("Linea ", "").trim();
            String direction = parts.length > 1 ? parts[1].trim() : "";

            String shapeId = chosenTrip.getShape_id();
            List<GeoPosition> routeShape = searchModel.getShapeById(shapeId);

            Routes route = searchModel.getRouteByShortName(routeNumber);

            if (routeShape != null && !routeShape.isEmpty() && route != null) {
                mapController.showRouteWithStops(routeShape, lastStopsForTrip, route);

                startVehicleUpdates(routeNumber, shapeId);

                if (realTimeBusService != null && shapeId != null && !shapeId.isBlank()) {
                    try {
                        List<RealTimeBusService.RealTimeBus> buses =
                                realTimeBusService.getBusesForRouteAndShape(routeNumber, shapeId);
                        mapController.showRealTimeBuses(buses);
                    } catch (Exception e) {
                        System.err.println("Errore realtime vehicle positions: " + e.getMessage());
                    }
                }
            }
        }
    }

    /**
     * Avvia il polling continuo dei veicoli in tempo reale per una specifica linea e shape.
     * Se un polling precedente è attivo, viene interrotto prima di avviarne uno nuovo.
     *
     * @param routeNumber numero della linea (es. "73")
     * @param shapeId     identificatore della shape GTFS associata al trip
     */
    private void startVehicleUpdates(String routeNumber, String shapeId) {
        // Ferma eventuale polling precedente
        if (vehiclePollThread != null && vehiclePollThread.isAlive()) {
            vehiclePollThread.interrupt();
        }

        vehiclePollThread = new Thread(() -> {
            try {
                // Poll praticamente infinito, ogni 30s (configurato nel costruttore del poller)
                realTimePoller.poll(Integer.MAX_VALUE,
                        tripData -> {
                            // per ora non usi i TripUpdates qui; in futuro puoi sfruttare RealTimeDelayService
                        },
                        vehicleData -> {
                            if (realTimeBusService == null) return;
                            try {
                                // Usa il servizio per filtrare i bus per linea e shape
                                List<RealTimeBusService.RealTimeBus> buses =
                                        realTimeBusService.getBusesForRouteAndShape(routeNumber, shapeId);

                                // Aggiorna la mappa sull'Event Dispatch Thread
                                SwingUtilities.invokeLater(() ->
                                        mapController.showRealTimeBuses(buses)
                                );
                            } catch (Exception ex) {
                                System.err.println("Errore update vehicle RT: " + ex.getMessage());
                            }
                        }
                );
            } catch (InterruptedException e) {
                System.out.println("Vehicle polling interrotto");
                // thread terminato quando cambi linea o chiudi l'app
            }
        });

        vehiclePollThread.setDaemon(true);
        vehiclePollThread.start();
    }
}
