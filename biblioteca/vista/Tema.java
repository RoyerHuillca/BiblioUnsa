package biblioteca.vista;

import javax.swing.*;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.plaf.metal.OceanTheme;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.Arrays;

/**
 * Tema visual de BiblioUnsa (rojo UNSA y dorado), el mismo de la pestaña Inicio.
 * Los textos con formato (cabeceras y estados) usan HTML dentro de JLabel.
 */
final class Tema {
    static final Color ROJO = new Color(0x8C1C24), ROJO_OSCURO = new Color(0x5E1218), DORADO = new Color(0xC9A227);
    static final Color CREMA = new Color(0xFA, 0xF7, 0xF2), FILA_PAR = new Color(0xF3, 0xEC, 0xE1), SELECCION = new Color(0xF1, 0xD3, 0xD5);
    static final String VERDE = "#2e7d32", ROJO_TXT = "#b3261e";

    private Tema() { }

    /** Debe llamarse antes de crear cualquier ventana. */
    static void aplicar() {
        try {
            MetalLookAndFeel.setCurrentTheme(new OceanTheme() {
                @Override protected ColorUIResource getPrimary1() { return new ColorUIResource(ROJO_OSCURO); }
                @Override protected ColorUIResource getPrimary2() { return new ColorUIResource(0xD9A8AB); }
                @Override protected ColorUIResource getPrimary3() { return new ColorUIResource(0xEBCFD0); }
                @Override protected ColorUIResource getSecondary1() { return new ColorUIResource(0x9A8F86); }
                @Override protected ColorUIResource getSecondary2() { return new ColorUIResource(0xDCD2C4); }
                @Override protected ColorUIResource getSecondary3() { return new ColorUIResource(CREMA); }
            });
            UIManager.setLookAndFeel(new MetalLookAndFeel());
            ColorUIResource claro = new ColorUIResource(0xFFFFFF), medio = new ColorUIResource(0xF1E7DA), oscuro = new ColorUIResource(0xDCCDBB);
            for (String k : new String[]{"Button.gradient", "ToggleButton.gradient", "CheckBox.gradient", "ComboBox.gradient"})
                UIManager.put(k, Arrays.asList(0.3f, 0f, claro, medio, oscuro));
            UIManager.put("TabbedPane.selected", new ColorUIResource(ROJO));
            UIManager.put("TabbedPane.selectedForeground", new ColorUIResource(Color.WHITE));
            UIManager.put("TabbedPane.contentAreaColor", new ColorUIResource(ROJO));
            UIManager.put("TabbedPane.tabAreaBackground", new ColorUIResource(CREMA));
            UIManager.put("TabbedPane.font", new Font("SansSerif", Font.BOLD, 13));
        } catch (Exception ignorada) {
            // se usa el aspecto por defecto
        }
    }

    /** Cabecera roja con el título de la pestaña (HTML dentro de un JLabel). */
    static JComponent cabecera(String titulo, String detalle) {
        JLabel l = new JLabel("<html><font size='5' color='white'><b>" + PanelInicio.esc(titulo) + "</b></font><br>"
                + "<font size='3' color='#f3e3dc'>" + PanelInicio.esc(detalle) + "</font></html>");
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(ROJO);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, DORADO), BorderFactory.createEmptyBorder(8, 14, 8, 14)));
        p.add(l, BorderLayout.CENTER);
        return p;
    }

    /** Encabezado rojo, filas alternadas y estados con color. */
    static void estilizar(JTable t) {
        t.setRowHeight(28);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(SELECCION);
        t.setSelectionForeground(Color.BLACK);
        t.setDefaultRenderer(Object.class, new Celdas());
        t.setDefaultRenderer(Integer.class, new Celdas());
        t.setDefaultRenderer(Long.class, new Celdas());
        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(h.getPreferredSize().width, 30));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(tb, v, false, false, r, c);
                setBackground(ROJO_OSCURO);
                setForeground(Color.WHITE);
                setFont(getFont().deriveFont(Font.BOLD));
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        });
    }

    /** Pinta las filas alternadas y los estados con un punto de color (HTML). */
    private static class Celdas extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foco, int fila, int col) {
            String texto = v == null ? "" : String.valueOf(v);
            super.getTableCellRendererComponent(tb, v, sel, false, fila, col);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            if (!sel) setBackground(fila % 2 == 0 ? Color.WHITE : FILA_PAR);
            String color = colorDe(texto);
            if (color != null) setText("<html><font color='" + color + "'>&#9679;</font> <b>" + PanelInicio.esc(texto) + "</b></html>");
            return this;
        }

        private static String colorDe(String t) {
            switch (t) {
                case "Disponible": case "ACTIVO": case "DEVUELTO": case "PENDIENTE": return t.equals("PENDIENTE") ? "#b8860b" : VERDE;
                case "Prestado": case "VENCIDO": return ROJO_TXT;
                default:
                    if (t.startsWith("S/ ") && !t.startsWith("S/ 0.00")) return ROJO_TXT;
                    return null;
            }
        }
    }
}
