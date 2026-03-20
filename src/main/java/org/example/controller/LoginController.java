package org.example.controller;

import org.example.model.FavoriteUserModel;
import org.example.model.*;
import org.example.utilities.*;
import org.example.view.*;
import org.jxmapviewer.JXMapViewer;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

/**
 * Controller responsabile della gestione del processo di login,
 * sia in modalità Guest che tramite autenticazione utente.
 * Si occupa di:
 * <ul>
 *     <li>Gestire i pulsanti della schermata di login</li>
 *     <li>Inizializzare la mappa e i servizi realtime</li>
 *     <li>Creare e collegare i vari controller dell’applicazione</li>
 *     <li>Caricare e gestire i preferiti dell’utente autenticato</li>
 * </ul>
 */
public class LoginController {

    private final LoginView loginView;
    private final LoginModel loginModel;
    private final SearchModel searchModel;

    /**
     * Costruttore del LoginController.
     * Inizializza la vista, il modello e il modello di ricerca,
     * quindi avvia la configurazione dei listener.
     *
     * @param loginView   vista della schermata di login
     * @param loginModel  modello che gestisce autenticazione e registrazione
     * @param searchModel modello contenente i dati GTFS
     */
    public LoginController(LoginView loginView, LoginModel loginModel, SearchModel searchModel) {
        this.loginView = loginView;
        this.loginModel = loginModel;
        this.searchModel = searchModel;
        init();
    }

    /**
     * Inizializza tutti i listener della schermata di login.
     * Gestisce:
     * <ul>
     *     <li>Accesso come Guest</li>
     *     <li>Login con credenziali</li>
     *     <li>Apertura della schermata di registrazione</li>
     * </ul>
     * Ogni modalità crea e collega dinamicamente tutti i controller necessari
     * per avviare l’applicazione.
     */
    public void init() {

        // LOGIN COME OSPITE
        loginView.getGuestButton().addActionListener(e -> {
            loginView.setStatus("✅ Accesso come Guest!");
            loginView.close();

            // --- CREAZIONE GESTIONE STATUS ---
            StatusController statusController = new StatusController();

            if (!statusController.isOnline()) {
                JOptionPane.showMessageDialog(null,
                        "⚠️ Dati realtime non disponibili (nessuna connessione internet)",
                        "Connessione", JOptionPane.WARNING_MESSAGE);
            }

            // --- CREO LA BARRA DI RICERCA (SENZA PREFERITI) ---
            SearchView searchView = new SearchView();
            FavoriteView favoriteView = new FavoriteView();
            StatusView statusView = new StatusView(statusController);

            // --- TIMER PER STATUS ---
            Timer timer = new Timer(1000, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    statusView.updateStatus();
                }
            });
            timer.start();

            // --- CREO MAPPA ---
            HomeView homeView = new HomeView(searchView, favoriteView, statusView, statusController);

            // --- MOSTRA FINESTRA MAPPA ---
            JFrame frame = new JFrame("Mappa - Guest Mode");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(homeView);
            frame.setLocationRelativeTo(null);
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
            frame.setVisible(true);

            // --- VIEW POPUP ---
            ManageView manageView = new ManageView(frame, searchModel);

            // --- SERVIZI REALTIME ---
            String tripUrl = "https://romamobilita.it/sites/default/files/rome_rtgtfs_trip_updates_feed.pb";
            String vehicleUrl = "https://romamobilita.it/sites/default/files/rome_rtgtfs_vehicle_positions_feed.pb";

            // --- FETCHER DATI REALTIME ---
            RealTimeFetcher realTimeFetcher = new RealTimeFetcher(tripUrl, vehicleUrl);

            // --- PARSER DATI REALTIME ---
            RealTimeParser realTimeParser = new RealTimeParser();

            // --- LETTURA VEICOLI REALTIME ---
            RealTimeBusService realTimeBusService = new RealTimeBusService(realTimeFetcher, searchModel);

            // --- LETTURA TRIP REALTIME CON CALCOLO RITARDI ---
            RealTimeDelayService realTimeDelayService = new RealTimeDelayService(realTimeFetcher, realTimeParser, searchModel);

            // --- CONTROLLER PER LA MAPPA ---
            MapController mapController = new MapController(homeView, realTimeDelayService, frame);

            // --- CONTROLLER POPUP ---
            ManageController manageController = new ManageController(frame, searchModel, null, mapController, homeView, statusController, realTimeFetcher, realTimeDelayService, realTimeBusService);

            FavoriteController.GuestFavoriteController guestFavoriteController =
                    new FavoriteController.GuestFavoriteController();

            manageController.setFavoriteController(guestFavoriteController);

            JXMapViewer mapViewer = homeView.getMapViewer();

            // --- CONTROLLER PER LA RICERCA ---
            SearchController searchController = new SearchController(searchView, searchModel, manageController, mapViewer, mapController, homeView);
        });

        // LOGIN CON ACCOUNT
        loginView.getLoginButton().addActionListener(e -> {
            String username = loginView.getUsername();
            String password = loginView.getPassword();

            if (loginModel.authenticate(username, password)) {
                loginView.setStatus("✅ Login effettuato con successo!");
                SwingUtilities.getWindowAncestor(loginView.getLoginButton()).dispose();

                // --- CREAZIONE GESTIONE STATUS ---
                StatusController statusController = new StatusController();

                if (!statusController.isOnline()) {
                    JOptionPane.showMessageDialog(null,
                            "⚠️ Dati realtime non disponibili (nessuna connessione internet), gli orari mostrati sono relativi ai dati statici programmati e non considerano eventuali variazioni ",
                            "Connessione", JOptionPane.WARNING_MESSAGE);
                }

                File favoritesFile = new File("favorites_" + username + ".txt");

                // --- SERVIZI REALTIME ---
                String tripUrl = "https://romamobilita.it/sites/default/files/rome_rtgtfs_trip_updates_feed.pb";
                String vehicleUrl = "https://romamobilita.it/sites/default/files/rome_rtgtfs_vehicle_positions_feed.pb";

                // --- VIEW BARRA DI RICERCA ---
                SearchView searchView = new SearchView();

                // --- VIEW PREFERITI (BOTTONE) ---
                FavoriteView favoriteView = new FavoriteView();

                // --- CONTROLLER PER STATUS (CONNESSIONE) ---
                StatusController controller = new StatusController();

                // --- VIEW STATUS CONNESSIONE ---
                StatusView statusView = new StatusView(controller);

                // --- TIMER PER CONTROLLARE CAMBIO STATUS ---
                Timer timer = new Timer(1000, new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        statusView.updateStatus();
                    }
                });
                timer.start();

                // --- CREO MAPPA ---
                HomeView homeView = new HomeView(searchView, favoriteView, statusView, statusController);

                // --- MOSTRA LA FINESTRA MAPPA ---
                JFrame frame = new JFrame("Mappa");
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.add(homeView);
                frame.setLocationRelativeTo(null);
                frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
                frame.setVisible(true);

                // --- VIEW PREFERITI (POPUP) ---
                FavoriteView.FavoritePopupView favoritePopupView = new FavoriteView.FavoritePopupView(frame);

                // --- VIEW POPUP ---
                ManageView manageView = new ManageView(frame, searchModel);

                // --- GESTIONE FILE PREFERITI ---
                FavoriteUserModel userFavorites;
                try {
                    userFavorites = FavoriteUserModel.loadFromTextFile(favoritesFile);
                } catch (Exception ex) {
                    userFavorites = new FavoriteUserModel();
                }

                // --- PARSER DATI REALTIME ---
                RealTimeParser realTimeParser = new RealTimeParser();

                // --- FETCHER DATI REALTIME ---
                RealTimeFetcher realTimeFetcher = new RealTimeFetcher(tripUrl, vehicleUrl);

                // --- LETTURA VEICOLI REALTIME ---
                RealTimeBusService realTimeBusService = new RealTimeBusService(realTimeFetcher, searchModel);

                // --- LETTURA TRIP REALTIME CON CALCOLO RITARDI ---
                RealTimeDelayService realTimeDelayService = new RealTimeDelayService(realTimeFetcher, realTimeParser, searchModel);

                // --- CONTROLLER PER LA MAPPA ---
                MapController mapController = new MapController(homeView, realTimeDelayService, frame);

                // --- CONTROLLER POPUP ---
                ManageController manageController = new ManageController(frame, searchModel, null, mapController, homeView, statusController, realTimeFetcher, realTimeDelayService, realTimeBusService);

                // --- CONTROLLER PREFERITI ---
                FavoriteController favoriteController = new FavoriteController(favoriteView, favoritePopupView, userFavorites, manageController, favoritesFile, searchModel, homeView, mapController);
                manageController.setFavoriteController(favoriteController);

                JXMapViewer mapViewer = homeView.getMapViewer();

                // --- CONTROLLER PER LA RICERCA ---
                SearchController searchController = new SearchController(searchView, searchModel, manageController, mapViewer, mapController, homeView);

                // --- LISTENER PER I PREFERITI ---
                manageView.setFavoriteButtonListener(new ManageView.FavoriteButtonListener() {
                    public void onFavoriteAdded(String itemId, String itemType) {
                        if (itemType.equals("line")) {
                            String[] parts = itemId.split("\\|", 2);
                            String lineNumber = parts[0];
                            String direction = (parts.length > 1) ? parts[1] : "";
                            favoriteController.addFavoriteLine(lineNumber, direction);
                        }
                        if (itemType.equals("stop")) {
                            favoriteController.addFavoriteStop(itemId);
                        }
                    }

                    public void onFavoriteRemoved(String itemId, String itemType) {
                        if (itemType.equals("line")) {
                            String[] parts = itemId.split("\\|", 2);
                            String lineNumber = parts[0];
                            String direction = (parts.length > 1) ? parts[1] : "";
                            favoriteController.removeFavoriteLine(lineNumber, direction);
                        }
                        if (itemType.equals("stop")) {
                            favoriteController.removeFavoriteStop(itemId);
                        }
                    }
                });

            } else {
                loginView.setStatus("❌ Username o password errati.");
            }
        });

        // APRE REGISTRAZIONE
        loginView.getRegisterButton().addActionListener(e -> {
            loginView.close();
            new RegistrationView(loginModel, searchModel);
        });
    }
}
