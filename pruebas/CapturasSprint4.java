package pruebas;

import interfaz.VentanaPrincipal;
import servicio.GestionAplicacion;
import modelo.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import java.nio.file.*;
import java.time.LocalDate;

/** Genera capturas auténticas de la ventana Swing usando datos temporales de demostración. */
public class CapturasSprint4 {
    public static void main(String[] args) throws Exception {
        if (GraphicsEnvironment.isHeadless()) throw new IllegalStateException("Se necesita un entorno gráfico");
        if (args.length == 0) throw new IllegalArgumentException("Indica la carpeta de salida para las capturas");
        Path salida = Path.of(args[0]);
        Files.createDirectories(salida);
        Path tmp = Files.createTempDirectory("sprint4-visual-");
        GestionAplicacion app = new GestionAplicacion(tmp.resolve("datos/sistema.dat"));
        app.registrarJugador("Ana", "Perú", "AnaPro", "Duelista", 20);
        app.registrarJugador("Luis", "Perú", "LuisFPS", "Centinela", 21);
        app.registrarJugador("María", "Perú", "MariaG", "Iniciadora", 19);
        app.registrarJugador("Pedro", "Perú", "PedroG", "Controlador", 20);
        Torneo t = app.crearTorneo("Copa Universitaria", "Valorant", "Shooter táctico", "Riot Games", 8,
                LocalDate.of(2026,12,6), LocalDate.of(2026,12,12));
        for (Jugador j : app.getJugadores()) app.inscribirJugador(t.getIdTorneo(),j.getIdParticipante());
        app.iniciarTorneo(t.getIdTorneo());
        Ronda s = app.generarRonda(t.getIdTorneo());
        app.registrarResultado(1,s.getPartidos().get(0).getIdPartido(),13,9);
        app.registrarResultado(1,s.getPartidos().get(1).getIdPartido(),10,13);
        Ronda f = app.generarRonda(t.getIdTorneo());
        app.registrarResultado(1,f.getPartidos().get(0).getIdPartido(),13,7);
        final VentanaPrincipal[] ventana = new VentanaPrincipal[1];
        SwingUtilities.invokeAndWait(() -> { ventana[0]=new VentanaPrincipal(app); ventana[0].setLocation(95,55); ventana[0].setVisible(true); });
        Thread.sleep(900);
        Robot robot = new Robot();
        tomar(robot, ventana[0], salida.resolve("sprint4_inicio.png"));
        SwingUtilities.invokeAndWait(() -> ventana[0].mostrarPestaña(4));
        Thread.sleep(400);
        tomar(robot, ventana[0], salida.resolve("sprint4_partidos.png"));
        SwingUtilities.invokeAndWait(() -> ventana[0].mostrarPestaña(5));
        Thread.sleep(400);
        tomar(robot, ventana[0], salida.resolve("sprint4_clasificacion.png"));
        SwingUtilities.invokeAndWait(()->ventana[0].dispose());
        System.out.println("3 capturas obtenidas en " + salida.toAbsolutePath());
        System.exit(0);
    }
    private static void tomar(Robot robot, VentanaPrincipal ventana, Path destino) throws Exception {
        Rectangle b = ventana.getBounds();
        BufferedImage img = robot.createScreenCapture(b);
        ImageIO.write(img, "png", destino.toFile());
    }
}
