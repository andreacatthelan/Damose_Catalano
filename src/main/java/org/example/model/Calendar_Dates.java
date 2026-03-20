package org.example.model;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;

import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Modello che rappresenta una riga del file GTFS <b>calendar_dates.txt</b>.
 * <p>
 * Questo file definisce eccezioni al calendario di servizio standard,
 * come aggiunte o rimozioni di corse in date specifiche.
 *
 * Campi GTFS:
 * <ul>
 *     <li><b>service_id</b> — ID del servizio a cui si applica l'eccezione</li>
 *     <li><b>date</b> — data dell'eccezione nel formato YYYYMMDD</li>
 *     <li><b>exception_type</b> — tipo di eccezione (1 = aggiunta, 2 = rimozione)</li>
 * </ul>
 */
public class Calendar_Dates {

    /** ID del servizio GTFS */
    private String service_id;

    /** Data dell’eccezione (formato YYYYMMDD) */
    private String date;

    /** Tipo di eccezione (1 = aggiunta, 2 = rimozione) */
    private String exception_type;

    /** Costruttore vuoto richiesto per la creazione dinamica degli oggetti. */
    public Calendar_Dates() {}

    /** Imposta l'ID del servizio. */
    public void setService_id(String service_id) {
        this.service_id = service_id;
    }

    /** Imposta la data dell'eccezione. */
    public void setDate(String date) {
        this.date = date;
    }

    /** Imposta il tipo di eccezione (1 = aggiunta, 2 = rimozione). */
    public void setException_type(String exception_type) {
        this.exception_type = exception_type;
    }

    /**
     * Legge un file CSV GTFS <b>calendar_dates.txt</b> e costruisce una lista di oggetti {@link Calendar_Dates}.
     * <p>
     * Il metodo:
     * <ul>
     *     <li>Salta la riga di intestazione</li>
     *     <li>Legge ogni riga successiva</li>
     *     <li>Popola un oggetto Calendar_Dates con i campi corrispondenti</li>
     *     <li>Aggiunge l'oggetto alla lista risultante</li>
     * </ul>
     *
     * @param filePath percorso del file CSV GTFS (calendar_dates.txt)
     * @return lista di oggetti Calendar_Dates letti dal file
     */
    public static List<Calendar_Dates> readFromCSV(String filePath) {
        List<Calendar_Dates> calendar_datesList = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
            String[] nextLine;
            reader.readNext(); // salta l'intestazione

            while ((nextLine = reader.readNext()) != null) {
                Calendar_Dates calendar_dates = new Calendar_Dates();
                calendar_dates.setService_id(nextLine[0]);
                calendar_dates.setDate(nextLine[1]);
                calendar_dates.setException_type(nextLine[2]);

                calendar_datesList.add(calendar_dates);
            }

        } catch (IOException e) {
            e.printStackTrace();
        } catch (CsvValidationException e) {
            throw new RuntimeException(e);
        }

        return calendar_datesList;
    }
}
