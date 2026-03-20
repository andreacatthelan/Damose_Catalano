package org.example.model;

import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.Waypoint;

/**
 * Modello che rappresenta un waypoint (marker) sulla mappa JXMapViewer.
 * <p>
 * Ogni waypoint contiene:
 * <ul>
 *     <li><b>stopId</b> — ID della fermata associata</li>
 *     <li><b>name</b> — nome della fermata</li>
 *     <li><b>position</b> — coordinate geografiche (lat, lon)</li>
 *     <li><b>label</b> — testo mostrato nel popup o nel marker</li>
 * </ul>
 *
 * Implementa l’interfaccia {@link Waypoint} richiesta da JXMapViewer.
 */
public class WayPointModel implements Waypoint {

    /** ID della fermata associata al waypoint */
    private final String stopId;

    /** Nome della fermata */
    private final String name;

    /** Posizione geografica del waypoint */
    private final GeoPosition position;

    /** Etichetta mostrata nel marker o nel popup */
    private String label;

    /**
     * Costruttore principale.
     *
     * @param stopId ID della fermata
     * @param name nome della fermata
     * @param pos posizione geografica (latitudine/longitudine)
     */
    public WayPointModel(String stopId, String name, GeoPosition pos) {
        this.stopId = stopId;
        this.name = name;
        this.position = pos;
        this.label = name;
    }

    /**
     * Restituisce la posizione geografica del waypoint.
     *
     * @return {@link GeoPosition} del marker
     */
    @Override
    public GeoPosition getPosition() {
        return position;
    }

    /**
     * Restituisce l’etichetta associata al waypoint.
     *
     * @return testo della label
     */
    public String getLabel() {
        return label;
    }

    /**
     * Imposta una nuova etichetta per il waypoint.
     *
     * @param label testo da mostrare
     */
    public void setLabel(String label) {
        this.label = label;
    }
}
