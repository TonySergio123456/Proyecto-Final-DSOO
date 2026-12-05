package interfaz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Colores y componentes básicos de la interfaz. */
public final class Estilos {
    private Estilos() {}
    public static final Color AZUL = new Color(25, 45, 75);
    public static final Color AZUL_CLARO = new Color(37, 74, 123);
    public static final Color VERDE = new Color(21, 139, 123);
    public static final Color FONDO = new Color(246, 248, 252);
    public static final Color BORDE = new Color(226, 231, 238);
    public static final Color TEXTO = new Color(39, 50, 65);
    public static final Color GRIS = new Color(108, 122, 139);

    public static void inicializar() {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        UIManager.put("OptionPane.messageFont", new Font("SansSerif", Font.PLAIN, 13));
        UIManager.put("OptionPane.buttonFont", new Font("SansSerif", Font.BOLD, 12));
    }
    public static JLabel titulo(String texto, int tamaño) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("SansSerif", Font.BOLD, tamaño));
        l.setForeground(AZUL);
        return l;
    }
    public static JLabel texto(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("SansSerif", Font.PLAIN, 13));
        l.setForeground(GRIS);
        return l;
    }
    public static JButton boton(String texto, boolean principal) {
        JButton b = new JButton(texto);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorder(new EmptyBorder(11, 17, 11, 17));
        b.setBackground(principal ? VERDE : new Color(231, 238, 247));
        b.setForeground(principal ? Color.WHITE : AZUL);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
    public static JPanel tarjeta() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE), new EmptyBorder(16, 18, 16, 18)));
        return p;
    }
}
