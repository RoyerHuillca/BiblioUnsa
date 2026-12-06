package biblioteca.vista;

import biblioteca.modelo.*;
import biblioteca.servicio.Biblioteca;
import biblioteca.servicio.Reporte;

import javax.swing.*;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.StyleSheet;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pestaña de inicio: un resumen de la biblioteca dibujado con HTML y CSS.
 * Swing entiende HTML 3.2 y una parte de CSS 1 (colores, fuentes, márgenes y rellenos),
 * por eso el diseño se hace con tablas y no con flexbox ni bordes redondeados.
 */
public class PanelInicio extends JPanel implements Actualizable {
    static final String ROJO = "#8c1c24", ROJO_OSCURO = "#5e1218", DORADO = "#c9a227";

    final Sesion sesion;
    final JEditorPane vista = new JEditorPane();

    public PanelInicio(Sesion sesion) {
        super(new BorderLayout());
        this.sesion = sesion;

        HTMLEditorKit kit = new HTMLEditorKit();
        StyleSheet css = new StyleSheet();           // hoja propia: no modifica las demás vistas HTML
        css.addStyleSheet(kit.getStyleSheet());
        for (String regla : REGLAS_CSS) css.addRule(regla);
        kit.setStyleSheet(css);

        vista.setEditorKit(kit);
        vista.setEditable(false);
        vista.setBackground(new Color(0xFA, 0xF7, 0xF2));
        add(new JScrollPane(vista), BorderLayout.CENTER);
        actualizar();
    }

    /** Hoja de estilos (el CSS que entiende Swing). */
    static final String[] REGLAS_CSS = {
        "body { font-family: Segoe UI, SansSerif; font-size: 13pt; color: #26211f; margin: 0; }",
        "td.banner { background-color: " + ROJO + "; color: #ffffff; padding: 22px; }",
        "td.banner h1 { font-size: 26pt; color: #ffffff; margin: 0; }",
        "td.banner p { color: #f3e3dc; margin: 4px 0 0 0; }",
        "td.tarjeta { background-color: #ffffff; padding: 12px; text-align: center; }",
        "td.tarjeta-alerta { background-color: #fdecea; padding: 12px; text-align: center; }",
        ".num { font-size: 24pt; font-weight: bold; color: " + ROJO + "; }",
        ".etq { font-size: 10pt; color: #6d6560; }",
        "h2 { font-size: 15pt; color: " + ROJO_OSCURO + "; margin: 18px 0 6px 0; }",
        "th { background-color: " + ROJO_OSCURO + "; color: #ffffff; padding: 6px; text-align: left; }",
        "td.c { background-color: #ffffff; padding: 6px; }",
        "td.c2 { background-color: #f3ece1; padding: 6px; }",
        ".ok { color: #2e7d32; font-weight: bold; }",
        ".mal { color: #b3261e; font-weight: bold; }",
        ".nota { color: #6d6560; font-size: 10pt; }",
    };

    @Override
    public void actualizar() {
        vista.setText(construirHtml());
        vista.setCaretPosition(0);
    }

    /** Arma el HTML con los datos actuales (separado para poder probarlo sin ventana). */
    String construirHtml() {
        Biblioteca b = sesion.biblioteca;
        Reporte reporte = new Reporte(b);

        int disponibles = 0;
        for (Material m : b.getMateriales()) if (m.isDisponible()) disponibles++;
        int activos = 0;
        for (Prestamo p : b.getPrestamos()) if (!p.estaDevuelto()) activos++;
        List<Prestamo> vencidos = reporte.prestamosVencidos();
        double deudaTotal = 0;
        for (Usuario u : b.getUsuarios()) deudaTotal += b.deudaDe(u);

        StringBuilder h = new StringBuilder("<html><body>");

        h.append("<table width='100%' cellspacing='0' cellpadding='0'><tr><td class='banner'>")
         .append("<h1>").append(esc(b.getNombre())).append("</h1>")
         .append("<p>Resumen al ").append(Util.fecha(b.hoy())).append("</p></td></tr></table>");

        h.append("<table width='100%' cellspacing='8' cellpadding='0'><tr>")
         .append(tarjeta(String.valueOf(b.getMateriales().size()), "Materiales", false))
         .append(tarjeta(String.valueOf(disponibles), "Disponibles", false))
         .append(tarjeta(String.valueOf(b.getUsuarios().size()), "Usuarios", false))
         .append(tarjeta(String.valueOf(activos), "Préstamos activos", false))
         .append(tarjeta(String.valueOf(vencidos.size()), "Vencidos", !vencidos.isEmpty()))
         .append(tarjeta(Util.soles(deudaTotal), "Deuda total", deudaTotal > 0))
         .append("</tr></table>");

        h.append("<h2>Materiales más prestados</h2>");
        List<Material> top = reporte.librosMasPrestados();
        if (top.isEmpty()) h.append("<p class='nota'>Todavía no hay préstamos.</p>");
        else {
            h.append("<table width='100%' cellspacing='1' cellpadding='0'><tr><th>#</th><th>Código</th><th>Título</th><th>Tipo</th><th>Veces</th></tr>");
            for (int i = 0; i < Math.min(5, top.size()); i++) {
                Material m = top.get(i);
                String c = i % 2 == 0 ? "c" : "c2";
                h.append("<tr>").append(celda(c, String.valueOf(i + 1))).append(celda(c, esc(m.getCodigo())))
                 .append(celda(c, esc(m.getTitulo()))).append(celda(c, esc(m.obtenerTipo())))
                 .append(celda(c, String.valueOf(reporte.cantidadPrestamos(m)))).append("</tr>");
            }
            h.append("</table>");
        }

        h.append("<h2>Alertas</h2>");
        if (vencidos.isEmpty()) h.append("<p class='ok'>No hay préstamos vencidos.</p>");
        else {
            h.append("<table width='100%' cellspacing='1' cellpadding='0'><tr><th>Usuario</th><th>Material</th><th>Vencía el</th></tr>");
            for (Prestamo p : vencidos)
                h.append("<tr>").append(celda("c", esc(p.getUsuario().getNombre()))).append(celda("c", esc(p.getMaterial().getTitulo())))
                 .append(celda("c", "<span class='mal'>" + Util.fecha(p.getFechaVencimiento()) + "</span>")).append("</tr>");
            h.append("</table>");
        }
        List<Usuario> deudores = reporte.usuariosConDeuda();
        if (deudores.isEmpty()) h.append("<p class='ok'>Ningún usuario tiene deuda.</p>");
        else {
            h.append("<br><table width='100%' cellspacing='1' cellpadding='0'><tr><th>Usuario con deuda</th><th>Tipo</th><th>Deuda</th></tr>");
            for (Usuario u : deudores)
                h.append("<tr>").append(celda("c", esc(u.getNombre()))).append(celda("c", esc(u.obtenerTipo())))
                 .append(celda("c", "<span class='mal'>" + Util.soles(b.deudaDe(u)) + "</span>")).append("</tr>");
            h.append("</table>");
        }

        Map<String, Usuario> porTipo = new LinkedHashMap<>();
        for (Usuario u : b.getUsuarios()) porTipo.putIfAbsent(u.obtenerTipo(), u);
        if (!porTipo.isEmpty()) {
            h.append("<h2>Reglas de préstamo</h2>")
             .append("<table width='100%' cellspacing='1' cellpadding='0'><tr><th>Usuario</th><th>Plazo</th><th>Límite</th></tr>");
            int i = 0;
            for (Usuario u : porTipo.values()) {
                String c = i++ % 2 == 0 ? "c" : "c2";
                h.append("<tr>").append(celda(c, esc(u.obtenerTipo()))).append(celda(c, u.obtenerPlazoPrestamo() + " días"))
                 .append(celda(c, String.valueOf(u.obtenerLimitePrestamos()))).append("</tr>");
            }
            h.append("</table><p class='nota'>Multa por retraso: ").append(Util.soles(Multa.TARIFA_POR_DIA))
             .append(" por día. Con multas pendientes no se pueden pedir nuevos préstamos.</p>");
        }

        return h.append("</body></html>").toString();
    }

    private static String tarjeta(String numero, String etiqueta, boolean alerta) {
        return "<td class='" + (alerta ? "tarjeta-alerta" : "tarjeta") + "' width='16%'><span class='num'>"
                + numero + "</span><br><span class='etq'>" + etiqueta + "</span></td>";
    }

    private static String celda(String clase, String contenido) {
        return "<td class='" + clase + "'>" + contenido + "</td>";
    }

    /** Evita que un título con &lt; o &amp; rompa el HTML. */
    static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
