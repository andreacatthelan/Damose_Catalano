package org.example.utilities;

import com.google.transit.realtime.GtfsRealtime.FeedMessage;

import java.io.IOException;

/**
 * Parser per feed GTFS-realtime basato sulle librerie ufficiali Google.
 * <p>
 * Nota importante:
 * <br>
 * TripUpdate e VehiclePositions condividono esattamente lo stesso formato
 * protobuf GTFS-realtime. Entrambi sono contenuti in un unico oggetto
 * {@link FeedMessage}. Per questo motivo, i metodi {@code parseTripFeed()}
 * e {@code parseVehicleFeed()} eseguono lo stesso parsing e differiscono
 * solo per chiarezza semantica.
 */
public class RealTimeParser {

    /** Costruttore vuoto. */
    public RealTimeParser() {}

    /**
     * Parsa un feed GTFS-realtime TripUpdate.
     * <p>
     * Poiché TripUpdate e VehiclePositions condividono lo stesso formato,
     * questo metodo è equivalente a {@link #parseVehicleFeed(byte[])}.
     *
     * @param data array di byte protobuf scaricato dal feed
     * @return oggetto {@link FeedMessage} decodificato
     * @throws IOException se il parsing fallisce
     */
    public FeedMessage parseTripFeed(byte[] data) throws IOException {
        return FeedMessage.parseFrom(data);
    }

    /**
     * Parsa un feed GTFS-realtime VehiclePositions.
     * <p>
     * Identico a {@link #parseTripFeed(byte[])}: entrambi i feed sono
     * rappresentati da un unico {@link FeedMessage}.
     *
     * @param data array di byte protobuf scaricato dal feed
     * @return oggetto {@link FeedMessage} decodificato
     * @throws IOException se il parsing fallisce
     */
    public FeedMessage parseVehicleFeed(byte[] data) throws IOException {
        return FeedMessage.parseFrom(data);
    }
}
