package org.example.model;

import org.jxmapviewer.viewer.GeoPosition;

import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Modello principale per la ricerca e l’indicizzazione dei dati GTFS.
 * <p>
 * Questa classe:
 * <ul>
 *     <li>Contiene tutte le liste principali del dataset GTFS (Stops, Routes, Trips, StopTimes, Shapes)</li>
 *     <li>Costruisce numerosi indici ottimizzati per ricerche veloci</li>
 *     <li>Fornisce metodi di ricerca per fermate, linee, shape e orari</li>
 * </ul>
 *
 * Gli indici costruiti permettono:
 * <ul>
 *     <li>Ricerca rapida di fermate per nome</li>
 *     <li>Recupero delle linee che passano per una fermata</li>
 *     <li>Recupero dei trip per linea, direzione e headsign</li>
 *     <li>Accesso veloce alle sequenze di StopTimes per trip o fermata</li>
 *     <li>Accesso alle shape ordinate per shape_id</li>
 * </ul>
 */
public class SearchModel {

    // ============================================================
    //                LISTE PRINCIPALI (GTFS)
    // ============================================================

    /** Lista completa delle fermate */
    public List<Stops> stopsList;

    /** Lista completa delle linee */
    public List<Routes> routesList;

    /** Lista completa dei viaggi (trips) */
    public List<Trips> tripsList;

    /** Lista completa degli orari (stop_times) */
    public List<StopTimes> stopTimesList;

    /** Lista completa delle shape */
    private List<Shapes> shapesList;

    // ============================================================
    //                INDICI PER RICERCHE VELOCI
    // ============================================================

    /** stop_id → lista di StopTimes (tutti gli arrivi/partenze) */
    public Map<String, List<StopTimes>> stopIdToArrivals = new HashMap<>();

    /** trip_id → lista ordinata di StopTimes */
    public Map<String, List<StopTimes>> tripIdToStopTimes = new HashMap<>();

    /** stop_id → oggetto Stops */
    public Map<String, Stops> stopIdToStop = new HashMap<>();

    /** (stop_id + route_short_name) → StopTimes filtrati */
    private final Map<String, List<StopTimes>> stopIdAndRouteToStopTimes = new HashMap<>();

    /** stop_id → lista di linee che passano per quella fermata */
    private final Map<String, List<String>> stopIdToRoutes = new HashMap<>();

    /** (route_short_name + direction_id + headsign) → lista di Trips */
    private final Map<String, List<Trips>> routeAndDirectionToTrips = new HashMap<>();

    /** route_short_name → Routes */
    private final Map<String, Routes> routeShortToRoute = new HashMap<>();

    /** shape_id → lista ordinata di punti della shape */
    private final Map<String, List<Shapes>> shapeIdToPoints = new HashMap<>();

    /** route_id → Routes */
    private final Map<String, Routes> routeIdToRoute = new HashMap<>();

    /** route_id → lista di Trips */
    private final Map<String, List<Trips>> routeIdToTrips = new HashMap<>();

    /** (route_id + headsign) → lista di Trips */
    private final Map<String, List<Trips>> routeIdAndHeadsignToTrips = new HashMap<>();

    // ============================================================
    //                        COSTRUTTORE
    // ============================================================

    /**
     * Costruisce il modello e genera tutti gli indici necessari per ricerche efficienti.
     *
     * @param stopsList lista fermate
     * @param routesList lista linee
     * @param tripsList lista viaggi
     * @param stopTimesList lista orari
     * @param shapesList lista shape
     */
    public SearchModel(List<Stops> stopsList, List<Routes> routesList,
                       List<Trips> tripsList, List<StopTimes> stopTimesList, List<Shapes> shapesList) {

        this.stopsList = stopsList;
        this.routesList = routesList;
        this.tripsList = tripsList;
        this.stopTimesList = stopTimesList;
        this.shapesList = shapesList;

        // ============================
        // INDICIZZAZIONE BASE
        // ============================

        // stop_id → Stops
        for (Stops stop : stopsList) {
            stopIdToStop.put(stop.getStop_id(), stop);
        }

        // route_short_name e route_id → Routes
        for (Routes route : routesList) {
            routeShortToRoute.put(route.getRoute_short_name(), route);
            routeIdToRoute.put(route.getRoute_id(), route);
        }

        // trip_id → route_short_name
        Map<String, String> tripIdToRouteShort = new HashMap<>();

        // Costruzione indici per Trips
        for (Trips t : tripsList) {
            Routes r = routeIdToRoute.get(t.getRoute_id());
            if (r != null) {
                String shortName = r.getRoute_short_name();
                tripIdToRouteShort.put(t.getTrip_id(), shortName);

                String key = shortName + "|" + t.getDirection_id() + "|" +
                        (t.getTrip_headsign() == null ? "" : t.getTrip_headsign().toLowerCase());

                routeAndDirectionToTrips
                        .computeIfAbsent(key, k -> new ArrayList<>())
                        .add(t);

                routeIdToTrips
                        .computeIfAbsent(t.getRoute_id(), k -> new ArrayList<>())
                        .add(t);

                String key2 = t.getRoute_id() + "|" +
                        (t.getTrip_headsign() == null ? "" : t.getTrip_headsign().toLowerCase());

                routeIdAndHeadsignToTrips
                        .computeIfAbsent(key2, k -> new ArrayList<>())
                        .add(t);
            }
        }

        // stop_id → set di linee
        Map<String, Set<String>> stopIdToRouteSet = new HashMap<>();

        // ============================
        // INDICIZZAZIONE STOP_TIMES
        // ============================

        for (StopTimes st : stopTimesList) {

            stopIdToArrivals
                    .computeIfAbsent(st.getStopId(), k -> new ArrayList<>())
                    .add(st);

            tripIdToStopTimes
                    .computeIfAbsent(st.getTrip_id(), k -> new ArrayList<>())
                    .add(st);

            String routeShort = tripIdToRouteShort.get(st.getTrip_id());
            if (routeShort == null) continue;

            List<StopTimes> tripStops = tripIdToStopTimes.get(st.getTrip_id());
            if (tripStops == null || tripStops.size() < 2) continue;

            long count = tripStops.stream()
                    .filter(t -> t.getStopId().equals(st.getStopId()))
                    .count();
            if (count != 1) continue;

            String key = st.getStopId() + "|" + routeShort;

            stopIdAndRouteToStopTimes
                    .computeIfAbsent(key, k -> new ArrayList<>())
                    .add(st);

            stopIdToRouteSet
                    .computeIfAbsent(st.getStopId(), k -> new HashSet<>())
                    .add(routeShort);
        }

        // stop_id → lista ordinata di linee
        for (Map.Entry<String, Set<String>> e : stopIdToRouteSet.entrySet()) {
            List<String> routes = new ArrayList<>(e.getValue());
            Collections.sort(routes);
            stopIdToRoutes.put(e.getKey(), routes);
        }

        // Ordina StopTimes per sequenza
        stopIdToArrivals.values().forEach(list ->
                list.sort(Comparator.comparingInt(StopTimes::getStopSequenceAsInt)));
        stopIdAndRouteToStopTimes.values().forEach(list ->
                list.sort(Comparator.comparingInt(StopTimes::getStopSequenceAsInt)));

        // ============================
        // INDICIZZAZIONE SHAPES
        // ============================

        for (Shapes s : shapesList) {
            shapeIdToPoints
                    .computeIfAbsent(s.getShape_id(), k -> new ArrayList<>())
                    .add(s);
        }

        for (List<Shapes> list : shapeIdToPoints.values()) {
            list.sort(Comparator.comparingInt(Shapes::getShape_pt_sequence));
        }
    }

    // ============================================================
    //                    RICERCA FERMATE
    // ============================================================

    /**
     * Cerca fermate per nome applicando un ranking intelligente:
     * <ul>
     *     <li>Match esatto → priorità massima</li>
     *     <li>Fermate che iniziano con la query</li>
     *     <li>Nomi più corti (spesso fermate principali)</li>
     *     <li>Ordine alfabetico</li>
     * </ul>
     *
     * @param query testo inserito dall’utente
     * @return massimo 10 fermate ordinate per rilevanza
     */
    public List<Stops> searchStops(String query) {
        String queryLower = query.toLowerCase();

        List<Stops> results = stopsList.stream()
                .filter(stop -> {
                    Integer locType = stop.getLocation_type();
                    boolean isValidStop = (locType == null || locType == 0 || locType == 1);

                    boolean matchesQuery = stop.getStop_name()
                            .toLowerCase()
                            .contains(queryLower);

                    return isValidStop && matchesQuery;
                })
                .sorted((s1, s2) -> {
                    String name1 = s1.getStop_name().toLowerCase();
                    String name2 = s2.getStop_name().toLowerCase();

                    boolean exact1 = name1.equals(queryLower);
                    boolean exact2 = name2.equals(queryLower);
                    if (exact1 && !exact2) return -1;
                    if (!exact1 && exact2) return 1;

                    boolean starts1 = name1.startsWith(queryLower);
                    boolean starts2 = name2.startsWith(queryLower);
                    if (starts1 && !starts2) return -1;
                    if (!starts1 && starts2) return 1;

                    int lenDiff = name1.length() - name2.length();
                    if (lenDiff != 0) return lenDiff;

                    return name1.compareTo(name2);
                })
                .limit(10)
                .collect(Collectors.toList());

        return results;
    }


    /**
     * Cerca linee (routes) per nome o direzione, restituendo stringhe formattate come:
     * <pre>Linea X → Direzione</pre>
     *
     * La ricerca dà priorità a:
     * <ul>
     *     <li>Match esatto sul numero linea</li>
     *     <li>Match nel nome lungo</li>
     *     <li>Match parziale sul numero linea (se la query non è numerica pura)</li>
     * </ul>
     *
     * @param query testo inserito dall’utente
     * @return lista di stringhe "Linea X → Direzione" senza duplicati
     */
    public List<String> searchRoutesWithDirections(String query) {
        String queryLower = query.toLowerCase().trim();

        Set<String> matchingRouteIds = new HashSet<>();

        for (Routes route : routesList) {
            String shortName = route.getRoute_short_name();
            String longName  = route.getRoute_long_name();

            boolean match = false;

            if (shortName != null && shortName.equalsIgnoreCase(queryLower)) {
                match = true;
            } else if (longName != null && longName.toLowerCase().contains(queryLower)) {
                match = true;
            } else if (shortName != null && !isNumeric(queryLower)
                    && shortName.toLowerCase().contains(queryLower)) {
                match = true;
            }

            if (match) {
                matchingRouteIds.add(route.getRoute_id());
            }
        }

        Set<String> uniqueDirections = new LinkedHashSet<>();

        for (String routeId : matchingRouteIds) {
            List<Trips> tripsForRoute = routeIdToTrips.getOrDefault(routeId, List.of());
            Routes route = routeIdToRoute.get(routeId);
            if (route == null) continue;

            for (Trips trip : tripsForRoute) {
                if (trip.getDirection_id() == null) continue;

                String number = route.getRoute_short_name();
                String headsign = trip.getTrip_headsign();
                String direction = (headsign != null && !headsign.isEmpty())
                        ? headsign
                        : route.getRoute_long_name();

                String arrow = "0".equals(trip.getDirection_id()) ? "→" : "←";
                String displayText = "Linea " + number + " " + arrow + " " + direction;

                uniqueDirections.add(displayText);
            }
        }

        return new ArrayList<>(uniqueDirections);
    }

    /**
     * Verifica se una stringa è numerica.
     *
     * @param str stringa da verificare
     * @return true se la stringa rappresenta un numero intero
     */
    private boolean isNumeric(String str) {
        if (str == null || str.isEmpty()) return false;
        try {
            Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Restituisce la lista ordinata delle fermate per una linea e direzione,
     * eventualmente partendo da una fermata specifica.
     *
     * <p>Logica:
     * <ul>
     *     <li>Trova tutti i trip compatibili con route + direction</li>
     *     <li>Se originStopId è specificato, sceglie un trip che la contenga</li>
     *     <li>Altrimenti sceglie il trip con più fermate (percorso principale)</li>
     * </ul>
     *
     * @param routeNumber numero linea (es. "73")
     * @param direction headsign o nome direzione
     * @param originStopId fermata di partenza (opzionale)
     * @return lista ordinata di fermate
     */
    public List<Stops> getStopsByRouteObjects(String routeNumber, String direction, String originStopId) {
        Routes route = routeShortToRoute.get(routeNumber);
        if (route == null) return Collections.emptyList();

        String directionId = getDirectionIdFromRoute(routeNumber, direction);

        String key = routeNumber + "|" + directionId + "|" + direction.toLowerCase();
        List<Trips> candidateTrips = routeAndDirectionToTrips.getOrDefault(key, List.of());
        if (candidateTrips.isEmpty()) return Collections.emptyList();

        if (originStopId != null) {
            for (Trips t : candidateTrips) {
                List<StopTimes> sts = tripIdToStopTimes.getOrDefault(t.getTrip_id(), List.of());
                boolean passes = sts.stream().anyMatch(st -> originStopId.equals(st.getStopId()));
                if (passes) {
                    List<StopTimes> orderedStopTimes = sts.stream()
                            .sorted(Comparator.comparingInt(StopTimes::getStopSequenceAsInt))
                            .toList();

                    List<Stops> orderedStops = new ArrayList<>();
                    for (StopTimes st : orderedStopTimes) {
                        Stops stop = stopIdToStop.get(st.getStopId());
                        if (stop != null) orderedStops.add(stop);
                    }
                    return orderedStops;
                }
            }
        }

        Trips bestTrip = candidateTrips.stream()
                .max(Comparator.comparingInt(t ->
                        tripIdToStopTimes.getOrDefault(t.getTrip_id(), List.of()).size()))
                .orElse(candidateTrips.get(0));

        List<StopTimes> orderedStopTimes = tripIdToStopTimes
                .getOrDefault(bestTrip.getTrip_id(), List.of())
                .stream()
                .sorted(Comparator.comparingInt(StopTimes::getStopSequenceAsInt))
                .toList();

        List<Stops> orderedStops = new ArrayList<>();
        for (StopTimes st : orderedStopTimes) {
            Stops stop = stopIdToStop.get(st.getStopId());
            if (stop != null) orderedStops.add(stop);
        }
        return orderedStops;
    }

    /**
     * Restituisce il direction_id associato a una linea e un nome direzione (headsign).
     *
     * @param routeNumber numero linea
     * @param directionName nome direzione (headsign)
     * @return direction_id (default "0" se non trovato)
     */
    public String getDirectionIdFromRoute(String routeNumber, String directionName) {
        Routes route = routeShortToRoute.get(routeNumber);
        if (route == null) return "0";

        String routeId = route.getRoute_id();
        String dirLower = directionName == null ? "" : directionName.toLowerCase();

        for (Trips t : routeIdToTrips.getOrDefault(routeId, List.of())) {
            String head = t.getTrip_headsign();
            if (head != null) {
                String headLower = head.toLowerCase();
                if (headLower.equals(dirLower) || headLower.contains(dirLower)) {
                    return t.getDirection_id() != null ? t.getDirection_id() : "0";
                }
            }
        }
        return "0";
    }

    /**
     * Restituisce il nome della direzione (headsign) dato routeNumber + directionId.
     *
     * @param routeNumber numero linea
     * @param directionId direction_id
     * @return nome direzione o "Direzione sconosciuta"
     */
    public String getDirectionNameFromId(String routeNumber, String directionId) {
        Routes route = routeShortToRoute.get(routeNumber);
        if (route == null) return "Direzione sconosciuta";

        String routeId = route.getRoute_id();
        List<Trips> tripsForRoute = routeIdToTrips.getOrDefault(routeId, List.of());

        for (Trips trip : tripsForRoute) {
            if (directionId != null && directionId.equals(trip.getDirection_id())) {
                String headsign = trip.getTrip_headsign();
                return (headsign != null && !headsign.isBlank())
                        ? headsign
                        : "Direzione sconosciuta";
            }
        }
        return "Direzione sconosciuta";
    }

    /**
     * Restituisce tutte le linee (route_short_name) che passano per una fermata.
     *
     * @param stopId ID della fermata
     * @return lista di linee ordinate alfabeticamente
     */
    public List<String> getRoutesByStopId(String stopId) {
        List<String> routes = stopIdToRoutes.get(stopId);
        if (routes == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(routes);
    }

    /**
     * Restituisce il primo orario programmato nelle prossime 24 ore
     * per una fermata e una linea.
     *
     * @param stopId ID fermata
     * @param routeShortName numero linea
     * @return orario formattato HH:mm oppure null
     */
    public String getFirstTimeNext24hForStopAndRoute(String stopId, String routeShortName) {
        String key = stopId + "|" + routeShortName;
        List<StopTimes> list = stopIdAndRouteToStopTimes.get(key);
        if (list == null || list.isEmpty()) return null;

        LocalTime now = LocalTime.now();
        DateTimeFormatter parser = DateTimeFormatter.ofPattern("H:mm:ss");
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");

        LocalTime bestTodayFuture = null;
        LocalTime earliestAny = null;

        for (StopTimes st : list) {
            String a = st.getArrival_time();
            if (a == null || a.isBlank()) continue;
            try {
                LocalTime t = LocalTime.parse(a.trim(), parser);

                if (earliestAny == null || t.isBefore(earliestAny)) {
                    earliestAny = t;
                }

                if (!t.isBefore(now)) {
                    if (bestTodayFuture == null || t.isBefore(bestTodayFuture)) {
                        bestTodayFuture = t;
                    }
                }
            } catch (Exception ignored) {}
        }

        if (bestTodayFuture != null) {
            return bestTodayFuture.format(fmt);
        }

        if (earliestAny != null) {
            return earliestAny.format(fmt);
        }

        return null;
    }

    /**
     * Restituisce l’oggetto Routes associato a un route_short_name.
     *
     * @param routeShortName numero linea
     * @return oggetto Routes oppure null
     */
    public Routes getRouteByShortName(String routeShortName) {
        if (routeShortName == null) return null;
        return routeShortToRoute.get(routeShortName);
    }

    /**
     * Restituisce la polyline (lista di GeoPosition) associata a una shape.
     *
     * @param shapeId ID della shape
     * @return lista di punti ordinati
     */
    public List<GeoPosition> getShapeById(String shapeId) {
        List<Shapes> points = shapeIdToPoints.get(shapeId);
        if (points == null) return List.of();

        return points.stream()
                .sorted(Comparator.comparingInt(Shapes::getShape_pt_sequence))
                .map(p -> new GeoPosition(p.getShape_pt_lat(), p.getShape_pt_lon()))
                .toList();
    }

    /**
     * Restituisce il colore associato a una linea in base al suo tipo.
     *
     * @param routeShortName numero linea
     * @return colore grafico
     */
    public Color getRouteColor(String routeShortName) {
        Routes route = routeShortToRoute.get(routeShortName);
        if (route == null) return Color.GRAY;
        return getRouteColor(route.getRouteType());
    }

    /**
     * Mappa un tipo di linea (RouteType) a un colore grafico.
     *
     * @param type tipo linea
     * @return colore associato
     */
    private Color getRouteColor(Routes.RouteType type) {
        return switch (type) {
            case BUS -> Color.RED;
            case TRAM -> Color.MAGENTA;
            case MEA -> new Color(230, 120, 0);
            case MEB, MEB1 -> new Color(0, 150, 200);
            case MEC -> new Color(0, 150, 0);
            case METRO -> Color.CYAN;
            default -> Color.BLACK;
        };
    }

    /**
     * Restituisce il numero di punti di una shape.
     *
     * @param shapeId ID della shape
     * @return numero di punti
     */
    public int getShapePointCount(String shapeId) {
        if (shapeId == null) return 0;
        List<Shapes> points = shapeIdToPoints.get(shapeId);
        return points != null ? points.size() : 0;
    }
}

