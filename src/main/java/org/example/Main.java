package org.example;

import org.example.controller.LoginController;
import org.example.model.*;
import org.example.view.LoadingView;
import org.example.view.LoginView;
import org.example.view.HomeView;

import javax.swing.*;
import java.io.InputStream;
import java.util.List;

/**
 * Classe principale dell’applicazione.
 * <p>
 * Responsabilità:
 * <ul>
 *     <li>Mostrare la schermata di caricamento (LoadingView)</li>
 *     <li>Caricare i file GTFS statici dal classpath in background tramite SwingWorker</li>
 *     <li>Creare il {@link SearchModel} con tutti i dati GTFS</li>
 *     <li>Mostrare la schermata di login e inizializzare il {@link LoginController}</li>
 * </ul>
 *
 * L’avvio del caricamento è asincrono per evitare blocchi della UI.
 */
public class Main {

    /**
     * Entry point dell’applicazione.
     *
     * @param args argomenti da linea di comando (non utilizzati)
     */
    public static void main(String[] args) {

        try {
            // Mostra schermata di caricamento
            LoadingView loading = new LoadingView(null);
            loading.setVisible(true);

            // Caricamento GTFS in background
            new SwingWorker<SearchModel, Void>() {

                @Override
                protected SearchModel doInBackground() throws Exception {

                    System.out.println("DEBUG: inizio lettura GTFS");

                    int step = 0;
                    loading.setProgress(step, "Avvio caricamento…");

                    // === STOPS ===
                    InputStream stopsStream = HomeView.class.getResourceAsStream("/rome_static_gtfs/stops.txt");
                    List<Stops> stopsList = Stops.readFromCSVFromStream(stopsStream);

                    step = 20;
                    loading.setProgress(step, "Fermate caricate (" + stopsList.size() + ")");

                    // === ROUTES ===
                    InputStream routesStream = HomeView.class.getResourceAsStream("/rome_static_gtfs/routes.txt");
                    List<Routes> routesList = Routes.readFromCSVFromStream(routesStream);

                    step = 40;
                    loading.setProgress(step, "Linee caricate (" + routesList.size() + ")");

                    // === TRIPS ===
                    InputStream tripsStream = HomeView.class.getResourceAsStream("/rome_static_gtfs/trips.txt");
                    List<Trips> tripsList = Trips.readFromCSVFromStream(tripsStream);

                    step = 60;
                    loading.setProgress(step, "Viaggi caricati (" + tripsList.size() + ")");

                    // === STOP TIMES ===
                    InputStream stopTimesStream = HomeView.class.getResourceAsStream("/rome_static_gtfs/stop_times.txt");
                    List<StopTimes> stopTimesList = StopTimes.readFromCSVFromStream(stopTimesStream);

                    step = 80;
                    loading.setProgress(step, "Orari caricati (" + stopTimesList.size() + ")");

                    // === SHAPES ===
                    InputStream shapesStream = HomeView.class.getResourceAsStream("/rome_static_gtfs/shapes.txt");
                    List<Shapes> shapesList = Shapes.readFromCSVFromStream(shapesStream);

                    step = 95;
                    loading.setProgress(step, "Percorsi caricati (" + shapesList.size() + ")");

                    // Costruzione modello di ricerca
                    SearchModel model = new SearchModel(
                            stopsList, routesList, tripsList, stopTimesList, shapesList
                    );

                    step = 100;
                    loading.setProgress(step, "Completato");

                    return model;
                }

                @Override
                protected void done() {
                    try {
                        // Recupera il modello caricato
                        SearchModel searchModel = get();

                        loading.dispose();

                        // Avvia schermata login
                        LoginModel loginModel = new LoginModel();
                        LoginView loginView = new LoginView();
                        loginView.getFrame().setVisible(true);

                        new LoginController(loginView, loginModel, searchModel);

                    } catch (Exception e) {
                        e.printStackTrace();
                        loading.dispose();

                        JOptionPane.showMessageDialog(
                                null,
                                "Errore durante il caricamento dei dati:\n" + e.getMessage(),
                                "Errore",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }

            }.execute();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
