package interfaz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.*;

/** Apariencia estilo esports, realizada con Swing y Java2D sin librerías externas. */
public final class Estilos {
    private Estilos() {}

    public static final Color FONDO = new Color(7, 12, 24);
    public static final Color NAV = new Color(8, 13, 28);
    public static final Color NAV_CLARO = new Color(21, 31, 54);
    public static final Color PANEL = new Color(17, 26, 46);
    public static final Color PANEL_2 = new Color(21, 33, 57);
    public static final Color INPUT = new Color(10, 19, 36);
    public static final Color AZUL = new Color(238, 246, 255);
    public static final Color AZUL_CLARO = new Color(57, 215, 248);
    public static final Color MORADO = new Color(141, 98, 255);
    public static final Color VERDE = new Color(71, 231, 180);
    public static final Color DORADO = new Color(255, 192, 93);
    public static final Color BORDE = new Color(46, 66, 99);
    public static final Color TEXTO = new Color(232, 242, 255);
    public static final Color GRIS = new Color(151, 173, 207);
    public static final Color BLANCO = Color.WHITE;
    public static final Font FUENTE = new Font("SansSerif", Font.PLAIN, 13);

    private static boolean inicializado;
    public static void inicializar() {
        if (inicializado) return;
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) { }
        UIManager.put("defaultFont", FUENTE);
        UIManager.put("OptionPane.background", PANEL);
        UIManager.put("Panel.background", PANEL);
        UIManager.put("OptionPane.messageForeground", TEXTO);
        UIManager.put("OptionPane.messageFont", FUENTE);
        UIManager.put("OptionPane.buttonFont", fuente(12, true));
        UIManager.put("Label.foreground", TEXTO);
        UIManager.put("Table.font", FUENTE);
        UIManager.put("TableHeader.font", fuente(12, true));
        UIManager.put("Table.background", PANEL);
        UIManager.put("Table.foreground", TEXTO);
        UIManager.put("TextField.background", INPUT);
        UIManager.put("TextField.foreground", TEXTO);
        UIManager.put("TextField.caretForeground", AZUL_CLARO);
        UIManager.put("ComboBox.background", INPUT);
        UIManager.put("ComboBox.foreground", TEXTO);
        UIManager.put("ComboBox.selectionBackground", NAV_CLARO);
        UIManager.put("ComboBox.selectionForeground", AZUL_CLARO);
        UIManager.put("ScrollPane.background", FONDO);
        UIManager.put("ScrollBar.thumb", BORDE);
        UIManager.put("ScrollBar.track", FONDO);
        inicializado = true;
    }

    public static Font fuente(int tamano, boolean negrita) {
        return new Font("SansSerif", negrita ? Font.BOLD : Font.PLAIN, tamano);
    }
    public static JLabel titulo(String texto, int tamano) {
        JLabel l = new JLabel(texto);
        l.setFont(fuente(tamano, true));
        l.setForeground(TEXTO);
        return l;
    }
    public static JLabel texto(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(FUENTE);
        l.setForeground(GRIS);
        return l;
    }
    public static JButton boton(String texto, boolean principal) {
        return new Boton(texto, principal);
    }
    public static JPanel tarjeta() {
        Tarjeta t = new Tarjeta();
        t.setLayout(new BorderLayout());
        t.setBorder(new EmptyBorder(21, 22, 21, 22));
        return t;
    }

    // Panel con esquinas recortadas como las ventanas de un HUD.
    public static Shape contorno(int w, int h, int corte) {
        Path2D p = new Path2D.Double();
        p.moveTo(0, 0);
        p.lineTo(w - corte, 0);
        p.lineTo(w, corte);
        p.lineTo(w, h);
        p.lineTo(corte, h);
        p.lineTo(0, h - corte);
        p.closePath();
        return p;
    }

    public static class Tarjeta extends JPanel {
        public Tarjeta() { setOpaque(false); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D a = (Graphics2D) g.create();
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth()-2, h = getHeight()-2;
            a.setPaint(new GradientPaint(0, 0, PANEL_2, w, h, PANEL));
            Shape borde = contorno(Math.max(2,w), Math.max(2,h), 13);
            a.fill(borde);
            a.setColor(BORDE);
            a.setStroke(new BasicStroke(1.0f));
            a.draw(borde);
            a.setColor(new Color(57,215,248,150));
            a.fillRect(2, 2, Math.min(57,Math.max(0,w-7)), 2);
            a.setColor(new Color(141,98,255,190));
            a.fillRect(Math.max(2,w-53), Math.max(3,h-3), Math.min(51,Math.max(0,w-7)), 2);
            a.dispose();
            super.paintComponent(g);
        }
    }

    private static class Boton extends JButton {
        private final boolean principal;
        private boolean hover;
        Boton(String texto, boolean principal) {
            super(texto);
            this.principal=principal;
            setFont(fuente(12, true));
            setForeground(principal ? NAV : AZUL_CLARO);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFocusPainted(false);
            setOpaque(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setBorder(new EmptyBorder(11, 16, 11, 18));
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent e) { hover=true; repaint(); }
                @Override public void mouseExited(java.awt.event.MouseEvent e) { hover=false; repaint(); }
            });
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D a = (Graphics2D) g.create();
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth()-2, h=getHeight()-2;
            Shape shape = contorno(Math.max(2,w),Math.max(2,h),9);
            Color c=principal?AZUL_CLARO:NAV_CLARO;
            if (hover) c=principal?new Color(137,238,255):new Color(35,51,83);
            if (getModel().isPressed()) c=principal?new Color(18,174,218):new Color(27,39,66);
            a.setPaint(principal ? new GradientPaint(0,0,c,w,h,new Color(108,190,243)) : c);
            a.fill(shape);
            a.setColor(principal?new Color(164,252,255,200):BORDE);
            a.setStroke(new BasicStroke(1f));
            a.draw(shape);
            a.dispose();
            super.paintComponent(g);
        }
    }

    /** Fondo procedural: cuadrícula de arena, diagonales y puntos de energía. */
    public static class ArenaFondo extends JPanel {
        public ArenaFondo() { setOpaque(true); setBackground(FONDO); }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D a=(Graphics2D)g.create();
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(),h=getHeight();
            a.setPaint(new GradientPaint(0,0,FONDO,w,h,new Color(12,13,34)));
            a.fillRect(0,0,w,h);
            a.setColor(new Color(69,109,157,15));
            for(int x=0;x<w;x+=35) a.drawLine(x,0,x,h);
            for(int y=0;y<h;y+=35) a.drawLine(0,y,w,y);
            a.setColor(new Color(57,215,248,45));
            a.setStroke(new BasicStroke(2f));
            a.drawLine(Math.max(0,w-230),0,w,230);
            a.drawLine(Math.max(0,w-165),0,w,165);
            a.setColor(new Color(145,100,255,40));
            a.fillOval(Math.max(0,w-330),-140,400,400);
            a.dispose();
        }
    }

    public static Icon icono(String tipo, int tamano, Color color) {
        return new Icon() {
            @Override public int getIconWidth() { return tamano; }
            @Override public int getIconHeight() { return tamano; }
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D a = (Graphics2D) g.create();
                a.translate(x, y);
                a.scale(tamano / 24.0, tamano / 24.0);
                a.setColor(color);
                a.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                switch (tipo) {
                    case "inicio" -> {
                        a.draw(new RoundRectangle2D.Double(2.5, 3, 8, 8, 2, 2));
                        a.draw(new RoundRectangle2D.Double(13.5, 3, 8, 5, 2, 2));
                        a.draw(new RoundRectangle2D.Double(2.5, 14, 8, 7, 2, 2));
                        a.draw(new RoundRectangle2D.Double(13.5, 11, 8, 10, 2, 2));
                    }
                    case "jugadores" -> {
                        a.drawOval(8, 2, 8, 8);
                        a.draw(new Arc2D.Double(4, 13, 16, 9, 0, 180, Arc2D.OPEN));
                        a.draw(new Arc2D.Double(0, 7, 8, 12, 93, 156, Arc2D.OPEN));
                    }
                    case "torneos", "copa" -> {
                        a.drawRoundRect(6, 3, 12, 12, 2, 2);
                        a.draw(new Arc2D.Double(2, 5, 8, 7, 95, 175, Arc2D.OPEN));
                        a.draw(new Arc2D.Double(14, 5, 8, 7, 270, 175, Arc2D.OPEN));
                        a.drawLine(12, 15, 12, 20); a.drawLine(7, 21, 17, 21);
                    }
                    case "inscripciones" -> {
                        a.drawRoundRect(4, 4, 15, 17, 2, 2);
                        a.drawLine(8, 9, 15, 9); a.drawLine(8, 14, 13, 14);
                        a.drawLine(16, 14, 16, 20); a.drawLine(13, 17, 19, 17);
                    }
                    case "partidos" -> {
                        a.drawRoundRect(2, 5, 20, 14, 5, 5);
                        a.drawLine(7, 10, 7, 15); a.drawLine(4, 12, 10, 12);
                        a.fillOval(15, 9, 3, 3); a.fillOval(17, 14, 3, 3);
                    }
                    case "clasificacion" -> {
                        a.drawLine(3, 21, 21, 21);
                        a.drawRoundRect(5, 12, 4, 9, 1, 1);
                        a.drawRoundRect(10, 5, 4, 16, 1, 1);
                        a.drawRoundRect(15, 9, 4, 12, 1, 1);
                    }
                    case "guardar" -> {
                        a.drawRoundRect(4, 3, 16, 18, 2, 2);
                        a.drawRect(8, 3, 8, 6); a.drawRoundRect(8, 13, 8, 8, 1, 1);
                    }
                    case "agregar" -> { a.drawOval(2, 2, 20, 20); a.drawLine(12, 7, 12, 17); a.drawLine(7, 12, 17, 12); }
                    case "siguiente" -> { a.drawLine(6, 12, 19, 12); a.drawLine(13, 6, 19, 12); a.drawLine(13, 18, 19, 12); }
                    default -> a.fillOval(5, 5, 14, 14);
                }
                a.dispose();
            }
        };
    }
}
