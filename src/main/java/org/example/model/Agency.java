package org.example.model;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;

import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Modello che rappresenta un'agenzia GTFS (es. azienda di trasporto).
 * <p>
 * Contiene i campi standard definiti nella specifica GTFS:
 * <ul>
 *     <li>agency_id</li>
 *     <li>agency_name</li>
 *     <li>agency_url</li>
 *     <li>agency_timezone</li>
 *     <li>agency_lang</li>
 *     <li>agency_phone</li>
 *     <li>agency_fare_url</li>
 * </ul>
 * Include inoltre un metodo statico per leggere i dati da un file CSV GTFS.
 */
public class Agency {

    private String agency_id;
    private String agency_name;
    private String agency_url;
    private String agency_timezone;
    private String agency_lang;
    private String agency_phone;
    private String agency_fare_url;

    /** Costruttore vuoto richiesto per la creazione dinamica degli oggetti. */
    public Agency() {}

    /** Imposta l'ID dell'agenzia. */
    public void setAgency_id(String agency_id) {
        this.agency_id = agency_id;
    }

    /** Imposta il nome dell'agenzia. */
    public void setAgency_name(String agency_name) {
        this.agency_name = agency_name;
    }

    /** Imposta l'URL dell'agenzia. */
    public void setAgency_url(String agency_url) {
        this.agency_url = agency_url;
    }

    /** Imposta il fuso orario dell'agenzia. */
    public void setAgency_timezone(String agency_timezone) {
        this.agency_timezone = agency_timezone;
    }

    /** Imposta la lingua dell'agenzia. */
    public void setAgency_lang(String agency_lang) {
        this.agency_lang = agency_lang;
    }

    /** Imposta il numero di telefono dell'agenzia. */
    public void setAgency_phone(String agency_phone) {
        this.agency_phone = agency_phone;
    }

    /** Imposta l'URL delle tariffe dell'agenzia. */
    public void setAgency_fare_url(String agency_fare_url) {
        this.agency_fare_url = agency_fare_url;
    }

    /**
     * Legge un file CSV GTFS "agency.txt" e costruisce una lista di oggetti {@link Agency}.
     * <p>
     * Il metodo:
     * <ul>
     *     <li>Salta la riga di intestazione</li>
     *     <li>Legge ogni riga successiva</li>
     *     <li>Popola un oggetto Agency con i campi corrispondenti</li>
     *     <li>Aggiunge l'oggetto alla lista risultante</li>
     * </ul>
     *
     * @param filePath percorso del file CSV GTFS (agency.txt)
     * @return lista di oggetti Agency letti dal file
     */
    public static List<Agency> readFromCSV(String filePath) {
        List<Agency> agencyList = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
            String[] nextLine;
            reader.readNext(); // salta l'intestazione

            while ((nextLine = reader.readNext()) != null) {
                Agency agency = new Agency();
                agency.setAgency_id(nextLine[0]);
                agency.setAgency_name(nextLine[1]);
                agency.setAgency_url(nextLine[2]);
                agency.setAgency_timezone(nextLine[3]);
                agency.setAgency_lang(nextLine[4]);
                agency.setAgency_phone(nextLine[5]);
                agency.setAgency_url(nextLine[6]); // ⚠️ Probabile bug: dovrebbe essere setAgency_fare_url()

                agencyList.add(agency);
            }

        } catch (IOException e) {
            e.printStackTrace();
        } catch (CsvValidationException e) {
            throw new RuntimeException(e);
        }

        return agencyList;
    }
}
