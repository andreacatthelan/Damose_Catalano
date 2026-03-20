package org.example.view;

import javax.swing.*;
import java.awt.*;

/**
 * Finestra di caricamento mostrata durante l'importazione dei dati GTFS.
 * <p>
 * Caratteristiche principali:
 * <ul>
 *     <li>Dialog non modale con sfondo semitrasparente (overlay)</li>
 *     <li>Card centrale con stile moderno (azzurro chiaro + bordo grigio)</li>
 *     <li>Barra di progresso blu Material Design</li>
 *     <li>Messaggi di stato aggiornabili da thread esterni</li>
 * </ul>
 *
 * La finestra è pensata per essere mostrata durante operazioni lunghe
 * (es. parsing GTFS) senza bloccare l'interfaccia principale.
 */
public class LoadingView extends JDialog {

    /** Barra di progresso aggiornata dal controller */
    private final JProgressBar progressBar;

    /** Testo che descrive lo stato corrente del caricamento */
    private final JLabel statusLabel;

    /** Percentuale mostrata accanto alla barra */
    private final JLabel percentLabel;

    /** Dimensioni fisse della finestra */
    private static final Dimension WINDOW_SIZE = new Dimension(560, 270);

    /** Dimensioni della progress bar */
    private static final Dimension PROGRESS_SIZE = new Dimension(420, 22);

    /**
     * Costruisce la finestra di caricamento.
     *
     * @param parent finestra principale dell'applicazione
     */
    public LoadingView(Frame parent) {
        super(parent, "Caricamento dati…", false);  // Non modale

        setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        setResizable(false);
        setUndecorated(true);

        // === CARD CENTRALE ===
        JPanel card = new JPanel(new BorderLayout(20, 20));
        card.setBackground(new Color(245, 247, 250));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 215, 220)),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));

        // === TITOLO ===
        JLabel title = new JLabel("Damose ATAC");
        title.setForeground(new Color(30, 35, 45));
        title.setFont(title.getFont().deriveFont(Font.BOLD, 26f));

        // === SOTTOTITOLO ===
        JLabel subtitle = new JLabel("Caricamento dati GTFS, attendere…");
        subtitle.setForeground(new Color(90, 100, 115));
        subtitle.setFont(subtitle.getFont().deriveFont(15f));

        // === STATUS ===
        statusLabel = new JLabel("Avvio caricamento…");
        statusLabel.setForeground(new Color(120, 130, 145));
        statusLabel.setFont(statusLabel.getFont().deriveFont(13f));

        // === PROGRESS BAR ===
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(false);
        progressBar.setForeground(new Color(33, 150, 243));
        progressBar.setBackground(new Color(225, 230, 235));
        progressBar.setPreferredSize(PROGRESS_SIZE);

        // === PERCENTUALE ===
        percentLabel = new JLabel("0 %");
        percentLabel.setForeground(new Color(120, 130, 145));
        percentLabel.setFont(percentLabel.getFont().deriveFont(12f));
        percentLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // === PANNELLO TESTO ===
        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        textPanel.add(title);
        textPanel.add(Box.createVerticalStrut(8));
        textPanel.add(subtitle);
        textPanel.add(Box.createVerticalStrut(20));
        textPanel.add(statusLabel);
        textPanel.add(Box.createVerticalStrut(12));
        textPanel.add(progressBar);
        textPanel.add(Box.createVerticalStrut(4));
        textPanel.add(percentLabel);

        card.add(textPanel, BorderLayout.CENTER);

        // === OVERLAY SFONDO ===
        JPanel overlay = new JPanel(new GridBagLayout());
        overlay.setBackground(new Color(0, 0, 0, 60));
        overlay.add(card);

        setContentPane(overlay);
        pack();
        setSize(WINDOW_SIZE);
        setLocationRelativeTo(parent);
    }

    /**
     * Aggiorna la barra di progresso e il messaggio di stato.
     * <p>
     * Questo metodo è thread-safe: usa {@link SwingUtilities#invokeLater(Runnable)}
     * per aggiornare la UI dal thread EDT.
     *
     * @param value percentuale (0–100)
     * @param message messaggio di stato (può essere null)
     */
    public void setProgress(int value, String message) {
        SwingUtilities.invokeLater(() -> {
            progressBar.setValue(value);
            if (message != null) {
                statusLabel.setText(message);
            }
            percentLabel.setText(value + " %");
        });
    }
}
