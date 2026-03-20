package org.example.controller;

import org.example.model.*;
import org.example.view.FavoriteView;
import org.example.view.FavoriteView.FavoritePopupView;
import org.example.view.HomeView;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller responsabile della gestione dei preferiti dell’utente,
 * incluse linee e fermate. Si occupa di:
 * <ul>
 *     <li>Mostrare popup dei preferiti</li>
 *     <li>Aggiungere e rimuovere preferiti</li>
 *     <li>Salvare i preferiti su file</li>
 *     <li>Interagire con la mappa tramite {@link ManageController}</li>
 * </ul>
 *
 * Supporta anche una modalità Guest tramite {@link GuestFavoriteController},
 * che non salva nulla su file e non interagisce con la UI.
 */
public class FavoriteController {

    private FavoriteView view;
    private FavoritePopupView popupView;
    private FavoriteUserModel userFavorites;
    private ManageController manageController;
    private File favoritesFile;
    private SearchModel searchModel;
    private HomeView homeView;
    private MapController mapController;

    /**
     * Costruttore principale del controller dei preferiti.
     * Inizializza viste, modelli e controller necessari.
     * Se la view è presente, imposta automaticamente i listener.
     *
     * @param view            vista principale con pulsante cuore e toggle
     * @param popupView       popup che mostra linee e fermate preferite
     * @param userFavorites   modello che gestisce i preferiti dell’utente
     * @param manageController controller per mostrare dettagli su mappa
     * @param favoritesFile   file di persistenza dei preferiti
     * @param searchModel     modello contenente dati GTFS
     * @param homeView        vista principale della mappa
     * @param mapController   controller della mappa
     */
    public FavoriteController(FavoriteView view, FavoritePopupView popupView,
                              FavoriteUserModel userFavorites,
                              ManageController manageController,
                              File favoritesFile,
                              SearchModel searchModel, HomeView homeView,
                              MapController mapController) {

        this.view = view;
        this.popupView = popupView;
        this.userFavorites = userFavorites;
        this.manageController = manageController;
        this.favoritesFile = favoritesFile;
        this.searchModel = searchModel;
        this.homeView = homeView;
        this.mapController = mapController;

        if (view != null) {
            initController();
        }
    }

    // ---------------------------------------------------------
    // METODI PUBBLICI
    // ---------------------------------------------------------

    /**
     * Aggiunge una linea ai preferiti dell’utente, se non già presente.
     * Dopo l’aggiunta, salva su file e aggiorna il popup se visibile.
     *
     * @param lineNumber numero della linea
     * @param direction  directionId della linea
     */
    public void addFavoriteLine(String lineNumber, String direction) {
        if (!userFavorites.isFavoriteLine(lineNumber, direction)) {
            userFavorites.addFavoriteLine(lineNumber, direction);
            saveFavorites();

            if (popupView.isVisible()) {
                handleLinesClick();
            }
        }
    }

    /**
     * Rimuove una linea dai preferiti dell’utente, se presente.
     * Dopo la rimozione, salva su file e aggiorna il popup se visibile.
     *
     * @param lineNumber numero della linea
     * @param direction  directionId della linea
     */
    public void removeFavoriteLine(String lineNumber, String direction) {
        if (userFavorites.isFavoriteLine(lineNumber, direction)) {
            userFavorites.removeFavoriteLine(lineNumber, direction);
            saveFavorites();

            if (popupView.isVisible()) {
                handleLinesClick();
            }
        }
    }

    /**
     * Aggiunge una fermata ai preferiti dell’utente, se non già presente.
     * Dopo l’aggiunta, salva su file e aggiorna il popup se visibile.
     *
     * @param stop nome della fermata
     */
    public void addFavoriteStop(String stop) {
        if (!userFavorites.isFavoriteStop(stop)) {
            userFavorites.addFavoriteStop(stop);
            saveFavorites();

            if (popupView.isVisible()) {
                popupView.showFavoriteStops(
                        new ArrayList<>(userFavorites.getFavoriteStops()),
                        searchModel.stopsList,
                        s -> {}
                );
            }
        }
    }

    /**
     * Rimuove una fermata dai preferiti dell’utente, se presente.
     * Dopo la rimozione, salva su file e aggiorna il popup se visibile.
     *
     * @param stop nome della fermata
     */
    public void removeFavoriteStop(String stop) {
        if (userFavorites.isFavoriteStop(stop)) {
            userFavorites.removeFavoriteStop(stop);
            saveFavorites();

            if (popupView.isVisible()) {
                popupView.showFavoriteStops(
                        new ArrayList<>(userFavorites.getFavoriteStops()),
                        searchModel.stopsList,
                        s -> {}
                );
            }
        }
    }

    /**
     * Verifica se una fermata è presente tra i preferiti dell’utente.
     *
     * @param stop nome della fermata
     * @return true se è nei preferiti, false altrimenti
     */
    public boolean isStopFavorited(String stop) {
        return userFavorites.isFavoriteStop(stop);
    }

    /**
     * Verifica se una linea è presente tra i preferiti dell’utente.
     *
     * @param line      numero della linea
     * @param direction directionId della linea
     * @return true se è nei preferiti, false altrimenti
     */
    public boolean isLineFavorited(String line, String direction) {
        return userFavorites.isFavoriteLine(line, direction);
    }

    // ---------------------------------------------------------
    // METODI PRIVATI (con Javadoc come richiesto)
    // ---------------------------------------------------------

    /**
     * Inizializza i listener dei pulsanti della vista principale.
     * Gestisce apertura/chiusura del pannello preferiti e apertura dei popup.
     */
    private void initController() {
        view.getHeartButton().addActionListener(e -> view.toggleExpanded());
        view.getLinesButton().addActionListener(e -> handleLinesClick());
        view.getStopsButton().addActionListener(e -> handleStopsClick());
    }

    /**
     * Gestisce il click sul pulsante delle linee preferite.
     * Converte gli ID salvati in stringhe leggibili e mostra il popup.
     * Posiziona il popup in modo corretto sullo schermo.
     */
    private void handleLinesClick() {
        List<String> linesToDisplay = new ArrayList<>();
        List<String> originalLineIds = new ArrayList<>(userFavorites.getFavoriteLines());

        for (String lineId : originalLineIds) {
            String cleanId = lineId.startsWith("line_") ? lineId.substring(5) : lineId;
            String[] parts = cleanId.split("\\|", 2);
            String routeNumber = parts[0];
            String directionId = (parts.length > 1) ? parts[1] : "0";

            String directionName = searchModel.getDirectionNameFromId(routeNumber, directionId);
            String arrow = "0".equals(directionId) ? "→" : "←";

            linesToDisplay.add("Linea " + routeNumber + " " + arrow + " " + directionName);
        }

        popupView.showFavoriteLines(linesToDisplay, lineDisplay -> {
            if (manageController != null) {
                manageController.showRouteFromSearch(lineDisplay);
            }
        });

        positionPopup();
    }

    /**
     * Gestisce il click sul pulsante delle fermate preferite.
     * Mostra il popup con la lista delle fermate e collega il click
     * alla visualizzazione dei dettagli sulla mappa.
     */
    private void handleStopsClick() {
        List<String> favoriteStops = new ArrayList<>(userFavorites.getFavoriteStops());

        popupView.showFavoriteStops(favoriteStops, searchModel.stopsList, stopName -> {
            Stops stop = searchModel.stopsList.stream()
                    .filter(s ->
                            s.getStop_id().equals(stopName)
                                    || s.getStop_id().replace("stop_","").equals(stopName)
                                    || s.getStop_name().equalsIgnoreCase(stopName)
                    )
                    .findFirst()
                    .orElse(null);

            if (stop != null && manageController != null) {
                manageController.showStopDetails(stop.getStop_id());
            }

        });

        positionPopup();
    }

    /**
     * Calcola la posizione corretta del popup dei preferiti
     * in base alla posizione del pulsante cuore e ai limiti dello schermo.
     * Evita che il popup esca fuori dallo schermo.
     */
    private void positionPopup() {
        Point buttonLocation = view.getHeartButton().getLocationOnScreen();
        Dimension popupSize = popupView.getSize();

        if (popupSize.width == 0) {
            popupView.pack();
            popupSize = popupView.getSize();
        }

        int x = buttonLocation.x + (view.getHeartButton().getWidth() / 2) - (popupSize.width / 2);
        int y = buttonLocation.y + view.getHeartButton().getHeight();

        Rectangle screenBounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();

        if (x + popupSize.width > screenBounds.x + screenBounds.width) {
            x = screenBounds.x + screenBounds.width - popupSize.width;
        }
        if (x < screenBounds.x) {
            x = screenBounds.x;
        }
        if (y + popupSize.height > screenBounds.y + screenBounds.height) {
            y = buttonLocation.y - popupSize.height;
        }

        popupView.showAt(x, y);
    }

    /**
     * Salva i preferiti dell’utente sul file di persistenza.
     * Gestisce eventuali errori di I/O.
     */
    private void saveFavorites() {
        try {
            userFavorites.saveToTextFile(favoritesFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ---------------------------------------------------------
    // CLASSE INTERNA: GUEST MODE
    // ---------------------------------------------------------

    /**
     * Versione del FavoriteController utilizzata in modalità Guest.
     * Non salva nulla su file e non interagisce con viste o controller.
     * Tutte le operazioni sono in-memory e non producono effetti collaterali.
     */
    public static class GuestFavoriteController extends FavoriteController {

        /**
         * Costruttore della modalità Guest.
         * Inizializza un modello vuoto e nessuna vista o controller.
         */
        public GuestFavoriteController() {
            super(null, null, new FavoriteUserModel(), null, null, null, null, null);
        }

        @Override
        public void addFavoriteLine(String lineNumber, String direction) { }

        @Override
        public void removeFavoriteLine(String lineNumber, String direction) { }

        @Override
        public void addFavoriteStop(String stop) { }

        @Override
        public void removeFavoriteStop(String stop) { }

        @Override
        public boolean isStopFavorited(String stop) { return false; }

        @Override
        public boolean isLineFavorited(String line, String direction) { return false; }
    }
}
