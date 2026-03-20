package org.example.model;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Modello che rappresenta una riga del file GTFS <b>trips.txt</b>.
 * <p>
 * Ogni trip (viaggio) definisce un percorso specifico di una linea,
 * con direzione, shape e altre informazioni operative.
 *
 * Campi principali:
 * <ul>
 *     <li><b>route_id</b> — linea a cui appartiene il trip</li>
 *     <li><b>service_id</b> — calendario di servizio</li>
 *     <li><b>trip_id</b> — identificatore univoco del viaggio</li>
 *     <li><b>trip_headsign</b> — direzione mostrata all’utente</li>
 *     <li><b>trip_short_name</b> — nome breve del viaggio (opzionale)</li>
 *     <li><b>direction_id</b> — direzione (0 o 1)</li>
 *     <li><b>block_id</b> — blocco operativo</li>
 *     <li><b>shape_id</b> — shape associata al percorso</li>
 *     <li><b>wheelchair_accessible</b> — accessibilità</li>
 *     <li><b>exceptional</b> — flag per corse speciali</li>
 * </ul>
 */
public class Trips {

    private String route_id;
    private String service_id;
    private String trip_id;
    private String trip_headsign;
    private String trip_short_name;
    private String direction_id;
    private String block_id;
    private String shape_id;
    private String wheelchair_accessible;
    private String exceptional;

    /** Costruttore vuoto richiesto per la creazione dinamica degli oggetti. */
    public Trips() {}

    // ============================================================
    //                         SETTER
    // ============================================================

    public void setRoute_id(String route_id) {
        this.route_id = route_id;
    }

    public void setService_id(String service_id) {
        this.service_id = service_id;
    }

    public void setTrip_id(String trip_id) {
        this.trip_id = trip_id;
    }

    public void setTrip_headsign(String trip_headsign) {
        this.trip_headsign = trip_headsign;
    }

    public void setTrip_short_name(String trip_short_name) {
        this.trip_short_name = trip_short_name;
    }

    public void setDirection_id(String direction_id) {
        this.direction_id = direction_id;
    }

    public void setBlock_id(String block_id) {
        this.block_id = block_id;
    }

    public void setShape_id(String shape_id) {
        this.shape_id = shape_id;
    }

    public void setWheelchair_accessible(String wheelchair_accessible) {
        this.wheelchair_accessible = wheelchair_accessible;
    }

    public void setExceptional(String exceptional) {
        this.exceptional = exceptional;
    }

    // ============================================================
    //                     LETTURA CSV (InputStream)
    // ============================================================

    /**
     * Legge il file GTFS <b>trips.txt</b> da un InputStream.
     * <p>
     * Ogni riga viene convertita in un oggetto {@link Trips}.
     *
     * @param inputStream stream del file trips.txt
     * @return lista di Trips
     */
    public static List<Trips> readFromCSVFromStream(InputStream inputStream) {
        List<Trips> tripsList = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String[] nextLine;
            reader.readNext(); // salta l'intestazione

            while ((nextLine = reader.readNext()) != null) {
                Trips trips = new Trips();
                trips.setRoute_id(nextLine[0]);
                trips.setService_id(nextLine[1]);
                trips.setTrip_id(nextLine[2]);
                trips.setTrip_headsign(nextLine[3]);
                trips.setTrip_short_name(nextLine[4]);
                trips.setDirection_id(nextLine[5]);
                trips.setBlock_id(nextLine[6]);
                trips.setShape_id(nextLine[7]);
                trips.setWheelchair_accessible(nextLine[8]);
                trips.setExceptional(nextLine[9]);

                tripsList.add(trips);
            }

        } catch (IOException | CsvValidationException e) {
            throw new RuntimeException("Errore lettura trips.txt", e);
        }

        return tripsList;
    }

    // ============================================================
    //                         GETTER
    // ============================================================

    /** Restituisce il route_id della linea. */
    public String getRoute_id() {return this.route_id;}

    /** Restituisce il trip_headsign (direzione). */
    public String getTrip_headsign() {return this.trip_headsign;}

    /** Restituisce il trip_id. */
    public String getTrip_id() { return this.trip_id;}

    /** Restituisce il direction_id (0 o 1). */
    public String getDirection_id() {return this.direction_id;}

    /** Restituisce la shape_id associata al viaggio. */
    public String getShape_id() { return this.shape_id; }
}
