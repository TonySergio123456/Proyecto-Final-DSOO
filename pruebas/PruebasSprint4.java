package pruebas;

import enums.*;
import modelo.*;
import servicio.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.Comparator;

/** Pruebas de la lógica utilizada por la nueva interfaz Swing del Sprint 4. */
public class PruebasSprint4 {
    private static int aprobadas = 0;
    private static void comprobar(boolean ok, String descripcion) {
        if (!ok) throw new AssertionError("FALLÓ: " + descripcion);
        aprobadas++;
        System.out.println("[OK] " + descripcion);
    }
    private static boolean errorEsperado(Runnable r) {
        try { r.run(); return false; }
        catch (IllegalStateException | IllegalArgumentException ex) { return true; }
    }
    public static void main(String[] args) throws Exception {
        Path temp = Files.createTempDirectory("sistema-torneos-s4-");
        try {
            Path ruta = temp.resolve("datos").resolve("sistema.dat");
            GestionAplicacion app = new GestionAplicacion(ruta);
            comprobar(app.getJugadores().isEmpty() && app.getTorneos().isEmpty(), "Inicio sin registros predefinidos");
            Jugador ana = app.registrarJugador("Ana", "Perú", "AnaPro", "Duelista", 20);
            app.registrarJugador("Luis", "Perú", "LuisFPS", "Centinela", 21);
            app.registrarJugador("María", "Perú", "MariaG", "Iniciadora", 19);
            app.registrarJugador("Pedro", "Perú", "PedroG", "Controlador", 20);
            comprobar(app.getJugadores().size() == 4 && ana.getIdParticipante() == 1, "Registro de cuatro jugadores desde el servicio");
            comprobar(errorEsperado(() -> { try {app.registrarJugador("Otra", "Perú", "anapro", "Rol", 18);} catch (java.io.IOException e) {throw new RuntimeException(e);} }),
                    "Validación de nickname duplicado");
            Torneo t = app.crearTorneo("Copa Sprint 4", "Valorant", "Shooter", "Riot Games", 8,
                    LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 12));
            comprobar(t.getIdTorneo() == 1 && t.getEstado() == EstadoTorneo.PENDIENTE, "Creación de torneo desde servicio");
            for (Jugador j : app.getJugadores()) app.inscribirJugador(t.getIdTorneo(), j.getIdParticipante());
            comprobar(t.getParticipantesConfirmados().size() == 4, "Cuatro inscripciones confirmadas");
            comprobar(errorEsperado(() -> { try {app.inscribirJugador(t.getIdTorneo(), ana.getIdParticipante());} catch (java.io.IOException e) {throw new RuntimeException(e);} }),
                    "Rechazo de inscripción repetida");
            app.iniciarTorneo(t.getIdTorneo());
            comprobar(t.getEstado() == EstadoTorneo.EN_CURSO, "Inicio de torneo desde servicio");
            Ronda semifinal = app.generarRonda(t.getIdTorneo());
            comprobar(semifinal.getPartidos().size() == 2, "Creación de dos semifinales");
            Partido p1 = semifinal.getPartidos().get(0), p2 = semifinal.getPartidos().get(1);
            comprobar(errorEsperado(() -> { try {app.registrarResultado(1,p1.getIdPartido(),4,4);} catch (java.io.IOException e) {throw new RuntimeException(e);} }),
                    "Rechazo de marcador empatado");
            comprobar("Ana".equals(app.registrarResultado(1, p1.getIdPartido(), 13, 9)), "Registro de ganador de semifinal 1");
            app.registrarResultado(1, p2.getIdPartido(), 10, 13);
            comprobar(t.getEstado() == EstadoTorneo.EN_CURSO, "Torneo continúa después de semifinales");
            Ronda finalRonda = app.generarRonda(1);
            comprobar(finalRonda.getPartidos().size() == 1, "Generación de la final");
            String ganador = app.registrarResultado(1, finalRonda.getPartidos().get(0).getIdPartido(), 13, 7);
            comprobar("Ana".equals(ganador) && t.getEstado() == EstadoTorneo.FINALIZADO,
                    "Final y campeonato automáticos");
            comprobar(t.getClasificacion().getEntradas().size() == 4 &&
                    t.getClasificacion().getEntradas().get(0).getVictorias() == 2,
                    "Clasificación calculada después de los resultados");
            comprobar(Files.exists(ruta) && Files.exists(temp.resolve("datos/jugadores.csv")) &&
                    Files.exists(temp.resolve("datos/partidas.csv")), "Guardado automático y exportación CSV");
            GestionAplicacion recargada = new GestionAplicacion(ruta);
            comprobar(recargada.getJugadores().size() == 4 && recargada.getTorneos().size() == 1,
                    "Jugadores y torneos recuperados al reiniciar");
            comprobar("Ana".equals(recargada.buscarTorneo(1).obtenerCampeon().getNombre()) &&
                    recargada.buscarTorneo(1).getRondas().size() == 2, "Rondas, resultados y campeón recuperados");
            comprobar(recargada.getDatos().siguienteIdJugador() == 5, "IDs conservados después de la carga");
            System.out.println("\nTOTAL SPRINT 4: " + aprobadas + " verificaciones correctas");
        } finally {
            try (var files = Files.walk(temp)) {
                files.sorted(Comparator.reverseOrder()).forEach(p -> {try {Files.deleteIfExists(p);} catch (Exception ignored) {}});
            }
        }
    }
}
