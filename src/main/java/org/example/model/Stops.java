package org.example.model;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Modello che rappresenta una riga del file GTFS <b>stops.txt</b>.
 * <p>
 * Ogni fermata contiene:
 * <ul>
 *     <li><b>stop_id</b> — identificatore univoco</li>
 *     <li><b>stop_code</b> — codice pubblico (opzionale)</li>
 *     <li><b>stop_name</b> — nome della fermata</li>
 *     <li><b>stop_desc</b> — descrizione (opzionale)</li>
 *     <li><b>stop_lat</b> — latitudine</li>
 *     <li><b>stop_lon</b> — longitudine</li>
 *     <li><b>stop_url</b> — URL informativo</li>
 *     <li><b>wheelchair_boarding</b> — accessibilità</li>
 *     <li><b>stop_timezone</b> — fuso orario</li>
 *     <li><b>location_type</b> — tipo di fermata (0=stop, 1=station, ecc.)</li>
 *     <li><b>parent_station</b> — stazione padre (per fermate interne)</li>
 * </ul>
 */
public class Stops {

    private String stop_id;
    private String stop_code;
    private String stop_name;
    private String stop_desc;
    private double stop_lat;
    private double stop_lon;
    private String stop_url;
    private String wheelchair_boarding;
    private String stop_timezone;
    private Integer location_type;
    private String parent_station;

    /** Costruttore vuoto richiesto per la creazione dinamica degli oggetti. */
    public Stops () {}

    // ============================================================
    //                         SETTER
    // ============================================================

    /** Imposta l'ID della fermata. */
    public void setStop_id(String stop_id) {
        this.stop_id = stop_id;
    }

    /** Imposta il codice pubblico della fermata. */
    public void setStop_code(String stop_code) {
        this.stop_code = stop_code;
    }

    /** Imposta il nome della fermata. */
    public void setStop_name(String stop_name) {
        this.stop_name = stop_name;
    }

    /** Imposta la descrizione della fermata. */
    public void setStop_desc(String stop_desc) {
        this.stop_desc = stop_desc;
    }

    /** Imposta la latitudine convertendola da stringa a double. */
    public void setStop_lat(String stop_lat) {
        this.stop_lat = Double.parseDouble(stop_lat);
    }

    /** Imposta la longitudine convertendola da stringa a double. */
    public void setStop_lon(String stop_lon) {
        this.stop_lon = Double.parseDouble(stop_lon);
    }

    /** Imposta l'URL informativo della fermata. */
    public void setStop_url(String stop_url) {
        this.stop_url = stop_url;
    }

    /** Imposta il valore di accessibilità della fermata. */
    public void setWheelchair_boarding(String wheelchair_boarding) {
        this.wheelchair_boarding = wheelchair_boarding;
    }

    /** Imposta il fuso orario della fermata. */
    public void setStop_timezone(String stop_timezone) {
        this.stop_timezone = stop_timezone;
    }

    /** Imposta il tipo di fermata (0=stop, 1=station, ecc.). */
    public void setLocation_type(Integer location_type) {
        this.location_type = location_type;
    }

    /** Imposta la stazione padre (per fermate interne). */
    public void setParent_station(String parent_station) {
        this.parent_station = parent_station;
    }

    // ============================================================
    //                     LETTURA CSV (InputStream)
    // ============================================================

    /**
     * Legge il file GTFS <b>stops.txt</b> da un InputStream.
     * <p>
     * Gestisce campi mancanti e converte automaticamente latitudine e longitudine.
     *
     * @param inputStream stream del file stops.txt
     * @return lista di oggetti {@link Stops}
     */
    public static List<Stops> readFromCSVFromStream(InputStream inputStream) {
        List<Stops> stopsList = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new InputStreamReader(inputStream, "UTF-8"))) {

            String[] nextLine;
            reader.readNext(); // salta l'intestazione

            while ((nextLine = reader.readNext()) != null) {
                Stops stop = new Stops();

                stop.setStop_id(getField(nextLine, 0));
                stop.setStop_code(getField(nextLine, 1));
                stop.setStop_name(getField(nextLine, 2));
                stop.setStop_desc(getField(nextLine, 3));

                String lat = getField(nextLine, 4);
                String lon = getField(nextLine, 5);
                if (!lat.isEmpty() && !lon.isEmpty()) {
                    stop.setStop_lat(lat);
                    stop.setStop_lon(lon);
                }

                stop.setStop_url(getField(nextLine, 6));
                stop.setWheelchair_boarding(getField(nextLine, 7));
                stop.setStop_timezone(getField(nextLine, 8));

                String locationTypeStr = getField(nextLine, 9).trim();
                if (!locationTypeStr.isEmpty()) {
                    try {
                        stop.setLocation_type(Integer.valueOf(locationTypeStr));
                    } catch (NumberFormatException e) {
                        stop.setLocation_type(null);
                    }
                } else {
                    stop.setLocation_type(null);
                }

                stop.setParent_station(getField(nextLine, 10));

                stopsList.add(stop);
            }

        } catch (IOException | CsvValidationException e) {
            throw new RuntimeException("Errore lettura stops.txt", e);
        }

        return stopsList;
    }

    /**
     * Helper per gestire campi mancanti nel CSV.
     *
     * @param array riga CSV
     * @param index indice del campo
     * @return stringa pulita oppure stringa vuota
     */
    private static String getField(String[] array, int index) {
        if (index < array.length && array[index] != null) {
            return array[index].trim();
        }
        return "";
    }

    // ============================================================
    //                         GETTER
    // ============================================================

    /** Restituisce il codice pubblico della fermata. */
    public String getStop_code() {return this.stop_code;}

    /** Restituisce il nome della fermata. */
    public String getStop_name() {return this.stop_name;}

    /** Restituisce l'ID della fermata. */
    public String getStop_id() {return this.stop_id;}

    /** Restituisce la longitudine della fermata. */
    public double getStop_lon() {return this.stop_lon;}

    /** Restituisce la latitudine della fermata. */
    public double getStop_lat() {return this.stop_lat;}

    /** Restituisce il tipo di fermata (0=stop, 1=station, ecc.). */
    public Integer getLocation_type() {return this.location_type;}

}
