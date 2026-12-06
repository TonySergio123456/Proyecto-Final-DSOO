import interfaz.Estilos;
import interfaz.VentanaPrincipal;
import servicio.GestionAplicacion;

import javax.swing.*;
import java.awt.GraphicsEnvironment;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && "--consola".equalsIgnoreCase(args[0])) {
            new MenuConsola().iniciar();
            return;
        }
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("No hay entorno gráfico. Ejecuta: java Main --consola");
            return;
        }

        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            try {
                Estilos.inicializar();
                GestionAplicacion gestion = new GestionAplicacion(Path.of("datos", "sistema.dat"));
                new VentanaPrincipal(gestion).setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null,
                        "No se pudieron leer los datos: " + ex.getMessage() +
                        "\nPara protegerlos, no se iniciará una base vacía.",
                        "Error al iniciar", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
