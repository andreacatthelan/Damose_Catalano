package org.example.model;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;

import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Modello che rappresenta una riga del file GTFS <b>stop_times.txt</b>.
 * <p>
 * Ogni riga descrive il passaggio di un trip (viaggio) in una fermata specifica.
 * I campi principali sono:
 * <ul>
 *     <li><b>trip_id</b> — viaggio a cui appartiene la riga</li>
 *     <li><b>arrival_time</b> — orario di arrivo</li>
 *     <li><b>departure_time</b> — orario di partenza</li>
 *     <li><b>stop_id</b> — fermata</li>
 *     <li><b>stop_sequence</b> — ordine della fermata nel viaggio</li>
 *     <li><b>stop_headsign</b> — direzione specifica per quella fermata</li>
 *     <li><b>pickup_type</b> — modalità di salita</li>
 *     <li><b>drop_off_type</b> — modalità di discesa</li>
 *     <li><b>shape_dist_traveled</b> — distanza percorsa sulla shape</li>
 *     <li><b>timepoint</b> — indica se l’orario è preciso o stimato</li>
 * </ul>
 */
public class StopTimes {

    private String trip_id;
    private String arrival_time;
    private String departure_time;
    private String stop_id;
    private String stop_sequence;
    private String stop_headsign;
    private String pickup_type;
    private String drop_off_type;
    private String shape_dist_traveled;
    private String timepoint;

    /** Costruttore vuoto richiesto per la creazione dinamica degli oggetti. */
    public StopTimes() {}

    // ============================================================
    //                         SETTER
    // ============================================================

    public void setTrip_id(String trip_id) {
        this.trip_id = trip_id;
    }

    public void setArrival_time(String arrival_time) {
        this.arrival_time = arrival_time;
    }

    public void setDeparture_time(String departure_time) {
        this.departure_time = departure_time;
    }

    public void setStop_id(String stop_id) {
        this.stop_id = stop_id;
    }

    public void setStop_sequence(String stop_sequence) {
        this.stop_sequence = stop_sequence;
    }

    public void setStop_headsign(String stop_headsign) {
        this.stop_headsign = stop_headsign;
    }

    public void setPickup_type(String pickup_type) {
        this.pickup_type = pickup_type;
    }

    public void setDrop_off_type(String drop_off_type) {
        this.drop_off_type = drop_off_type;
    }

    public void setShape_dist_traveled(String shape_dist_traveled) {
        this.shape_dist_traveled = shape_dist_traveled;
    }

    public void setTimepoint(String timepoint) {
        this.timepoint = timepoint;
    }

    // ============================================================
    //                     LETTURA CSV (InputStream)
    // ============================================================

    /**
     * Legge il file GTFS <b>stop_times.txt</b> da un InputStream.
     * <p>
     * Ogni riga viene convertita in un oggetto {@link StopTimes}.
     *
     * @param inputStream stream del file stop_times.txt
     * @return lista di StopTimes
     */
    public static List<StopTimes> readFromCSVFromStream(InputStream inputStream) {
        List<StopTimes> stopTimesList = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String[] nextLine;
            reader.readNext(); // salta l'intestazione

            while ((nextLine = reader.readNext()) != null) {
                StopTimes stop = new StopTimes();
                stop.setTrip_id(nextLine[0]);
                stop.setArrival_time(nextLine[1]);
                stop.setDeparture_time(nextLine[2]);
                stop.setStop_id(nextLine[3]);
                stop.setStop_sequence(nextLine[4]);
                stop.setStop_headsign(nextLine[5]);
                stop.setPickup_type(nextLine[6]);
                stop.setDrop_off_type(nextLine[7]);
                stop.setShape_dist_traveled(nextLine[8]);
                stop.setTimepoint(nextLine[9]);

                stopTimesList.add(stop);
            }
        } catch (IOException | CsvValidationException e) {
            throw new RuntimeException("Errore lettura stop_times.txt", e);
        }

        return stopTimesList;
    }

    // ============================================================
    //                     METODI DI UTILITÀ
    // ============================================================

    /**
     * Restituisce tutti gli StopTimes associati a una fermata specifica.
     *
     * @param stop_TimesList lista completa degli stop_times
     * @param id stop_id della fermata
     * @return lista filtrata di StopTimes
     */
    public static List<StopTimes> getStopTimesByStopId(List<StopTimes> stop_TimesList, String id) {
        return stop_TimesList.stream()
                .filter(t -> t.getStopId().equals(id))
                .collect(Collectors.toList());
    }

    // ============================================================
    //                         GETTER
    // ============================================================

    /** Restituisce lo stop_id. */
    public String getStopId() {return this.stop_id;}

    /** Restituisce il trip_id. */
    public String getTrip_id() {return this.trip_id;}

    /** Restituisce l'orario di arrivo. */
    public String getArrival_time() {return this.arrival_time;}

    /** Restituisce la sequenza della fermata come stringa. */
    public String getStopSequence() {return this.stop_sequence;}

    /**
     * Restituisce la sequenza della fermata come intero.
     * <p>
     * Gestisce casi anomali:
     * <ul>
     *     <li>Valori null → MAX_VALUE</li>
     *     <li>Valori non numerici → estrae solo le cifre</li>
     *     <li>Valori non convertibili → MAX_VALUE</li>
     * </ul>
     *
     * @return sequenza come intero
     */
    public int getStopSequenceAsInt() {
        if (this.stop_sequence == null) return Integer.MAX_VALUE;
        try {
            return Integer.parseInt(this.stop_sequence.trim());
        } catch (NumberFormatException e) {
            String digits = this.stop_sequence.replaceAll("\\D+", "");
            if (digits.isEmpty()) return Integer.MAX_VALUE;
            try {
                return Integer.parseInt(digits);
            } catch (NumberFormatException ex) {
                return Integer.MAX_VALUE;
            }
        }
    }
}
