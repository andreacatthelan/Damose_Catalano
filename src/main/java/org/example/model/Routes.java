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

/**
 * Modello che rappresenta una riga del file GTFS <b>routes.txt</b>.
 * <p>
 * Contiene informazioni sulle linee di trasporto:
 * <ul>
 *     <li>ID della linea</li>
 *     <li>Nome breve (es. "73")</li>
 *     <li>Nome lungo</li>
 *     <li>Tipo di mezzo (tram, bus, metro, ecc.)</li>
 *     <li>Colori e URL</li>
 * </ul>
 *
 * Include inoltre una logica avanzata per distinguere le linee della metropolitana
 * (MEA, MEB, MEB1, MEC) basandosi sul campo <code>route_short_name</code>.
 */
public class Routes {

    private String route_id;
    private String agency_id;
    private String route_short_name;
    private String route_long_name;

    /** Codice numerico GTFS del tipo di mezzo (tram, bus, metro, ecc.) */
    private Integer route_type;

    /** Enum derivato dal codice GTFS + logica personalizzata per la metro */
    private RouteType routeType;

    private String route_url;
    private String route_color;
    private String route_text_color;

    /** Costruttore vuoto richiesto per la creazione dinamica degli oggetti. */
    public Routes() {}

    // ============================================================
    //                         SETTER
    // ============================================================

    public void setRoute_id(String route_id) {
        this.route_id = route_id;
    }

    public void setAgency_id(String agency_id) {
        this.agency_id = agency_id;
    }

    public void setRoute_short_name(String route_short_name) {
        this.route_short_name = route_short_name;
        // Il mapping verso RouteType avviene in setRoute_type()
    }

    public void setRoute_long_name(String route_long_name) {
        this.route_long_name = route_long_name;
    }

    /**
     * Imposta il tipo di mezzo leggendo il codice GTFS e applicando
     * una logica personalizzata per distinguere le linee della metropolitana.
     *
     * <p>Mapping speciale:
     * <ul>
     *     <li>MEA → Metro A</li>
     *     <li>MEB → Metro B</li>
     *     <li>MEB1 → Metro B1</li>
     *     <li>MEC → Metro C</li>
     * </ul>
     *
     * Se il codice non è 1 (metro), viene usata la mappatura standard GTFS.
     *
     * @param routeTypeCode codice numerico GTFS
     */
    public void setRoute_type(Integer routeTypeCode) {
        this.route_type = routeTypeCode;

        if (routeTypeCode == null) {
            this.routeType = RouteType.UNKNOWN;
            return;
        }

        // Caso speciale: Metro (GTFS = 1)
        if (routeTypeCode == 1) {
            if ("MEA".equalsIgnoreCase(route_short_name)) {
                this.routeType = RouteType.MEA;
            } else if ("MEB".equalsIgnoreCase(route_short_name)) {
                this.routeType = RouteType.MEB;
            } else if ("MEB1".equalsIgnoreCase(route_short_name)) {
                this.routeType = RouteType.MEB1;
            } else if ("MEC".equalsIgnoreCase(route_short_name)) {
                this.routeType = RouteType.MEC;
            } else {
                this.routeType = RouteType.METRO;
            }
        } else {
            this.routeType = RouteType.fromCode(routeTypeCode);
        }
    }

    public void setRoute_url(String route_url) {
        this.route_url = route_url;
    }

    public void setRoute_color(String route_color) {
        this.route_color = route_color;
    }

    public void setRoute_text_color(String route_text_color) {
        this.route_text_color = route_text_color;
    }

    // ============================================================
    //                     LETTURA CSV (InputStream)
    // ============================================================

    /**
     * Legge il file GTFS <b>routes.txt</b> da un InputStream.
     * <p>
     * Utile quando il file è incluso nel JAR o nelle risorse del progetto.
     *
     * @param inputStream stream del file routes.txt
     * @return lista di oggetti {@link Routes}
     */
    public static List<Routes> readFromCSVFromStream(InputStream inputStream) {
        List<Routes> routesList = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String[] nextLine;
            reader.readNext(); // salta intestazione

            while ((nextLine = reader.readNext()) != null) {
                Routes routes = new Routes();
                routes.setRoute_id(nextLine[0]);
                routes.setAgency_id(nextLine[1]);
                routes.setRoute_short_name(nextLine[2]);
                routes.setRoute_long_name(nextLine[3]);

                Integer routeTypeInt = null;
                if (nextLine[4] != null && !nextLine[4].isBlank()) {
                    routeTypeInt = Integer.parseInt(nextLine[4].trim());
                }
                routes.setRoute_type(routeTypeInt);

                routes.setRoute_url(nextLine[5]);
                routes.setRoute_color(nextLine[6]);
                routes.setRoute_text_color(nextLine[7]);

                routesList.add(routes);
            }

        } catch (IOException | CsvValidationException e) {
            throw new RuntimeException("Errore lettura routes.txt", e);
        }

        return routesList;
    }

    // ============================================================
    //                         GETTER
    // ============================================================

    public String getRoute_id() {
        return route_id;
    }

    public String getAgency_id() {
        return agency_id;
    }

    public String getRoute_short_name() {
        return route_short_name;
    }

    public String getRoute_long_name() {
        return route_long_name;
    }

    public Integer getRoute_type() {
        return route_type;
    }

    public String getRoute_url() {
        return route_url;
    }

    public String getRoute_color() {
        return route_color;
    }

    public String getRoute_text_color() {
        return route_text_color;
    }

    /**
     * Restituisce il tipo di mezzo come enum {@link RouteType}.
     *
     * @return tipo di mezzo
     */
    public RouteType getRouteType() {
        return routeType;
    }

    // ============================================================
    //                           ENUM
    // ============================================================

    /**
     * Enum che rappresenta i tipi di mezzi GTFS, con estensioni personalizzate
     * per distinguere le linee della metropolitana di Roma.
     */
    public enum RouteType {
        TRAM(0, "Tram"),
        METRO(1, "Metro (generico)"),
        RAIL(2, "Ferrovia"),
        BUS(3, "Bus"),

        // Tipi personalizzati per la metro di Roma
        MEA(10, "Metro A"),
        MEB(11, "Metro B"),
        MEB1(12, "Metro B1"),
        MEC(13, "Metro C"),

        UNKNOWN(-1, "Sconosciuto");

        private final int code;
        private final String description;

        RouteType(int code, String description) {
            this.code = code;
            this.description = description;
        }

        /**
         * Converte un codice GTFS standard in un enum RouteType.
         *
         * @param code codice numerico GTFS
         * @return tipo di mezzo corrispondente, oppure UNKNOWN
         */
        public static RouteType fromCode(Integer code) {
            if (code == null) return UNKNOWN;
            for (RouteType type : values()) {
                if (type.code == code) {
                    return type;
                }
            }
            return UNKNOWN;
        }
    }
}
