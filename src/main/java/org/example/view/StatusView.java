package org.example.view;

import org.example.controller.StatusController;
import javax.swing.*;
import java.awt.*;

/**
 * Piccolo widget grafico che mostra lo stato della connessione
 * (online/offline) tramite un’icona aggiornata automaticamente.
 * <p>
 * Funzionalità principali:
 * <ul>
 *     <li>Mostra un’icona fornita da {@link StatusController#getStatusIcon()}</li>
 *     <li>Aggiorna lo stato ogni secondo tramite un timer interno</li>
 *     <li>È pensato per essere usato come overlay nella HomeView</li>
 * </ul>
 */
public class StatusView extends JPanel {

    /** Icona centrale che rappresenta lo stato corrente */
    private JLabel statusIcon;

    /** Controller che fornisce icona e stato */
    private StatusController controller;

    /** Timer che aggiorna l’icona ogni 1 secondo */
    private Timer statusTimer;

    /**
     * Costruisce la vista stato e avvia il refresh automatico.
     *
     * @param controller controller che fornisce lo stato della connessione
     */
    public StatusView(StatusController controller) {
        this.controller = controller;
        initComponents();     // Layout + icona
        startStatusUpdates(); // Avvia refresh periodico
        updateStatus();       // Primo update immediato
    }

    /**
     * Inizializza layout, dimensioni e icona centrale.
     */
    private void initComponents() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(48, 48));  // Dimensione fissa 48x48

        setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        setBackground(new Color(0, 0, 0, 0));    // Trasparente
        setOpaque(false);

        statusIcon = new JLabel();
        statusIcon.setPreferredSize(new Dimension(40, 40));
        statusIcon.setHorizontalAlignment(SwingConstants.CENTER);
        statusIcon.setVerticalAlignment(SwingConstants.CENTER);

        add(statusIcon, BorderLayout.CENTER);
    }

    /**
     * Aggiorna l’icona mostrata, leggendo lo stato dal controller.
     * <p>
     * Viene chiamato automaticamente dal timer interno.
     */
    public void updateStatus() {
        statusIcon.setIcon(controller.getStatusIcon());
        repaint();
    }

    /**
     * Avvia un timer che richiama {@link #updateStatus()} ogni secondo.
     */
    private void startStatusUpdates() {
        statusTimer = new Timer(1000, e -> updateStatus());
        statusTimer.start();
    }
}
