package pruebas;

import enums.*;
import modelo.*;
import servicio.*;
import java.nio.file.*;
import java.time.LocalDate;

/** Verifica interacción lógica, guardado y carga de datos sin necesitar JUnit. */
public class PruebasSprint3 {
    private static int correctas = 0;
    private static void verificar(boolean ok, String mensaje) {
        if (!ok) throw new AssertionError(mensaje);
        correctas++;
        System.out.println("[OK] " + mensaje);
    }
    public static void main(String[] args) throws Exception {
        Path carpeta = Files.createTempDirectory("sprint3-pruebas-");
        try {
            GestorArchivos archivos = new GestorArchivos(carpeta.resolve("sistema.dat"));
            DatosSistema datos = archivos.cargar();
            verificar(datos.getJugadores().isEmpty(), "Sistema nuevo sin datos precargados");
            Jugador ana = datos.agregarJugador("Ana", "Perú", "AnaPro", "Duelista", 20);
            Jugador luis = datos.agregarJugador("Luis", "Perú", "LuisFPS", "Centinela", 21);
            verificar(datos.getJugadores().size() == 2 && datos.buscarJugador(2) == luis, "Registro de jugadores con IDs");
            boolean duplicado = false;
            try { datos.agregarJugador("Otra Ana", "Perú", "anapro", "Duelista", 18); }
            catch (IllegalArgumentException e) { duplicado = true; }
            verificar(duplicado, "Rechazo de nickname repetido");
            Videojuego juego = new Videojuego(1, "Valorant", "Shooter", "Riot Games");
            Torneo torneo = new GestionTorneos(datos.getAdministrador()).crearTorneo(1, "Copa Sprint 3",
                    LocalDate.of(2026,12,1), LocalDate.of(2026,12,10), 8,
                    Modalidad.INDIVIDUAL, FormatoTorneo.ELIMINACION_DIRECTA, juego);
            verificar(datos.buscarTorneo(1) == torneo, "Creación y consulta de torneo");
            for (Jugador j : datos.getJugadores()) {
                Inscripcion ins = new Inscripcion(datos.siguienteIdInscripcion(), j, torneo);
                ins.registrar(); ins.confirmar();
            }
            verificar(torneo.getParticipantesConfirmados().size()==2, "Inscripciones confirmadas");
            torneo.iniciarTorneo();
            Partido partido = torneo.generarCalendario().getPartidos().get(0);
            partido.iniciarPartido();
            partido.registrarResultado(new Resultado(datos.siguienteIdResultado(), 13, 9));
            partido.finalizarPartido();
            torneo.finalizarTorneo();
            verificar("Ana".equals(torneo.obtenerCampeon().getNombre()), "Partido y campeón calculados");
            archivos.guardar(datos);
            verificar(Files.size(carpeta.resolve("sistema.dat")) > 0, "Archivo recuperable creado");
            verificar(Files.readString(carpeta.resolve("jugadores.csv")).contains("AnaPro") &&
                    Files.readString(carpeta.resolve("partidas.csv")).contains("13,9"), "Exportación CSV legible");
            DatosSistema recargado = archivos.cargar();
            verificar(recargado.getJugadores().size()==2 &&
                    "Ana".equals(recargado.buscarTorneo(1).obtenerCampeon().getNombre()),
                    "Recuperación de jugadores, torneo y campeón");
            verificar(recargado.siguienteIdJugador()==3 && recargado.siguienteIdResultado()==2,
                    "Continuación de identificadores tras cargar");
            System.out.println("\nTOTAL SPRINT 3: " + correctas + " verificaciones correctas");
        } finally {
            try (var stream=Files.walk(carpeta)) {
                stream.sorted(java.util.Comparator.reverseOrder()).forEach(p -> {
                    try { Files.deleteIfExists(p); } catch (Exception ignored) {}
                });
            }
        }
    }
}
