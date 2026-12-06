package interfaz;

import enums.*;
import modelo.*;
import servicio.GestionAplicacion;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Interfaz de escritorio del sistema de torneos. Reutiliza la lógica y el guardado existentes. */
public class VentanaPrincipal extends JFrame {
    private static final String[] SECCIONES = {
            "Inicio", "Jugadores", "Torneos", "Inscripciones", "Partidos", "Clasificación"
    };
    private static final String[] ICONOS = {
            "inicio", "jugadores", "torneos", "inscripciones", "partidos", "clasificacion"
    };

    private final GestionAplicacion gestion;
    private final CardLayout paginas = new CardLayout();
    private final JPanel contenido = new JPanel(paginas);
    private final Navegacion[] botonesMenu = new Navegacion[SECCIONES.length];
    private final JLabel ruta = new JLabel("INICIO / PANEL GENERAL");
    private final JLabel estado = new JLabel("●  NÚCLEO OPERATIVO  //  LISTO");
    private final JLabel resumenJugadores = Estilos.titulo("0", 31);
    private final JLabel resumenTorneos = Estilos.titulo("0", 31);
    private final JLabel resumenEnCurso = Estilos.titulo("0", 31);
    private final JLabel resumenFinalizados = Estilos.titulo("0", 31);
    private final JPanel ultimosTorneos = new JPanel();

    private final DefaultTableModel tablaJugadoresModelo = modeloTabla("ID", "Nombre", "Nickname", "País", "Rol", "Edad", "Partidas", "Victorias");
    private final DefaultTableModel tablaTorneosModelo = modeloTabla("ID", "Torneo", "Videojuego", "Estado", "Inscritos", "Rondas", "Campeón");
    private final DefaultTableModel tablaInscripcionesModelo = modeloTabla("ID", "Jugador", "Nickname", "Estado");
    private final DefaultTableModel tablaPartidosModelo = modeloTabla("Ronda", "ID partido", "Jugador A", "Jugador B", "Estado", "Marcador");
    private final DefaultTableModel tablaClasificacionModelo = modeloTabla("Pos.", "Jugador", "Victorias", "Derrotas", "Puntos");
    private final JTable tablaJugadores = crearTabla(tablaJugadoresModelo);
    private final JTable tablaTorneos = crearTabla(tablaTorneosModelo);
    private final JTable tablaInscripciones = crearTabla(tablaInscripcionesModelo);
    private final JTable tablaPartidos = crearTabla(tablaPartidosModelo);
    private final JTable tablaClasificacion = crearTabla(tablaClasificacionModelo);
    private final JComboBox<Referencia> comboInscripcionTorneo = new JComboBox<>();
    private final JComboBox<Referencia> comboInscripcionJugador = new JComboBox<>();
    private final JComboBox<Referencia> comboPartidosTorneo = new JComboBox<>();
    private final JComboBox<Referencia> comboClasificacionTorneo = new JComboBox<>();
    private final JLabel campeon = Estilos.titulo("Selecciona un torneo", 15);

    private record Referencia(int id, String nombre) {
        @Override public String toString() { return "#" + id + "  " + nombre; }
    }
    private interface Accion { String ejecutar() throws Exception; }

    public VentanaPrincipal(GestionAplicacion gestion) {
        super("ARENA // Esports Tournament Control");
        this.gestion = gestion;
        Estilos.inicializar();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1130, 700));
        setSize(1430, 860);
        setLocationRelativeTo(null);
        setContentPane(construirContenido());
        refrescar();
        mostrarPestaña(0);
    }

    private JPanel construirContenido() {
        JPanel root = new Estilos.ArenaFondo();
        root.setLayout(new BorderLayout());
        root.setBackground(Estilos.FONDO);
        root.add(barraLateral(), BorderLayout.WEST);

        JPanel derecha = new Estilos.ArenaFondo();
        derecha.setLayout(new BorderLayout());
        derecha.setBackground(Estilos.FONDO);
        derecha.add(barraSuperior(), BorderLayout.NORTH);
        contenido.setOpaque(false);
        contenido.add(panelInicio(), SECCIONES[0]);
        contenido.add(panelJugadores(), SECCIONES[1]);
        contenido.add(panelTorneos(), SECCIONES[2]);
        contenido.add(panelInscripciones(), SECCIONES[3]);
        contenido.add(panelPartidos(), SECCIONES[4]);
        contenido.add(panelClasificacion(), SECCIONES[5]);
        derecha.add(contenido, BorderLayout.CENTER);
        derecha.add(barraEstado(), BorderLayout.SOUTH);
        root.add(derecha, BorderLayout.CENTER);
        return root;
    }

    private JPanel barraLateral() {
        JPanel side = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D a=(Graphics2D)g.create();
                a.setPaint(new GradientPaint(0,0,Estilos.NAV,getWidth(),getHeight(),new Color(16,19,45)));
                a.fillRect(0,0,getWidth(),getHeight());
                a.setColor(new Color(57,215,248,70));
                a.drawLine(getWidth()-1,0,getWidth()-1,getHeight());
                a.setColor(new Color(91,112,167,24));
                for(int y=0;y<getHeight();y+=42) a.drawLine(0,y,getWidth(),y);
                a.setColor(new Color(141,98,255,25));
                a.fillOval(-130,getHeight()-290,390,390);
                a.dispose(); super.paintComponent(g);
            }
        };
        side.setBackground(Estilos.NAV);
        side.setPreferredSize(new Dimension(254, 0));
        side.setBorder(new EmptyBorder(27, 16, 20, 16));

        JPanel arriba = new JPanel();
        arriba.setOpaque(false);
        arriba.setLayout(new BoxLayout(arriba, BoxLayout.Y_AXIS));
        JPanel marca = new JPanel(new BorderLayout(12, 0));
        marca.setOpaque(false);
        marca.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        JLabel logo = new JLabel("A", SwingConstants.CENTER);
        logo.setOpaque(true);
        logo.setBackground(Estilos.MORADO);
        logo.setForeground(Color.WHITE);
        logo.setFont(Estilos.fuente(24, true));
        logo.setPreferredSize(new Dimension(52, 52));
        logo.setBorder(new EmptyBorder(7, 6, 7, 6));
        marca.add(logo, BorderLayout.WEST);
        JPanel titulo = new JPanel(new GridLayout(2, 1, 0, 1));
        titulo.setOpaque(false);
        JLabel marca1 = etiqueta("ARENA  //", 19, true, Estilos.AZUL_CLARO);
        JLabel marca2 = etiqueta("ESPORTS CONTROL", 10, true, Estilos.GRIS);
        titulo.add(marca1); titulo.add(marca2);
        marca.add(titulo, BorderLayout.CENTER);
        arriba.add(marca);
        arriba.add(Box.createVerticalStrut(45));
        JLabel seccion = etiqueta("//  TERMINAL DE CONTROL", 10, true, Estilos.MORADO);
        seccion.setBorder(new EmptyBorder(0, 13, 13, 0));
        seccion.setAlignmentX(Component.LEFT_ALIGNMENT);
        arriba.add(seccion);
        for (int i = 0; i < botonesMenu.length; i++) {
            int indice = i;
            Navegacion item = new Navegacion(SECCIONES[i], ICONOS[i]);
            item.addActionListener(e -> mostrarPestaña(indice));
            item.setPreferredSize(new Dimension(215, 44));
            item.setMinimumSize(new Dimension(205, 44));
            item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            item.setAlignmentX(Component.LEFT_ALIGNMENT);
            botonesMenu[i] = item;
            arriba.add(item);
            arriba.add(Box.createVerticalStrut(5));
        }
        side.add(arriba, BorderLayout.NORTH);

        JPanel abajo = new JPanel();
        abajo.setOpaque(false);
        abajo.setLayout(new BoxLayout(abajo, BoxLayout.Y_AXIS));
        JSeparator separador = new JSeparator();
        separador.setForeground(new Color(48, 62, 86));
        separador.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        abajo.add(separador);
        abajo.add(Box.createVerticalStrut(15));
        JLabel sistema = etiqueta("●  SISTEMA EN LÍNEA", 11, true, Estilos.VERDE);
        JLabel version = etiqueta("JAVA 17  //  DSOO 2026", 10, false, Estilos.GRIS);
        sistema.setBorder(new EmptyBorder(0, 8, 5, 0));
        version.setBorder(new EmptyBorder(0, 8, 0, 0));
        abajo.add(sistema); abajo.add(version);
        side.add(abajo, BorderLayout.SOUTH);
        return side;
    }

    private JPanel barraSuperior() {
        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setBackground(new Color(12, 20, 36));
        top.setPreferredSize(new Dimension(0, 69));
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Estilos.BORDE),
                new EmptyBorder(10, 27, 10, 25)));
        ruta.setFont(Estilos.fuente(12, true));
        ruta.setForeground(Estilos.AZUL_CLARO);
        top.add(ruta, BorderLayout.WEST);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 2));
        acciones.setOpaque(false);
        JLabel local = etiqueta("●  BASE LOCAL CONECTADA", 10, true, Estilos.VERDE);
        acciones.add(local);
        JButton guardar = Estilos.boton("GUARDAR  »", true);
        guardar.setIcon(Estilos.icono("guardar", 17, Color.WHITE));
        guardar.setIconTextGap(9);
        guardar.addActionListener(e -> ejecutar(() -> { gestion.guardar(); return "Información guardada correctamente"; }));
        acciones.add(guardar);
        top.add(acciones, BorderLayout.EAST);
        return top;
    }

    private JPanel barraEstado() {
        JPanel pie = new JPanel(new BorderLayout());
        pie.setBackground(Estilos.NAV);
        pie.setPreferredSize(new Dimension(0, 37));
        pie.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Estilos.BORDE),
                new EmptyBorder(8, 29, 7, 29)));
        estado.setFont(Estilos.fuente(11, false));
        estado.setForeground(Estilos.GRIS);
        pie.add(estado, BorderLayout.WEST);
        JLabel info = etiqueta("SYNC AUTO   //   datos/sistema.dat", 11, false, Estilos.GRIS);
        pie.add(info, BorderLayout.EAST);
        return pie;
    }

    private JPanel contenedor(String titulo, String descripcion) {
        JPanel p = new Estilos.ArenaFondo();
        p.setLayout(new BorderLayout(0, 19));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(26, 28, 24, 28));
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel grande = Estilos.titulo(titulo.toUpperCase(), 25);
        grande.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel pequeño = Estilos.texto(descripcion);
        pequeño.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel linea = etiqueta("//  ARENA MANAGER    »    " + titulo.toUpperCase(), 10, true, Estilos.AZUL_CLARO);
        linea.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(linea);
        header.add(Box.createVerticalStrut(9));
        header.add(grande);
        header.add(Box.createVerticalStrut(6));
        header.add(pequeño);
        p.add(header, BorderLayout.NORTH);
        return p;
    }

    private JPanel panelInicio() {
        JPanel base = new Estilos.ArenaFondo();
        base.setLayout(new BorderLayout());
        base.setBackground(Estilos.FONDO);
        JPanel interior = new Estilos.ArenaFondo();
        interior.setLayout(new BoxLayout(interior, BoxLayout.Y_AXIS));
        interior.setBackground(Estilos.FONDO);
        interior.setBorder(new EmptyBorder(25, 28, 18, 28));

        JPanel subtitulo = new JPanel(new BorderLayout());
        subtitulo.setOpaque(false);
        subtitulo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        subtitulo.add(Estilos.titulo("CENTRO DE OPERACIONES", 25), BorderLayout.WEST);
        subtitulo.add(etiqueta("SESIÓN 01   //   RESUMEN DE TEMPORADA", 12, false, Estilos.GRIS), BorderLayout.EAST);
        interior.add(subtitulo);
        interior.add(Box.createVerticalStrut(12));

        JPanel hero = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D a=(Graphics2D)g.create();
                a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w=getWidth(), h=getHeight();
                Shape shape=Estilos.contorno(Math.max(1,w-2), Math.max(1,h-2), 28);
                a.setPaint(new GradientPaint(0,0,new Color(19,39,71),w,h,new Color(39,18,77)));
                a.fill(shape);
                a.setColor(new Color(93,234,255,160)); a.setStroke(new BasicStroke(1.5f));
                a.draw(shape);
                a.setColor(new Color(141,98,255,20));
                a.fillOval(w-450,-200,520,520);
                a.setColor(new Color(75,217,250,18));
                for(int x=w-460;x<w;x+=30) a.drawLine(x,0,x,h);
                for(int y=0;y<h;y+=30) a.drawLine(w-470,y,w,y);
                // Arena shield / targeting reticle rendered entirely in Java2D.
                int cx=w-205,cy=h/2;
                a.setColor(new Color(51,222,246,190));
                a.setStroke(new BasicStroke(2.6f));
                a.drawOval(cx-75,cy-75,150,150);
                a.setColor(new Color(141,98,255,200));
                a.drawOval(cx-56,cy-56,112,112);
                a.setStroke(new BasicStroke(1f));
                a.setColor(new Color(103,240,255,190));
                for(int k=0;k<4;k++) {
                    double ang=Math.PI*k/2;
                    int dx=(int)(Math.cos(ang)*87),dy=(int)(Math.sin(ang)*87);
                    a.drawLine(cx+dx-(dy==0?12:0),cy+dy-(dx==0?12:0),cx+dx+(dy==0?12:0),cy+dy+(dx==0?12:0));
                }
                a.setFont(Estilos.fuente(36,true));
                String centerText="VS";
                a.drawString(centerText,cx-a.getFontMetrics().stringWidth(centerText)/2,cy+12);
                a.setFont(Estilos.fuente(10,true));
                a.setColor(new Color(184,190,250,210));
                a.drawString("MATCH CONTROL",cx-47,cy+105);
                a.setColor(new Color(57,215,248,180));
                a.fillRect(2,2,120,3);
                a.setColor(new Color(141,98,255,180));
                a.fillRect(w-144,h-5,138,3);
                a.dispose(); super.paintComponent(g);
            }
        };
        hero.setOpaque(false);
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 222));
        hero.setPreferredSize(new Dimension(200, 222));
        hero.setBorder(new EmptyBorder(27, 33, 23, 33));
        JPanel izquierda = new JPanel();
        izquierda.setOpaque(false);
        izquierda.setLayout(new BoxLayout(izquierda, BoxLayout.Y_AXIS));
        JLabel marca = etiqueta("●  SEASON 2026    /    TOURNAMENT OPERATIONS", 10, true, new Color(170, 220, 237));
        marca.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel l1 = etiqueta("DOMINA LA ARENA.", 25, true, Color.WHITE);
        l1.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel l2 = etiqueta("Gestiona jugadores, partidas y rankings desde tu centro de mando.", 12, false, new Color(224, 231, 253));
        l2.setAlignmentX(Component.LEFT_ALIGNMENT);
        izquierda.add(marca); izquierda.add(Box.createVerticalStrut(10));
        izquierda.add(l1); izquierda.add(Box.createVerticalStrut(7)); izquierda.add(l2);
        izquierda.add(Box.createVerticalStrut(20));
        JPanel llamados = new JPanel(new FlowLayout(FlowLayout.LEFT, 11, 0));
        llamados.setOpaque(false);
        JButton nuevo = Estilos.boton("+ CREAR TORNEO", true);
        nuevo.addActionListener(e -> dialogoTorneo());
        JButton jugador = Estilos.boton("+ JUGADOR", false);
        jugador.addActionListener(e -> dialogoJugador());
        llamados.add(nuevo); llamados.add(jugador);
        llamados.setAlignmentX(Component.LEFT_ALIGNMENT);
        izquierda.add(llamados);
        hero.add(izquierda, BorderLayout.CENTER);
        interior.add(hero);
        interior.add(Box.createVerticalStrut(18));

        JPanel metricas = new JPanel(new GridLayout(1, 4, 13, 0));
        metricas.setOpaque(false);
        metricas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));
        metricas.setPreferredSize(new Dimension(200, 112));
        metricas.add(cajaMetrica("JUGADORES", resumenJugadores, "jugadores", Estilos.AZUL_CLARO));
        metricas.add(cajaMetrica("TORNEOS", resumenTorneos, "torneos", Estilos.MORADO));
        metricas.add(cajaMetrica("EN JUEGO", resumenEnCurso, "partidos", Estilos.DORADO));
        metricas.add(cajaMetrica("FINALIZADOS", resumenFinalizados, "clasificacion", Estilos.VERDE));
        interior.add(metricas);
        interior.add(Box.createVerticalStrut(18));

        JPanel recientes = Estilos.tarjeta();
        recientes.setLayout(new BorderLayout(0, 12));
        recientes.setMaximumSize(new Dimension(Integer.MAX_VALUE, 700));
        JPanel title = new JPanel(new BorderLayout());
        title.setOpaque(false);
        title.add(Estilos.titulo("//  TORNEOS RECIENTES", 17), BorderLayout.WEST);
        JLabel ayuda = etiqueta("ÚLTIMOS EVENTOS REGISTRADOS", 11, false, Estilos.GRIS);
        title.add(ayuda, BorderLayout.EAST);
        recientes.add(title, BorderLayout.NORTH);
        ultimosTorneos.setOpaque(false);
        ultimosTorneos.setLayout(new BoxLayout(ultimosTorneos, BoxLayout.Y_AXIS));
        JScrollPane scroll = desplazar(ultimosTorneos);
        scroll.setBorder(null);
        scroll.setPreferredSize(new Dimension(0, 180));
        recientes.add(scroll, BorderLayout.CENTER);
        interior.add(recientes);
        interior.add(Box.createVerticalStrut(14));
        JScrollPane pagina = desplazar(interior);
        pagina.getVerticalScrollBar().setUnitIncrement(18);
        pagina.setBorder(null);
        base.add(pagina, BorderLayout.CENTER);
        return base;
    }

    private JPanel cajaMetrica(String etiqueta, JLabel dato, String icono, Color color) {
        JPanel card = Estilos.tarjeta();
        card.setBorder(new EmptyBorder(15, 17, 12, 17));
        JPanel superior = new JPanel(new BorderLayout());
        superior.setOpaque(false);
        JLabel tag = etiqueta("// " + etiqueta, 10, true, Estilos.GRIS);
        superior.add(tag, BorderLayout.WEST);
        JLabel icon = new JLabel(Estilos.icono(icono, 19, color));
        superior.add(icon, BorderLayout.EAST);
        card.add(superior, BorderLayout.NORTH);
        dato.setFont(Estilos.fuente(34, true));
        dato.setForeground(color);
        card.add(dato, BorderLayout.CENTER);
        return card;
    }

    private JPanel panelJugadores() {
        JPanel panel = contenedor("Jugadores", "ROSTER   /   Administra a los competidores de la arena.");
        JPanel card = Estilos.tarjeta();
        JPanel herramientas = new JPanel(new BorderLayout(12, 0));
        herramientas.setOpaque(false);
        herramientas.setBorder(new EmptyBorder(0, 0, 19, 0));
        herramientas.add(busqueda(tablaJugadores, "Buscar jugador o nickname..."), BorderLayout.WEST);
        JButton agregar = Estilos.boton("+  Registrar jugador", true);
        agregar.addActionListener(e -> dialogoJugador());
        herramientas.add(agregar, BorderLayout.EAST);
        card.add(herramientas, BorderLayout.NORTH);
        card.add(desplazar(tablaJugadores), BorderLayout.CENTER);
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private JPanel panelTorneos() {
        JPanel panel = contenedor("Torneos", "EVENTOS   /   Prepara los torneos y controla cada ronda.");
        JPanel card = Estilos.tarjeta();
        JPanel barra = new JPanel(new BorderLayout(12, 0));
        barra.setOpaque(false);
        barra.setBorder(new EmptyBorder(0, 0, 18, 0));
        barra.add(busqueda(tablaTorneos, "Buscar torneo o videojuego..."), BorderLayout.WEST);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 9, 0));
        botones.setOpaque(false);
        JButton crear = Estilos.boton("+  Nuevo torneo", true);
        crear.addActionListener(e -> dialogoTorneo());
        JButton iniciar = Estilos.boton("Iniciar torneo", false);
        iniciar.addActionListener(e -> { Integer id = torneoSeleccionado(); if (id != null) ejecutar(() -> {
            gestion.iniciarTorneo(id); return "Torneo iniciado correctamente";
        }); });
        JButton generar = Estilos.boton("Generar ronda", false);
        generar.addActionListener(e -> { Integer id = torneoSeleccionado(); if (id != null) ejecutar(() -> {
            Ronda r = gestion.generarRonda(id); return "Se generó la ronda " + r.getNumero();
        }); });
        botones.add(iniciar); botones.add(generar); botones.add(crear);
        barra.add(botones, BorderLayout.EAST);
        card.add(barra, BorderLayout.NORTH);
        card.add(desplazar(tablaTorneos), BorderLayout.CENTER);
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private JPanel panelInscripciones() {
        JPanel panel = contenedor("Inscripciones", "REGISTRO   /   Inscribe jugadores en las competiciones.");
        JPanel card = Estilos.tarjeta();
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 13, 0));
        barra.setOpaque(false);
        barra.setBorder(new EmptyBorder(0, 0, 19, 0));
        barra.add(etiqueta("TORNEO", 10, true, Estilos.GRIS));
        configurarCombo(comboInscripcionTorneo, 218);
        barra.add(comboInscripcionTorneo);
        barra.add(etiqueta("JUGADOR", 10, true, Estilos.GRIS));
        configurarCombo(comboInscripcionJugador, 218);
        barra.add(comboInscripcionJugador);
        JButton inscribir = Estilos.boton("+  Confirmar inscripción", true);
        inscribir.addActionListener(e -> {
            Referencia t = (Referencia) comboInscripcionTorneo.getSelectedItem();
            Referencia j = (Referencia) comboInscripcionJugador.getSelectedItem();
            if (t == null || j == null) { informar("Registra primero un torneo y un jugador"); return; }
            ejecutar(() -> { gestion.inscribirJugador(t.id(), j.id()); return "Inscripción confirmada"; });
        });
        barra.add(inscribir);
        comboInscripcionTorneo.addActionListener(e -> actualizarInscripciones());
        card.add(barra, BorderLayout.NORTH);
        card.add(desplazar(tablaInscripciones), BorderLayout.CENTER);
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private JPanel panelPartidos() {
        JPanel panel = contenedor("Partidos", "MATCH CENTER   /   Registra resultados y avanza en el bracket.");
        JPanel card = Estilos.tarjeta();
        JPanel barra = new JPanel(new BorderLayout(12, 0));
        barra.setOpaque(false);
        barra.setBorder(new EmptyBorder(0, 0, 19, 0));
        JPanel filtro = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filtro.setOpaque(false);
        filtro.add(etiqueta("TORNEO", 10, true, Estilos.GRIS));
        configurarCombo(comboPartidosTorneo, 255);
        comboPartidosTorneo.addActionListener(e -> actualizarPartidos());
        filtro.add(comboPartidosTorneo);
        barra.add(filtro, BorderLayout.WEST);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 9, 0));
        acciones.setOpaque(false);
        JButton siguiente = Estilos.boton("Siguiente ronda", false);
        siguiente.addActionListener(e -> {
            Referencia t = (Referencia) comboPartidosTorneo.getSelectedItem();
            if (t == null) { informar("Selecciona un torneo"); return; }
            ejecutar(() -> { Ronda r = gestion.generarRonda(t.id()); return "Generada la ronda " + r.getNumero(); });
        });
        JButton resultado = Estilos.boton("+  Registrar resultado", true);
        resultado.addActionListener(e -> dialogoResultado());
        acciones.add(siguiente); acciones.add(resultado);
        barra.add(acciones, BorderLayout.EAST);
        card.add(barra, BorderLayout.NORTH);
        card.add(desplazar(tablaPartidos), BorderLayout.CENTER);
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private JPanel panelClasificacion() {
        JPanel panel = contenedor("Clasificación", "TABLA DE LÍDERES   /   Sigue los puntos, victorias y campeón.");
        JPanel card = Estilos.tarjeta();
        JPanel barra = new JPanel(new BorderLayout(12, 0));
        barra.setOpaque(false);
        barra.setBorder(new EmptyBorder(0, 0, 18, 0));
        JPanel filtro = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filtro.setOpaque(false);
        filtro.add(etiqueta("TORNEO", 10, true, Estilos.GRIS));
        configurarCombo(comboClasificacionTorneo, 295);
        comboClasificacionTorneo.addActionListener(e -> actualizarClasificacion());
        filtro.add(comboClasificacionTorneo);
        barra.add(filtro, BorderLayout.WEST);
        campeon.setFont(Estilos.fuente(14, true));
        campeon.setForeground(Estilos.DORADO);
        barra.add(campeon, BorderLayout.EAST);
        card.add(barra, BorderLayout.NORTH);
        card.add(desplazar(tablaClasificacion), BorderLayout.CENTER);
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private static JLabel etiqueta(String texto, int size, boolean bold, Color color) {
        JLabel l = new JLabel(texto);
        l.setFont(Estilos.fuente(size, bold));
        l.setForeground(color);
        return l;
    }

    private static JScrollPane desplazar(Component component) {
        JScrollPane scroll = new JScrollPane(component);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Estilos.PANEL);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        return scroll;
    }

    private static void configurarCombo(JComboBox<?> combo, int ancho) {
        combo.setFont(Estilos.FUENTE);
        combo.setBackground(Estilos.INPUT);
        combo.setForeground(Estilos.TEXTO);
        combo.setBorder(BorderFactory.createLineBorder(Estilos.BORDE));
        combo.setPreferredSize(new Dimension(ancho, 39));
    }

    private static DefaultTableModel modeloTabla(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
    }

    private static JTable crearTabla(DefaultTableModel modelo) {
        JTable tabla = new JTable(modelo) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getRowCount() != 0) return;
                Graphics2D a = (Graphics2D)g.create();
                a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int cx=getWidth()/2, cy=Math.max(120,getHeight()/2-20);
                a.setStroke(new BasicStroke(2f));
                a.setColor(new Color(57,215,248,115));
                a.drawOval(cx-36,cy-76,72,72);
                a.drawLine(cx-54,cy-40,cx-22,cy-40);
                a.drawLine(cx+22,cy-40,cx+54,cy-40);
                a.drawLine(cx,cy-94,cx,cy-66);
                a.drawLine(cx,cy-12,cx,cy+12);
                a.setColor(new Color(141,98,255,150));
                a.drawOval(cx-19,cy-59,38,38);
                a.setFont(Estilos.fuente(16,true));
                String line="SIN REGISTROS EN LA ARENA";
                a.setColor(Estilos.TEXTO);
                a.drawString(line,cx-a.getFontMetrics().stringWidth(line)/2,cy+53);
                a.setFont(Estilos.fuente(12,false));
                line="Utiliza las acciones superiores para comenzar.";
                a.setColor(Estilos.GRIS);
                a.drawString(line,cx-a.getFontMetrics().stringWidth(line)/2,cy+78);
                a.dispose();
            }
        };
        tabla.setFont(Estilos.FUENTE);
        tabla.setRowHeight(48);
        tabla.setFillsViewportHeight(true);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setSelectionBackground(new Color(35, 58, 86));
        tabla.setSelectionForeground(Estilos.TEXTO);
        tabla.setForeground(Estilos.TEXTO);
        tabla.setBackground(Estilos.PANEL);
        JTableHeader header = tabla.getTableHeader();
        header.setPreferredSize(new Dimension(0, 47));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                setBackground(new Color(15, 31, 54));
                setForeground(Estilos.AZUL_CLARO);
                setFont(Estilos.fuente(11, true));
                setBorder(new EmptyBorder(0, 12, 0, 7));
                return this;
            }
        });
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                setBorder(new EmptyBorder(1, 12, 1, 7));
                if (!selected) setBackground(row % 2 == 0 ? Estilos.PANEL : new Color(20, 32, 54));
                else setBackground(new Color(30, 55, 82));
                setForeground(Estilos.TEXTO);
                setFont(Estilos.FUENTE);
                if (t.getModel().getColumnCount()==5 && col==0 && value instanceof Number) {
                    int pos=((Number)value).intValue();
                    if (pos==1) { setText("★   #1"); setForeground(Estilos.DORADO); setFont(Estilos.fuente(14,true)); }
                    else if (pos==2) { setText("◆   #2"); setForeground(new Color(198,217,239)); setFont(Estilos.fuente(13,true)); }
                    else if (pos==3) { setText("◆   #3"); setForeground(new Color(221,153,114)); setFont(Estilos.fuente(13,true)); }
                }
                if (value instanceof EstadoTorneo || value instanceof EstadoPartido || value instanceof EstadoInscripcion) {
                    String texto = String.valueOf(value);
                    setText("●  " + texto.replace('_', ' '));
                    if (texto.equals("EN_CURSO") || texto.equals("CONFIRMADA") || texto.equals("FINALIZADO"))
                        setForeground(Estilos.VERDE);
                    else if (texto.equals("PENDIENTE") || texto.equals("PROGRAMADO"))
                        setForeground(Estilos.DORADO);
                    else if (texto.equals("CANCELADO") || texto.equals("CANCELADA"))
                        setForeground(new Color(255, 103, 134));
                    else setForeground(Estilos.MORADO);
                    setFont(Estilos.fuente(12, true));
                }
                return this;
            }
        });
        tabla.setAutoCreateRowSorter(true);
        return tabla;
    }

    private static JPanel busqueda(JTable tabla, String ayuda) {
        JPanel box = new JPanel(new BorderLayout(8, 0));
        box.setBackground(Estilos.INPUT);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilos.BORDE), new EmptyBorder(8, 12, 8, 12)));
        JLabel icono = etiqueta("⌕", 19, true, Estilos.GRIS);
        box.add(icono, BorderLayout.WEST);
        JTextField input = new JTextField(ayuda, 20);
        input.setFont(Estilos.FUENTE);
        input.setForeground(Estilos.GRIS);
        input.setBackground(Estilos.INPUT);
        input.setBorder(null);
        input.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (input.getText().equals(ayuda)) { input.setText(""); input.setForeground(Estilos.TEXTO); }
            }
            @Override public void focusLost(FocusEvent e) {
                if (input.getText().isBlank()) { input.setText(ayuda); input.setForeground(Estilos.GRIS); }
            }
        });
        @SuppressWarnings("unchecked")
        TableRowSorter<DefaultTableModel> orden = (TableRowSorter<DefaultTableModel>) tabla.getRowSorter();
        input.getDocument().addDocumentListener(new DocumentListener() {
            private void buscar() {
                String q = input.getText().trim();
                orden.setRowFilter(q.isBlank() || q.equals(ayuda) ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(q)));
            }
            @Override public void insertUpdate(DocumentEvent e) { buscar(); }
            @Override public void removeUpdate(DocumentEvent e) { buscar(); }
            @Override public void changedUpdate(DocumentEvent e) { buscar(); }
        });
        box.add(input, BorderLayout.CENTER);
        return box;
    }

    private Integer torneoSeleccionado() {
        int fila = tablaTorneos.getSelectedRow();
        if (fila < 0) { informar("Selecciona un torneo de la tabla primero."); return null; }
        return (Integer) tablaTorneosModelo.getValueAt(tablaTorneos.convertRowIndexToModel(fila), 0);
    }

    private void informar(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Aviso", JOptionPane.INFORMATION_MESSAGE);
    }

    private boolean ejecutar(Accion accion) {
        try {
            String mensaje = accion.ejecutar();
            refrescar();
            estado.setText(mensaje);
            return true;
        } catch (IllegalArgumentException | IllegalStateException | UnsupportedOperationException | DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Revisa los datos", JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Problema al guardar: " + ex.getMessage() +
                    "\nNo cierres la aplicación hasta resolverlo.", "Error de archivo", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No se pudo completar la acción: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }

    private static JTextField campo(String texto) {
        JTextField input = new JTextField(texto, 18);
        input.setFont(Estilos.FUENTE);
        input.setForeground(Estilos.TEXTO);
        input.setBackground(Estilos.INPUT);
        input.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilos.BORDE), new EmptyBorder(9, 11, 9, 11)));
        return input;
    }

    private static JPanel formulario() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 14, 15));
        panel.setBackground(Estilos.PANEL);
        return panel;
    }

    private static void campoEnFormulario(JPanel formulario, String etiqueta, JComponent input) {
        JPanel box = new JPanel(new BorderLayout(0, 7));
        box.setOpaque(false);
        JLabel nombre = etiqueta(etiqueta.toUpperCase(), 10, true, Estilos.GRIS);
        box.add(nombre, BorderLayout.NORTH);
        box.add(input, BorderLayout.CENTER);
        formulario.add(box);
    }

    private static int entero(String valor, String nombre) {
        try { return Integer.parseInt(valor.trim()); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("El campo '" + nombre + "' debe ser un número entero."); }
    }

    private void ventanaFormulario(String titulo, String descripcion, JPanel formulario,
                                  String textoBoton, Accion accion) {
        JDialog dialogo = new JDialog(this, titulo, true);
        dialogo.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        JPanel principal = new JPanel(new BorderLayout());
        principal.setBackground(Estilos.PANEL);
        principal.setBorder(new EmptyBorder(25, 28, 23, 28));
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel h = Estilos.titulo(titulo, 21);
        h.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel desc = Estilos.texto(descripcion);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(h); header.add(Box.createVerticalStrut(6)); header.add(desc);
        header.setBorder(new EmptyBorder(0, 0, 22, 0));
        principal.add(header, BorderLayout.NORTH);
        principal.add(formulario, BorderLayout.CENTER);
        JPanel abajo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        abajo.setOpaque(false);
        abajo.setBorder(new EmptyBorder(24, 0, 0, 0));
        JButton cancelar = Estilos.boton("Cancelar", false);
        cancelar.addActionListener(e -> dialogo.dispose());
        JButton guardar = Estilos.boton(textoBoton, true);
        guardar.addActionListener(e -> { if (ejecutar(accion)) dialogo.dispose(); });
        abajo.add(cancelar); abajo.add(guardar);
        principal.add(abajo, BorderLayout.SOUTH);
        dialogo.setContentPane(principal);
        dialogo.pack();
        dialogo.setMinimumSize(new Dimension(570, 0));
        dialogo.setResizable(false);
        dialogo.setLocationRelativeTo(this);
        dialogo.getRootPane().setDefaultButton(guardar);
        dialogo.setVisible(true);
    }

    private void dialogoJugador() {
        JTextField nombre = campo(""); JTextField pais = campo("Perú");
        JTextField nick = campo(""); JTextField rol = campo(""); JTextField edad = campo("18");
        JPanel form = formulario();
        campoEnFormulario(form, "Nombre completo", nombre);
        campoEnFormulario(form, "País", pais);
        campoEnFormulario(form, "Nickname", nick);
        campoEnFormulario(form, "Rol o posición", rol);
        campoEnFormulario(form, "Edad", edad);
        ventanaFormulario("Registrar jugador", "Completa la información del nuevo participante.", form,
                "Guardar jugador", () -> {
                    Jugador j = gestion.registrarJugador(nombre.getText(), pais.getText(), nick.getText(),
                            rol.getText(), entero(edad.getText(), "Edad"));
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
        campoEnFormulario(form, "Cupos disponibles (mín. 2)", cupos);
        campoEnFormulario(form, "Inicio (AAAA-MM-DD)", inicio);
        campoEnFormulario(form, "Fin (AAAA-MM-DD)", fin);
        ventanaFormulario("Crear nuevo torneo", "Modalidad individual · Eliminación directa", form,
                "Crear torneo", () -> {
                    Torneo t = gestion.crearTorneo(nombre.getText(), juego.getText(), genero.getText(),
                            desarrolladora.getText(), entero(cupos.getText(), "Cupos"),
                            LocalDate.parse(inicio.getText().trim()), LocalDate.parse(fin.getText().trim()));
                    return "Torneo creado: " + t.getNombre();
                });
    }

    private void dialogoResultado() {
        Referencia t = (Referencia) comboPartidosTorneo.getSelectedItem();
        int fila = tablaPartidos.getSelectedRow();
        if (t == null || fila < 0) { informar("Selecciona un torneo y un partido en la tabla."); return; }
        int id = (Integer) tablaPartidosModelo.getValueAt(tablaPartidos.convertRowIndexToModel(fila), 1);
        Partido partido;
        try { partido = gestion.buscarPartido(gestion.buscarTorneo(t.id()), id); }
        catch (Exception ex) { informar(ex.getMessage()); return; }
        JTextField puntosA = campo(""); JTextField puntosB = campo("");
        JPanel form = formulario();
        campoEnFormulario(form, partido.getParticipanteA().getNombre(), puntosA);
        campoEnFormulario(form, partido.getParticipanteB().getNombre(), puntosB);
        ventanaFormulario("Resultado del partido #" + id, "Introduce los puntos obtenidos por cada participante.",
                form, "Confirmar resultado", () -> {
                    String ganador = gestion.registrarResultado(t.id(), id,
                            entero(puntosA.getText(), "Puntos A"), entero(puntosB.getText(), "Puntos B"));
                    return "Resultado registrado. Ganador: " + ganador;
                });
    }

    private static void actualizarCombo(JComboBox<Referencia> combo, List<Referencia> opciones) {
        Referencia previo = (Referencia) combo.getSelectedItem();
        int id = previo == null ? -1 : previo.id();
        combo.removeAllItems();
        for (Referencia r : opciones) combo.addItem(r);
        for (int i=0; i<combo.getItemCount(); i++)
            if (combo.getItemAt(i).id() == id) { combo.setSelectedIndex(i); break; }
    }

    private void actualizarInscripciones() {
        tablaInscripcionesModelo.setRowCount(0);
        Referencia t = (Referencia) comboInscripcionTorneo.getSelectedItem();
        if (t == null) return;
        for (Inscripcion i : gestion.buscarTorneo(t.id()).getInscripciones()) {
            String nick = i.getParticipante() instanceof Jugador j ? j.getNickname() : "-";
            tablaInscripcionesModelo.addRow(new Object[]{i.getIdInscripcion(), i.getParticipante().getNombre(), nick, i.getEstado()});
        }
    }

    private void actualizarPartidos() {
        tablaPartidosModelo.setRowCount(0);
        Referencia t = (Referencia) comboPartidosTorneo.getSelectedItem();
        if (t == null) return;
        for (Ronda ronda : gestion.buscarTorneo(t.id()).getRondas()) {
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
        Referencia t = (Referencia) comboClasificacionTorneo.getSelectedItem();
        if (t == null) { campeon.setText("Selecciona un torneo"); return; }
        Torneo torneo = gestion.buscarTorneo(t.id());
        for (EntradaClasificacion e : torneo.getClasificacion().getEntradas()) {
            tablaClasificacionModelo.addRow(new Object[]{e.getPosicion(), e.getParticipante().getNombre(),
                    e.getVictorias(), e.getDerrotas(), e.getPuntos()});
        }
        campeon.setText(torneo.getEstado() == EstadoTorneo.FINALIZADO ?
                "Campeón  ·  " + torneo.obtenerCampeon().getNombre() :
                "Estado  ·  " + torneo.getEstado().toString().replace('_',' '));
    }

    public void refrescar() {
        tablaJugadoresModelo.setRowCount(0);
        for (Jugador j : gestion.getJugadores()) {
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
        ultimosTorneos.removeAll();
        if (gestion.getTorneos().isEmpty()) {
            JPanel vacio = new JPanel(new BorderLayout(0, 12));
            vacio.setBackground(Estilos.PANEL);
            vacio.setBorder(new EmptyBorder(35, 10, 35, 10));
            JLabel texto = etiqueta("SIN EVENTOS EN LA ARENA", 15, true, Estilos.TEXTO);
            texto.setHorizontalAlignment(SwingConstants.CENTER);
            JLabel ayuda = etiqueta("Crea tu primer torneo para iniciar una temporada.", 12, false, Estilos.GRIS);
            ayuda.setHorizontalAlignment(SwingConstants.CENTER);
            vacio.add(texto, BorderLayout.CENTER);
            vacio.add(ayuda, BorderLayout.SOUTH);
            ultimosTorneos.add(vacio);
        } else {
            int i = 0;
            for (Torneo t : gestion.getTorneos()) {
                JPanel fila = new JPanel(new BorderLayout(15, 0));
                fila.setBackground(Estilos.PANEL);
                fila.setBorder(new EmptyBorder(12, 5, 12, 5));
                JPanel info = new JPanel(new GridLayout(2, 1, 0, 5));
                info.setOpaque(false);
                info.add(etiqueta(t.getNombre(), 13, true, Estilos.TEXTO));
                info.add(etiqueta(t.getVideojuego().getNombre() + "  ·  " + t.getParticipantesConfirmados().size() + " participantes", 11, false, Estilos.GRIS));
                fila.add(info, BorderLayout.CENTER);
                Color estadoColor = t.getEstado() == EstadoTorneo.FINALIZADO ? Estilos.VERDE :
                        t.getEstado() == EstadoTorneo.EN_CURSO ? Estilos.MORADO : new Color(179, 113, 38);
                fila.add(etiqueta("●  " + t.getEstado().toString().replace('_', ' '), 11, true, estadoColor), BorderLayout.EAST);
                fila.setAlignmentX(Component.LEFT_ALIGNMENT);
                fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
                ultimosTorneos.add(fila);
                if (i++ < gestion.getTorneos().size() - 1) {
                    JSeparator sep = new JSeparator();
                    sep.setForeground(Estilos.BORDE);
                    sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
                    ultimosTorneos.add(sep);
                }
            }
        }
        ultimosTorneos.revalidate();
        ultimosTorneos.repaint();
    }

    /** Conserva el método de los Sprints anteriores para pruebas y capturas. */
    public void mostrarPestaña(int indice) {
        if (indice < 0 || indice >= SECCIONES.length) return;
        paginas.show(contenido, SECCIONES[indice]);
        ruta.setText("ARENA  //  " + SECCIONES[indice].toUpperCase() + "    —    CENTRO DE COMPETICIÓN");
        for (int i = 0; i < botonesMenu.length; i++) botonesMenu[i].elegido(i == indice);
    }

    private static class Navegacion extends JButton {
        private final String icono;
        private boolean activo;
        private boolean sobre;
        Navegacion(String texto, String icono) {
            super(texto);
            this.icono = icono;
            setFont(Estilos.fuente(13, true));
            setHorizontalAlignment(SwingConstants.LEFT);
            setIconTextGap(15);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(0, 17, 0, 10));
            elegido(false);
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { sobre = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { sobre = false; repaint(); }
            });
        }
        void elegido(boolean value) {
            activo = value;
            setForeground(activo ? Estilos.AZUL_CLARO : Estilos.GRIS);
            setIcon(Estilos.icono(icono, 19, activo ? Estilos.AZUL_CLARO : Estilos.GRIS));
            repaint();
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D a = (Graphics2D) g.create();
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (activo || sobre) {
                a.setColor(activo ? new Color(20, 48, 74) : Estilos.NAV_CLARO);
                a.fill(Estilos.contorno(getWidth()-2, getHeight()-2, 10));
                if (activo) {
                    a.setColor(Estilos.AZUL_CLARO);
                    a.fillRect(0, 7, 3, getHeight()-14);
                }
            }
            a.dispose();
            super.paintComponent(g);
        }
    }
}
