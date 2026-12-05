package interfaz;

import enums.*;
import modelo.*;
import servicio.GestionAplicacion;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** Ventana principal del Sprint 4. No requiere librerías externas. */
public class VentanaPrincipal extends JFrame {
    private final GestionAplicacion gestion;
    private final JTabbedPane pestañas = new JTabbedPane();
    private final JLabel estado = new JLabel("Listo para trabajar");
    private final JLabel resumenJugadores = Estilos.titulo("0", 30);
    private final JLabel resumenTorneos = Estilos.titulo("0", 30);
    private final JLabel resumenEnCurso = Estilos.titulo("0", 30);
    private final JLabel resumenFinalizados = Estilos.titulo("0", 30);
    private final JTextArea ultimosTorneos = new JTextArea();
    private final DefaultTableModel tablaJugadoresModelo = modeloTabla("ID", "Nombre", "Nickname", "País", "Rol", "Edad", "Partidas", "Victorias");
    private final DefaultTableModel tablaTorneosModelo = modeloTabla("ID", "Torneo", "Videojuego", "Estado", "Inscritos", "Rondas", "Campeón");
    private final DefaultTableModel tablaInscripcionesModelo = modeloTabla("ID", "Jugador", "Nickname", "Estado");
    private final DefaultTableModel tablaPartidosModelo = modeloTabla("Ronda", "ID partido", "Jugador A", "Jugador B", "Estado", "Marcador");
    private final DefaultTableModel tablaClasificacionModelo = modeloTabla("Pos.", "Jugador", "Victorias", "Derrotas", "Puntos");
    private final JTable tablaTorneos = crearTabla(tablaTorneosModelo);
    private final JTable tablaPartidos = crearTabla(tablaPartidosModelo);
    private final JComboBox<Referencia> comboInscripcionTorneo = new JComboBox<>();
    private final JComboBox<Referencia> comboInscripcionJugador = new JComboBox<>();
    private final JComboBox<Referencia> comboPartidosTorneo = new JComboBox<>();
    private final JComboBox<Referencia> comboClasificacionTorneo = new JComboBox<>();
    private final JLabel campeon = Estilos.titulo("Selecciona un torneo", 16);

    private record Referencia(int id, String nombre) {
        @Override public String toString() { return id + " · " + nombre; }
    }
    private interface Accion { String ejecutar() throws Exception; }

    public VentanaPrincipal(GestionAplicacion gestion) {
        super("Sistema de Torneos · Sprint 4");
        this.gestion = gestion;
        Estilos.inicializar();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 640));
        setSize(1190, 755);
        setLocationRelativeTo(null);
        setContentPane(construirContenido());
        refrescar();
    }

    private JPanel construirContenido() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Estilos.FONDO);

        JPanel cabecera = new JPanel(new BorderLayout(10, 0));
        cabecera.setBackground(Estilos.AZUL);
        cabecera.setBorder(new EmptyBorder(19, 32, 18, 32));
        JPanel identidad = new JPanel(new GridLayout(2, 1, 0, 5));
        identidad.setOpaque(false);
        JLabel titulo = new JLabel("SISTEMA DE TORNEOS");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 23));
        titulo.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Gestión de competiciones · Aplicación de escritorio Java Swing");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sub.setForeground(new Color(193, 213, 233));
        identidad.add(titulo); identidad.add(sub);
        cabecera.add(identidad, BorderLayout.WEST);
        JButton guardar = Estilos.boton("Guardar datos", true);
        guardar.addActionListener(e -> ejecutar(() -> { gestion.guardar(); return "Información guardada correctamente"; }));
        cabecera.add(guardar, BorderLayout.EAST);
        root.add(cabecera, BorderLayout.NORTH);

        pestañas.setFont(new Font("SansSerif", Font.BOLD, 13));
        pestañas.setBackground(Estilos.FONDO);
        pestañas.setForeground(Estilos.AZUL);
        pestañas.addTab("Inicio", panelInicio());
        pestañas.addTab("Jugadores", panelJugadores());
        pestañas.addTab("Torneos", panelTorneos());
        pestañas.addTab("Inscripciones", panelInscripciones());
        pestañas.addTab("Partidos", panelPartidos());
        pestañas.addTab("Clasificación", panelClasificacion());
        root.add(pestañas, BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout());
        pie.setBackground(Color.WHITE);
        pie.setBorder(new EmptyBorder(11, 28, 11, 28));
        estado.setFont(new Font("SansSerif", Font.PLAIN, 12));
        estado.setForeground(Estilos.GRIS);
        pie.add(estado, BorderLayout.WEST);
        pie.add(Estilos.texto("Los cambios se guardan en datos/sistema.dat"), BorderLayout.EAST);
        root.add(pie, BorderLayout.SOUTH);
        return root;
    }

    private JPanel contenedor(String titulo, String descripcion) {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBackground(Estilos.FONDO);
        panel.setBorder(new EmptyBorder(22, 28, 22, 28));
        JPanel encabezado = new JPanel(new GridLayout(2, 1, 0, 5));
        encabezado.setOpaque(false);
        encabezado.add(Estilos.titulo(titulo, 21));
        encabezado.add(Estilos.texto(descripcion));
        panel.add(encabezado, BorderLayout.NORTH);
        return panel;
    }

    private JPanel panelInicio() {
        JPanel panel = contenedor("Resumen general", "Consulta los registros disponibles y el avance de las competiciones.");
        JPanel interior = new JPanel(new BorderLayout(0, 18));
        interior.setOpaque(false);
        JPanel metricas = new JPanel(new GridLayout(1, 4, 14, 0));
        metricas.setOpaque(false);
        metricas.add(cajaMetrica("Jugadores", resumenJugadores));
        metricas.add(cajaMetrica("Torneos", resumenTorneos));
        metricas.add(cajaMetrica("En curso", resumenEnCurso));
        metricas.add(cajaMetrica("Finalizados", resumenFinalizados));
        interior.add(metricas, BorderLayout.NORTH);
        JPanel ultimos = Estilos.tarjeta();
        JPanel cab = new JPanel(new BorderLayout());
        cab.setOpaque(false);
        cab.add(Estilos.titulo("Torneos registrados", 16), BorderLayout.WEST);
        ultimos.add(cab, BorderLayout.NORTH);
        ultimosTorneos.setEditable(false);
        ultimosTorneos.setLineWrap(true);
        ultimosTorneos.setWrapStyleWord(true);
        ultimosTorneos.setBackground(Color.WHITE);
        ultimosTorneos.setFont(new Font("Monospaced", Font.PLAIN, 13));
        ultimosTorneos.setForeground(Estilos.TEXTO);
        ultimosTorneos.setBorder(new EmptyBorder(16, 4, 5, 4));
        ultimos.add(new JScrollPane(ultimosTorneos), BorderLayout.CENTER);
        interior.add(ultimos, BorderLayout.CENTER);
        panel.add(interior, BorderLayout.CENTER);
        return panel;
    }

    private JPanel cajaMetrica(String etiqueta, JLabel dato) {
        JPanel tarjeta = Estilos.tarjeta();
        JPanel cuerpo = new JPanel(new GridLayout(2, 1, 0, 12));
        cuerpo.setOpaque(false);
        cuerpo.add(Estilos.texto(etiqueta.toUpperCase()));
        cuerpo.add(dato);
        tarjeta.add(cuerpo, BorderLayout.CENTER);
        return tarjeta;
    }

    private JPanel panelJugadores() {
        JPanel panel = contenedor("Jugadores", "Registra participantes y consulta sus estadísticas.");
        JPanel cuerpo = panelConTabla(tablaJugadoresModelo, "Registrar jugador", () -> dialogoJugador());
        panel.add(cuerpo, BorderLayout.CENTER);
        return panel;
    }

    private JPanel panelTorneos() {
        JPanel panel = contenedor("Torneos", "Crea competiciones individuales y administra sus rondas.");
        JPanel caja = Estilos.tarjeta();
        JPanel acciones = barraAcciones();
        JButton crear = Estilos.boton("Nuevo torneo", true);
        crear.addActionListener(e -> dialogoTorneo());
        JButton iniciar = Estilos.boton("Iniciar torneo", false);
        iniciar.addActionListener(e -> { Integer id = torneoSeleccionado(); if (id != null) ejecutar(() -> {
            gestion.iniciarTorneo(id); return "Torneo iniciado correctamente";
        }); });
        JButton ronda = Estilos.boton("Generar ronda", false);
        ronda.addActionListener(e -> { Integer id = torneoSeleccionado(); if (id != null) ejecutar(() -> {
            Ronda r = gestion.generarRonda(id); return "Se generó la ronda " + r.getNumero();
        }); });
        acciones.add(crear); acciones.add(iniciar); acciones.add(ronda);
        caja.add(acciones, BorderLayout.NORTH);
        caja.add(new JScrollPane(tablaTorneos), BorderLayout.CENTER);
        panel.add(caja, BorderLayout.CENTER);
        return panel;
    }

    private JPanel panelInscripciones() {
        JPanel panel = contenedor("Inscripciones", "Selecciona un torneo y un jugador para confirmar su inscripción.");
        JPanel caja = Estilos.tarjeta();
        JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        arriba.setOpaque(false);
        arriba.add(Estilos.texto("Torneo:"));
        comboInscripcionTorneo.setPreferredSize(new Dimension(220, 34));
        arriba.add(comboInscripcionTorneo);
        arriba.add(Estilos.texto("Jugador:"));
        comboInscripcionJugador.setPreferredSize(new Dimension(220, 34));
        arriba.add(comboInscripcionJugador);
        JButton inscribir = Estilos.boton("Inscribir", true);
        inscribir.addActionListener(e -> {
            Referencia t = (Referencia) comboInscripcionTorneo.getSelectedItem();
            Referencia j = (Referencia) comboInscripcionJugador.getSelectedItem();
            if (t == null || j == null) { informar("Registra primero un torneo y un jugador"); return; }
            ejecutar(() -> { gestion.inscribirJugador(t.id(), j.id()); return "Inscripción confirmada"; });
        });
        arriba.add(inscribir);
        comboInscripcionTorneo.addActionListener(e -> actualizarInscripciones());
        caja.add(arriba, BorderLayout.NORTH);
        caja.add(new JScrollPane(crearTabla(tablaInscripcionesModelo)), BorderLayout.CENTER);
        panel.add(caja, BorderLayout.CENTER);
        return panel;
    }

    private JPanel panelPartidos() {
        JPanel panel = contenedor("Partidos", "Consulta enfrentamientos y registra los marcadores de cada encuentro.");
        JPanel caja = Estilos.tarjeta();
        JPanel arriba = barraAcciones();
        arriba.add(Estilos.texto("Torneo:"));
        comboPartidosTorneo.setPreferredSize(new Dimension(270, 34));
        comboPartidosTorneo.addActionListener(e -> actualizarPartidos());
        arriba.add(comboPartidosTorneo);
        JButton resultado = Estilos.boton("Registrar resultado", true);
        resultado.addActionListener(e -> dialogoResultado());
        arriba.add(resultado);
        JButton ronda = Estilos.boton("Siguiente ronda", false);
        ronda.addActionListener(e -> {
            Referencia t = (Referencia) comboPartidosTorneo.getSelectedItem();
            if (t == null) { informar("Selecciona un torneo"); return; }
            ejecutar(() -> { Ronda r = gestion.generarRonda(t.id()); return "Generada la ronda " + r.getNumero(); });
        });
        arriba.add(ronda);
        caja.add(arriba, BorderLayout.NORTH);
        caja.add(new JScrollPane(tablaPartidos), BorderLayout.CENTER);
        panel.add(caja, BorderLayout.CENTER);
        return panel;
    }

    private JPanel panelClasificacion() {
        JPanel panel = contenedor("Clasificación", "Posiciones, victorias, derrotas y campeón de cada torneo.");
        JPanel caja = Estilos.tarjeta();
        JPanel arriba = new JPanel(new BorderLayout(10, 0));
        arriba.setOpaque(false);
        JPanel filtros = barraAcciones();
        filtros.add(Estilos.texto("Torneo:"));
        comboClasificacionTorneo.setPreferredSize(new Dimension(300, 34));
        comboClasificacionTorneo.addActionListener(e -> actualizarClasificacion());
        filtros.add(comboClasificacionTorneo);
        arriba.add(filtros, BorderLayout.WEST);
        arriba.add(campeon, BorderLayout.EAST);
        caja.add(arriba, BorderLayout.NORTH);
        caja.add(new JScrollPane(crearTabla(tablaClasificacionModelo)), BorderLayout.CENTER);
        panel.add(caja, BorderLayout.CENTER);
        return panel;
    }

    private JPanel panelConTabla(DefaultTableModel modelo, String etiqueta, Runnable accion) {
        JPanel caja = Estilos.tarjeta();
        JPanel acciones = barraAcciones();
        JButton b = Estilos.boton(etiqueta, true);
        b.addActionListener(e -> accion.run());
        acciones.add(b);
        caja.add(acciones, BorderLayout.NORTH);
        caja.add(new JScrollPane(crearTabla(modelo)), BorderLayout.CENTER);
        return caja;
    }

    private JPanel barraAcciones() {
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        acciones.setOpaque(false);
        acciones.setBorder(new EmptyBorder(0, 0, 16, 0));
        return acciones;
    }
    private static DefaultTableModel modeloTabla(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int fila, int columna) { return false; }
        };
    }
    private JTable crearTabla(DefaultTableModel modelo) {
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(34);
        tabla.setFillsViewportHeight(true);
        tabla.setShowVerticalLines(false);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setGridColor(Estilos.BORDE);
        tabla.setForeground(Estilos.TEXTO);
        tabla.setSelectionBackground(new Color(225, 239, 248));
        tabla.setSelectionForeground(Estilos.AZUL);
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tabla.getTableHeader().setBackground(new Color(234, 240, 247));
        tabla.getTableHeader().setForeground(Estilos.AZUL);
        tabla.setAutoCreateRowSorter(true);
        return tabla;
    }

    private Integer torneoSeleccionado() {
        int fila = tablaTorneos.getSelectedRow();
        if (fila < 0) { informar("Selecciona un torneo en la tabla"); return null; }
        int modeloFila = tablaTorneos.convertRowIndexToModel(fila);
        return (Integer) tablaTorneosModelo.getValueAt(modeloFila, 0);
    }
    private void informar(String mensaje) { JOptionPane.showMessageDialog(this, mensaje, "Aviso", JOptionPane.INFORMATION_MESSAGE); }
    private void ejecutar(Accion accion) {
        try {
            String mensaje = accion.ejecutar();
            refrescar();
            estado.setText(mensaje);
        } catch (IllegalArgumentException | IllegalStateException | UnsupportedOperationException | DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Revisa los datos", JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Hubo un problema al guardar: " + ex.getMessage() +
                    "\nNo cierres la aplicación hasta resolverlo.", "Error de archivo", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No se pudo completar la acción: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private static JTextField campo(String valor) { return new JTextField(valor, 19); }
    private static void campoEnFormulario(JPanel formulario, String nombre, JComponent input) {
        formulario.add(Estilos.texto(nombre)); formulario.add(input);
    }
    private static JPanel formulario() {
        JPanel p = new JPanel(new GridLayout(0, 2, 12, 12));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(12, 12, 12, 12));
        return p;
    }
    private static int entero(String valor, String nombre) {
        try { return Integer.parseInt(valor.trim()); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("El campo '" + nombre + "' debe ser un número entero"); }
    }

    private void dialogoJugador() {
        JTextField nombre = campo(""); JTextField pais = campo("Perú");
        JTextField nick = campo(""); JTextField rol = campo(""); JTextField edad = campo("18");
        JPanel form = formulario();
        campoEnFormulario(form, "Nombre", nombre);
        campoEnFormulario(form, "País", pais);
        campoEnFormulario(form, "Nickname", nick);
        campoEnFormulario(form, "Rol o posición", rol);
        campoEnFormulario(form, "Edad", edad);
        if (JOptionPane.showConfirmDialog(this, form, "Registrar jugador", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        ejecutar(() -> {
            Jugador j = gestion.registrarJugador(nombre.getText(), pais.getText(), nick.getText(), rol.getText(),
                    entero(edad.getText(), "Edad"));
            return "Jugador registrado: " + j.getNickname();
        });
    }

    private void dialogoTorneo() {
        JTextField nombre = campo(""); JTextField juego = campo("");
        JTextField genero = campo(""); JTextField desarrolladora = campo("");
        JTextField cupos = campo("8");
        JTextField inicio = campo(LocalDate.now().plusDays(1).toString());
        JTextField fin = campo(LocalDate.now().plusDays(7).toString());
        JPanel form = formulario();
        campoEnFormulario(form, "Nombre del torneo", nombre);
        campoEnFormulario(form, "Videojuego", juego);
        campoEnFormulario(form, "Género", genero);
        campoEnFormulario(form, "Desarrolladora", desarrolladora);
        campoEnFormulario(form, "Cantidad máxima (2+)", cupos);
        campoEnFormulario(form, "Inicio (AAAA-MM-DD)", inicio);
        campoEnFormulario(form, "Fin (AAAA-MM-DD)", fin);
        if (JOptionPane.showConfirmDialog(this, form, "Crear torneo de eliminación directa", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        ejecutar(() -> {
            Torneo t = gestion.crearTorneo(nombre.getText(), juego.getText(), genero.getText(), desarrolladora.getText(),
                    entero(cupos.getText(), "Cantidad máxima"), LocalDate.parse(inicio.getText().trim()),
                    LocalDate.parse(fin.getText().trim()));
            return "Torneo creado: " + t.getNombre();
        });
    }

    private void dialogoResultado() {
        Referencia seleccionado = (Referencia) comboPartidosTorneo.getSelectedItem();
        int fila = tablaPartidos.getSelectedRow();
        if (seleccionado == null || fila < 0) { informar("Selecciona un torneo y un partido en la tabla"); return; }
        int id = (Integer) tablaPartidosModelo.getValueAt(tablaPartidos.convertRowIndexToModel(fila), 1);
        Partido partido;
        try { partido = gestion.buscarPartido(gestion.buscarTorneo(seleccionado.id()), id); }
        catch (Exception ex) { informar(ex.getMessage()); return; }
        JTextField a = campo(""); JTextField b = campo("");
        JPanel form = formulario();
        campoEnFormulario(form, partido.getParticipanteA().getNombre(), a);
        campoEnFormulario(form, partido.getParticipanteB().getNombre(), b);
        if (JOptionPane.showConfirmDialog(this, form, "Resultado del partido " + id, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        ejecutar(() -> {
            String ganador = gestion.registrarResultado(seleccionado.id(), id,
                    entero(a.getText(), "Puntos A"), entero(b.getText(), "Puntos B"));
            return "Resultado registrado. Ganador: " + ganador;
        });
    }

    private static void actualizarCombo(JComboBox<Referencia> combo, List<Referencia> opciones) {
        Referencia previo = (Referencia) combo.getSelectedItem();
        int previoId = previo == null ? -1 : previo.id();
        combo.removeAllItems();
        for (Referencia r : opciones) combo.addItem(r);
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).id() == previoId) { combo.setSelectedIndex(i); break; }
        }
    }
    private void actualizarInscripciones() {
        tablaInscripcionesModelo.setRowCount(0);
        Referencia r = (Referencia) comboInscripcionTorneo.getSelectedItem();
        if (r == null) return;
        for (Inscripcion i : gestion.buscarTorneo(r.id()).getInscripciones()) {
            String nick = i.getParticipante() instanceof Jugador j ? j.getNickname() : "-";
            tablaInscripcionesModelo.addRow(new Object[]{i.getIdInscripcion(), i.getParticipante().getNombre(), nick, i.getEstado()});
        }
    }
    private void actualizarPartidos() {
        tablaPartidosModelo.setRowCount(0);
        Referencia r = (Referencia) comboPartidosTorneo.getSelectedItem();
        if (r == null) return;
        for (Ronda ronda : gestion.buscarTorneo(r.id()).getRondas()) {
            for (Partido p : ronda.getPartidos()) {
                String marcador = p.getResultado() == null ? "Pendiente" :
                        p.getResultado().getPuntosA() + " - " + p.getResultado().getPuntosB();
                tablaPartidosModelo.addRow(new Object[]{ronda.getNumero(), p.getIdPartido(),
                        p.getParticipanteA().getNombre(), p.getParticipanteB().getNombre(), p.getEstado(), marcador});
            }
        }
    }
    private void actualizarClasificacion() {
        tablaClasificacionModelo.setRowCount(0);
        Referencia r = (Referencia) comboClasificacionTorneo.getSelectedItem();
        if (r == null) { campeon.setText("Selecciona un torneo"); return; }
        Torneo torneo = gestion.buscarTorneo(r.id());
        for (EntradaClasificacion e : torneo.getClasificacion().getEntradas()) {
            tablaClasificacionModelo.addRow(new Object[]{e.getPosicion(), e.getParticipante().getNombre(),
                    e.getVictorias(), e.getDerrotas(), e.getPuntos()});
        }
        campeon.setText(torneo.getEstado() == EstadoTorneo.FINALIZADO ?
                "Campeón: " + torneo.obtenerCampeon().getNombre() : "Estado: " + torneo.getEstado());
    }

    /** Refresca las vistas después de cada cambio, manteniendo el torneo seleccionado. */
    public void refrescar() {
        tablaJugadoresModelo.setRowCount(0);
        for (Jugador j : gestion.getJugadores()) {
            String estadistica = j.consultarEstadisticas();
            // Las estadísticas se muestran desde los resultados registrados.
            int jugadas = 0, ganadas = 0;
            for (Torneo t : gestion.getTorneos()) for (Ronda r : t.getRondas()) for (Partido p : r.getPartidos()) {
                if (p.getEstado() != EstadoPartido.FINALIZADO) continue;
                if (p.getParticipanteA() == j || p.getParticipanteB() == j) {
                    jugadas++;
                    if (p.obtenerGanador() == j) ganadas++;
                }
            }
            tablaJugadoresModelo.addRow(new Object[]{j.getIdParticipante(), j.getNombre(), j.getNickname(),
                    j.getPais(), j.getPosicion(), j.getEdad(), jugadas, ganadas});
        }
        tablaTorneosModelo.setRowCount(0);
        for (Torneo t : gestion.getTorneos()) {
            tablaTorneosModelo.addRow(new Object[]{t.getIdTorneo(), t.getNombre(), t.getVideojuego().getNombre(),
                    t.getEstado(), t.getParticipantesConfirmados().size(), t.getRondas().size(),
                    t.getEstado() == EstadoTorneo.FINALIZADO ? t.obtenerCampeon().getNombre() : "-"});
        }
        List<Referencia> torneos = new ArrayList<>();
        List<Referencia> jugadores = new ArrayList<>();
        for (Torneo t : gestion.getTorneos()) torneos.add(new Referencia(t.getIdTorneo(), t.getNombre()));
        for (Jugador j : gestion.getJugadores()) jugadores.add(new Referencia(j.getIdParticipante(), j.getNickname()));
        actualizarCombo(comboInscripcionTorneo, torneos);
        actualizarCombo(comboInscripcionJugador, jugadores);
        actualizarCombo(comboPartidosTorneo, torneos);
        actualizarCombo(comboClasificacionTorneo, torneos);
        actualizarInscripciones(); actualizarPartidos(); actualizarClasificacion();
        resumenJugadores.setText(String.valueOf(gestion.getJugadores().size()));
        resumenTorneos.setText(String.valueOf(gestion.getTorneos().size()));
        resumenEnCurso.setText(String.valueOf(gestion.getTorneos().stream().filter(t -> t.getEstado() == EstadoTorneo.EN_CURSO).count()));
        resumenFinalizados.setText(String.valueOf(gestion.getTorneos().stream().filter(t -> t.getEstado() == EstadoTorneo.FINALIZADO).count()));
        StringBuilder lista = new StringBuilder();
        if (gestion.getTorneos().isEmpty()) lista.append("Todavía no hay torneos.\n\nComienza en la pestaña Jugadores y luego crea un torneo.");
        for (Torneo t : gestion.getTorneos()) lista.append("•  ").append(t.getNombre()).append("  |  ")
                .append(t.getVideojuego().getNombre()).append("  |  ").append(t.getEstado())
                .append(t.getEstado() == EstadoTorneo.FINALIZADO ? "  |  Campeón: " + t.obtenerCampeon().getNombre() : "")
                .append("\n\n");
        ultimosTorneos.setText(lista.toString());
        ultimosTorneos.setCaretPosition(0);
    }

    /** Para capturas automatizadas y demostraciones del Sprint 4. */
    public void mostrarPestaña(int indice) { pestañas.setSelectedIndex(indice); }
}
