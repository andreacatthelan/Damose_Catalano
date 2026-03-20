package org.example.view;

import javax.swing.*;
import java.awt.*;

/**
 * Piccola legenda grafica mostrata come overlay sulla mappa.
 * <p>
 * La legenda utilizza:
 * <ul>
 *     <li>Layout verticale con 5 voci (BUS, TRAM, Metro A/B/C)</li>
 *     <li>Colori coerenti con la codifica ATAC</li>
 *     <li>Card semitrasparente arrotondata per integrarsi con la mappa</li>
 * </ul>
 *
 * La vista è completamente stateless e viene aggiornata solo tramite repaint.
 */
public class MapKeyView extends JPanel {

    /**
     * Costruisce la legenda con layout verticale e colori predefiniti.
     */
    public MapKeyView() {
        setOpaque(false); // Trasparente per overlay mappa

        // Layout verticale per legenda
        setLayout(new GridLayout(5, 1, 4, 4));
        setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        setPreferredSize(new Dimension(160, 110));

        // Entries colorate per tipi trasporto
        add(createEntry("BUS",   new Color(255, 105, 180)));
        add(createEntry("TRAM",  new Color(135, 93, 1)));
        add(createEntry("Metro A", new Color(230, 120, 0)));   // Arancione
        add(createEntry("Metro B/B1", new Color(0, 150, 200))); // Blu
        add(createEntry("Metro C", new Color(0, 150, 0)));      // Verde
    }

    /**
     * Crea una singola riga della legenda composta da:
     * <ul>
     *     <li>Quadratino colorato</li>
     *     <li>Etichetta testuale</li>
     * </ul>
     *
     * @param text nome della categoria (es. "BUS")
     * @param color colore associato
     * @return componente JPanel pronto per essere aggiunto alla legenda
     */
    private JComponent createEntry(String text, Color color) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        row.setOpaque(false);

        // Quadratino colore
        JPanel colorBox = new JPanel();
        colorBox.setPreferredSize(new Dimension(12, 12));
        colorBox.setBackground(color);
        colorBox.setOpaque(true);

        // Testo bold
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 11f));

        row.add(colorBox);
        row.add(label);
        return row;
    }

    /**
     * Disegna la card semitrasparente arrotondata che fa da sfondo alla legenda.
     *
     * @param g contesto grafico Swing
     */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int arc = 16;
        int x = 0, y = 0;
        int w = getWidth() - 1;
        int h = getHeight() - 1;

        // Sfondo card bianco semitrasparente
        g2.setColor(new Color(255, 255, 255, 180));
        g2.fillRoundRect(x, y, w, h, arc, arc);

        // Bordo sottile chiaro
        g2.setStroke(new BasicStroke(1f));
        g2.setColor(new Color(255, 255, 255, 50));
        g2.drawRoundRect(x, y, w, h, arc, arc);

        g2.dispose();
        super.paintComponent(g);
    }
}
