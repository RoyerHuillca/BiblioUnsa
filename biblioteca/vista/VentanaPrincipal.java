package biblioteca.vista;

import biblioteca.servicio.Biblioteca;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

/** Ventana principal (JFrame) de BiblioUnsa con las pestañas del sistema. */
public class VentanaPrincipal extends JFrame {
    public static final String ARCHIVO_DATOS = BarraMenu.ARCHIVO_DATOS;

    private final Sesion sesion;
    private final List<Actualizable> paneles = new ArrayList<>();
    private final JTabbedPane pestanas = new JTabbedPane();
    private final JLabel estado = new JLabel(" ");

    public VentanaPrincipal(Biblioteca biblioteca) {
        super("BiblioUnsa - Sistema de gestión de biblioteca universitaria");
        sesion = new Sesion(biblioteca);
        sesion.ventana = this;
        sesion.refrescar = this::actualizarTodo;

        agregar("Inicio", new PanelInicio(sesion), null);
        agregar("Materiales", new PanelMateriales(sesion), "Catálogo de libros, tesis y revistas");
        agregar("Usuarios", new PanelUsuarios(sesion), "Estudiantes, docentes y administrativos, con su límite, plazo y deuda");
        agregar("Préstamos y reservas", new PanelPrestamos(sesion), "Registro de préstamos, devoluciones y reservas");
        agregar("Reportes", new PanelReportes(sesion), "Materiales más prestados, usuarios con deuda y préstamos vencidos");

        estado.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
        estado.setOpaque(true);
        estado.setBackground(Tema.ROJO_OSCURO);
        estado.setForeground(Color.WHITE);
        setJMenuBar(new BarraMenu(sesion, this, this::salir));
        add(pestanas, BorderLayout.CENTER);
        add(estado, BorderLayout.SOUTH);
        actualizarEstado();

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { salir(); }
        });
        setSize(1060, 640);
        setLocationRelativeTo(null);
    }

    private void agregar(String titulo, JPanel panel, String detalle) {
        if (detalle == null) pestanas.addTab(titulo, panel);
        else {
            JPanel envoltura = new JPanel(new BorderLayout());
            envoltura.add(Tema.cabecera(titulo, detalle), BorderLayout.NORTH);
            envoltura.add(panel, BorderLayout.CENTER);
            pestanas.addTab(titulo, envoltura);
        }
        paneles.add((Actualizable) panel);
    }

    private void actualizarTodo() {
        for (Actualizable a : paneles) a.actualizar();
        actualizarEstado();
    }

    private void actualizarEstado() {
        Biblioteca b = sesion.biblioteca;
        estado.setText("  " + b.getMateriales().size() + " materiales  |  " + b.getUsuarios().size() + " usuarios  |  "
                + b.obtenerPrestamosVencidos().size() + " préstamos vencidos  |  Fecha: " + Util.fecha(b.hoy()));
    }

    private void salir() {
        BarraMenu.guardarDatos(sesion, this, false);
        dispose();
        System.exit(0);
    }
}
