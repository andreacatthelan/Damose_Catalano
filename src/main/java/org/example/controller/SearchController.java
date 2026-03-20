package org.example.controller;

import org.example.model.SearchModel;
import org.example.model.Stops;
import org.example.model.WayPointModel;
import org.example.view.HomeView;
import org.example.view.SearchView;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.util.List;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.GeoPosition;

/**
 * Controller responsabile della gestione della barra di ricerca dell’applicazione.
 * Si occupa di:
 * <ul>
 *     <li>Ricerca fermate con suggerimenti dinamici</li>
 *     <li>Ricerca linee con direzioni</li>
 *     <li>Selezione di fermate e linee dai suggerimenti</li>
 *     <li>Interazione con la mappa e con il ManageController</li>
 * </ul>
 *
 * Coordina la logica tra:
 * <ul>
 *     <li>{@link SearchView}</li>
 *     <li>{@link SearchModel}</li>
 *     <li>{@link ManageController}</li>
 *     <li>{@link MapController}</li>
 *     <li>{@link HomeView}</li>
 * </ul>
 */
public class SearchController {

    /** Flag per evitare aggiornamenti ricorsivi del campo "fermata" */
    private boolean isUpdatingStopField = false;

    /** Flag per evitare aggiornamenti ricorsivi del campo "linea" */
    private boolean isUpdatingRouteField = false;

    /** Controller principale che gestisce popup e logica delle fermate/linee */
    private ManageController manageController;

    /** Visualizzatore della mappa */
    private JXMapViewer mapViewer;

    /** Modello dati per la ricerca */
    private SearchModel model;

    /** Controller della mappa */
    private MapController mapController;

    /** Vista principale dell’app */
    private HomeView homeView;

    /** Timer per ritardare la ricerca fermate */
    private javax.swing.Timer stopSearchTimer;

    /**
     * Costruttore del SearchController.
     * Collega vista, modello e controller, e registra i listener per i campi di ricerca.
     *
     * @param view vista della barra di ricerca
     * @param model modello dati GTFS
     * @param manageController controller per popup fermate/linee
     * @param mapViewer componente mappa
     * @param mapController controller della mappa
     * @param homeView vista principale dell’app
     */
    public SearchController(SearchView view, SearchModel model, ManageController manageController,
                            JXMapViewer mapViewer, MapController mapController, HomeView homeView) {

        this.manageController = manageController;
        this.mapViewer = mapViewer;
        this.mapController = mapController;
        this.model = model;
        this.homeView = homeView;

        // Timer per ricerca fermate dopo 200ms
        stopSearchTimer = new javax.swing.Timer(200, e -> runStopSearch(view));
        stopSearchTimer.setRepeats(false);

        // ======== LISTENER CAMPO DI RICERCA FERMATE ========
        view.stopSearchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { update(); }
            @Override public void removeUpdate(DocumentEvent e) { update(); }
            @Override public void changedUpdate(DocumentEvent e) { update(); }

            /**
             * Aggiorna i suggerimenti fermate ogni volta che cambia il testo.
             */
            private void update() {
                if (isUpdatingStopField) return;

                String q = view.stopSearchField.getText().trim();
                if (q.isEmpty()) return;

                List<Stops> results = model.searchStops(q);

                view.showStopSuggestions(
                        results.stream()
                                .map(stop -> {
                                    String code = stop.getStop_code();
                                    if (code != null && !code.isEmpty()) {
                                        return stop.getStop_name() + " [" + code + "]";
                                    }
                                    return stop.getStop_name();
                                })
                                .toList(),
                        selected -> onStopSelected(selected, view)
                );
            }
        });

        // ======== LISTENER CAMPO DI RICERCA LINEE ========
        view.routeSearchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { update(); }
            @Override public void removeUpdate(DocumentEvent e) { update(); }
            @Override public void changedUpdate(DocumentEvent e) { update(); }

            /**
             * Aggiorna i suggerimenti delle linee ogni volta che cambia il testo.
             */
            private void update() {
                if (isUpdatingRouteField) return;

                String q = view.routeSearchField.getText().trim();
                if (q.isEmpty()) return;

                List<String> suggestions = model.searchRoutesWithDirections(q);

                view.showRouteSuggestions(
                        suggestions.stream().limit(10).toList(),
                        selected -> {
                            isUpdatingRouteField = true;
                            view.routeSearchField.setText(selected);
                            isUpdatingRouteField = false;

                            manageController.showRouteFromSearch(selected);
                        }
                );
            }
        });
    }

    /**
     * Esegue la ricerca fermate in background tramite SwingWorker,
     * evitando blocchi dell’interfaccia.
     *
     * @param view vista della barra di ricerca
     */
    private void runStopSearch(SearchView view) {
        String q = view.stopSearchField.getText().trim();
        if (q.isEmpty()) return;

        new SwingWorker<List<Stops>, Void>() {
            @Override
            protected List<Stops> doInBackground() {
                return model.searchStops(q);
            }

            @Override
            protected void done() {
                try {
                    List<Stops> results = get();

                    List<String> labels = results.stream()
                            .map(stop -> {
                                String code = stop.getStop_code();
                                if (code != null && !code.isEmpty()) {
                                    return stop.getStop_name() + " [" + code + "]";
                                }
                                return stop.getStop_name();
                            })
                            .toList();

                    view.showStopSuggestions(labels, selected -> onStopSelected(selected, view));
                } catch (Exception ignored) {}
            }
        }.execute();
    }

    /**
     * Gestisce la selezione di una fermata dai suggerimenti.
     * <ul>
     *     <li>Estrae nome e codice</li>
     *     <li>Trova la fermata nel modello</li>
     *     <li>Mostra waypoint sulla mappa</li>
     *     <li>Mostra popup dettagli tramite ManageController</li>
     * </ul>
     *
     * @param selected stringa selezionata dall’utente
     * @param view vista della barra di ricerca
     */
    private void onStopSelected(String selected, SearchView view) {
        isUpdatingStopField = true;

        String stopName;
        String stopCode = null;

        if (selected.contains("[") && selected.contains("]")) {
            int bracketStart = selected.lastIndexOf("[");
            int bracketEnd = selected.lastIndexOf("]");
            stopName = selected.substring(0, bracketStart).trim();
            stopCode = selected.substring(bracketStart + 1, bracketEnd).trim();
        } else {
            stopName = selected.trim();
        }

        view.stopSearchField.setText(stopName);
        isUpdatingStopField = false;

        Stops stop = null;

        if (stopCode != null && !stopCode.isEmpty()) {
            final String code = stopCode;

            stop = model.stopsList.stream()
                    .filter(s -> code.equals(s.getStop_code()))
                    .findFirst()
                    .orElse(null);

            if (stop == null) {
                stop = model.stopsList.stream()
                        .filter(s -> code.equals(s.getStop_id()))
                        .findFirst()
                        .orElse(null);
            }
        }

        if (stop == null) {
            final String name = stopName;
            stop = model.stopsList.stream()
                    .filter(s -> s.getStop_name().equalsIgnoreCase(name))
                    .findFirst()
                    .orElse(null);
        }

        if (stop == null) return;

        WayPointModel wp = new WayPointModel(
                stop.getStop_id(),
                stop.getStop_name(),
                new GeoPosition(stop.getStop_lat(), stop.getStop_lon())
        );

        mapController.showWaypoint(wp);

        manageController.showStopDetails(stop.getStop_id());
    }
}
