package org.example.controller;

import java.awt.*;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class StatusController {

    /** Icona mostrata quando la connessione è attiva */
    private static final ImageIcon ONLINE_ICON;

    /** Icona mostrata quando la connessione è assente */
    private static final ImageIcon OFFLINE_ICON;

    /**
     * Blocco statico che carica le icone di stato all'avvio della classe.
     * Tenta prima dal classpath, poi da un percorso assoluto locale.
     */
    static {
        ONLINE_ICON = loadIcon("/icon/connectedIcon.png");
        OFFLINE_ICON = loadIcon("/icon/disconnectedIcon.png");

        System.out.println("DEBUG - ONLINE_ICON: " + (ONLINE_ICON != null ? "✓ OK" : "✗ NULL"));
        System.out.println("DEBUG - OFFLINE_ICON: " + (OFFLINE_ICON != null ? "✓ OK" : "✗ NULL"));
    }

    /**
     * Carica un'icona da risorse interne o da filesystem come fallback.
     *
     * @param resourcePath percorso relativo dell'icona nelle risorse
     * @return l'icona caricata, ridimensionata, oppure un'icona di fallback
     */
    private static ImageIcon loadIcon(String resourcePath) {
        // PRIMA prova con classpath resources
        URL resourceUrl = StatusController.class.getResource(resourcePath);
        if (resourceUrl != null) {
            System.out.println("✓ Caricato da resources: " + resourcePath);
            ImageIcon icon = new ImageIcon(resourceUrl);
            return resizeIcon(icon, 40, 40);
        }

        // FALLBACK: path assoluto filesystem
        String absolutePath = "/Users/andreacatalano/IdeaProjects/Damose_Catalano/src/resources/icon/" +
                (resourcePath.equals("/icon/connectedIcon.png") ? "connectedIcon.png" : "disconnectedIcon.png");
        File file = new File(absolutePath);
        if (file.exists()) {
            System.out.println("✓ Caricato da filesystem: " + absolutePath);
            ImageIcon icon = new ImageIcon(absolutePath);
            return resizeIcon(icon, 40, 40);
        }

        System.err.println("❌ Icona non trovata né in resources né filesystem: " + resourcePath);
        return createFallbackIcon();
    }

    /**
     * Ridimensiona un'icona alle dimensioni specificate.
     *
     * @param icon icona originale
     * @param width larghezza desiderata
     * @param height altezza desiderata
     * @return icona ridimensionata
     */
    private static ImageIcon resizeIcon(ImageIcon icon, int width, int height) {
        Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    /**
     * Crea un'icona di fallback (un semplice cerchio grigio) nel caso in cui
     * non sia possibile caricare le icone reali.
     *
     * @return icona generata dinamicamente
     */
    private static ImageIcon createFallbackIcon() {
        BufferedImage img = new BufferedImage(20, 20, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.GRAY);
        g.fillOval(2, 2, 16, 16);
        g.dispose();
        return new ImageIcon(img);
    }

    /**
     * Verifica se il dispositivo è online tentando una connessione HTTP
     * a un sito affidabile (Google).
     *
     * @return true se la connessione è attiva, false altrimenti
     */
    public boolean isOnline() {
        try {
            URL url = new URL("https://www.google.com");
            HttpURLConnection urlc = (HttpURLConnection) url.openConnection();
            urlc.setRequestMethod("HEAD");
            urlc.setConnectTimeout(1500);
            urlc.setReadTimeout(1500);
            int responseCode = urlc.getResponseCode();
            return (200 <= responseCode && responseCode <= 399);
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Restituisce il testo dello stato corrente ("Online" o "Offline").
     *
     * @return stringa rappresentante lo stato
     */
    public String getStatusText() {
        return isOnline() ? "Online" : "Offline";
    }

    /**
     * Restituisce il colore associato allo stato corrente.
     * Blu = online, Rosso = offline.
     *
     * @return colore dello stato
     */
    public Color getStatusColor() {
        return isOnline() ? Color.BLUE : Color.RED;
    }

    /**
     * Restituisce l'icona associata allo stato corrente.
     *
     * @return icona online/offline
     */
    public ImageIcon getStatusIcon() {
        return isOnline() ? ONLINE_ICON : OFFLINE_ICON;
    }

    /**
     * Crea e restituisce una JLabel che mostra:
     * <ul>
     *     <li>Testo dello stato</li>
     *     <li>Icona dello stato</li>
     *     <li>Colore dello stato</li>
     * </ul>
     * La label si aggiorna automaticamente ogni secondo.
     *
     * @return JLabel dinamica con stato connessione
     */
    public JLabel getStatusLabel() {
        JLabel label = new JLabel(getStatusText());
        label.setIcon(getStatusIcon());
        label.setForeground(getStatusColor());
        label.setFont(label.getFont().deriveFont(12f));

        Timer timer = new Timer(1000, e -> {
            boolean nowOnline = isOnline();
            label.setText(nowOnline ? "Online" : "Offline");
            label.setIcon(nowOnline ? ONLINE_ICON : OFFLINE_ICON);
            label.setForeground(nowOnline ? Color.BLUE : Color.RED);
        });
        timer.start();
        return label;
    }
}
