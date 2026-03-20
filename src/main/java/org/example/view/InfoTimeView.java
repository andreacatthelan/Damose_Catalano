package org.example.view;

import org.example.utilities.RealTimeDelayService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

/**
 * Finestra modale che mostra le statistiche globali di puntualità
 * calcolate da {@link RealTimeDelayService}.
 * <p>
 * La vista presenta:
 * <ul>
 *     <li>Un titolo con stile Material Blue</li>
 *     <li>Una tabella moderna con righe alternate (striped rows)</li>
 *     <li>Colorazione blu per la selezione</li>
 *     <li>Header personalizzato</li>
 * </ul>
 *
 * La tabella mostra per ogni linea:
 * <ul>
 *     <li>Nome linea</li>
 *     <li>% corse puntuali</li>
 *     <li>% corse in ritardo</li>
 *     <li>Ritardo medio in minuti</li>
 * </ul>
 */
public class InfoTimeView extends JDialog {

    private JTable table;
    private DefaultTableModel model;

    /** Colore principale (Material Blue 500) */
    private static final Color PRIMARY_BLUE = new Color(33, 150, 243); // #2196F3

    /**
     * Costruttore della finestra InfoTimeView.
     *
     * @param owner finestra principale che possiede il dialog
     */
    public InfoTimeView(JFrame owner) {
        super(owner, "Qualità del servizio", true);

        // ===== Layout base =====
        setLayout(new BorderLayout());
        setMinimumSize(new Dimension(600, 350));
        setLocationRelativeTo(owner);
        getRootPane().setBorder(new EmptyBorder(15, 15, 15, 15));
        getContentPane().setBackground(new Color(245, 245, 245));

        // ===== Titolo =====
        JLabel title = new JLabel("Qualità del servizio");
        title.setFont(new Font("Inter", Font.BOLD, 20));
        title.setForeground(PRIMARY_BLUE);
        title.setBorder(new EmptyBorder(0, 0, 10, 0));
        add(title, BorderLayout.NORTH);

        // ===== Modello tabella =====
        model = new DefaultTableModel(
                new Object[]{"Linea", "% puntuali", "% in ritardo", "Ritardo medio (min)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // ===== Tabella =====
        table = new JTable(model);
        table.setFillsViewportHeight(true);
        table.setRowHeight(28);
        table.setFont(new Font("Inter", Font.PLAIN, 14));
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(230, 230, 230));

        // Header moderno con accento blu
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Inter", Font.BOLD, 14));
        header.setBackground(new Color(230, 230, 230));
        header.setForeground(PRIMARY_BLUE);
        header.setBorder(new EmptyBorder(5, 5, 5, 5));

        // Striped rows + selezione blu
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private final Color evenColor = new Color(250, 250, 250);
            private final Color oddColor = new Color(235, 235, 235);

            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus,
                    int row, int column) {

                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? evenColor : oddColor);
                    c.setForeground(Color.DARK_GRAY);
                } else {
                    c.setBackground(PRIMARY_BLUE);
                    c.setForeground(Color.WHITE);
                }

                setBorder(new EmptyBorder(3, 8, 3, 8));
                return c;
            }
        });

        // Scroll pane senza bordo
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        add(sp, BorderLayout.CENTER);
    }

    /**
     * Aggiorna la tabella con le statistiche fornite dal servizio realtime.
     *
     * @param stats lista di statistiche per linea
     */
    public void updateData(List<RealTimeDelayService.LineDelayStats> stats) {
        model.setRowCount(0);
        for (RealTimeDelayService.LineDelayStats s : stats) {
            model.addRow(new Object[]{
                    s.routeShortName,
                    String.format("%.1f", s.onTimePercent),
                    String.format("%.1f", s.latePercent),
                    String.format("%.1f", s.avgDelayMinutes)
            });
        }
    }
}
