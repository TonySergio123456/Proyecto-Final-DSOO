import enums.*;
import modelo.*;
import servicio.*;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/** Menú del Sprint 3: permite administrar torneos sin cambiar el código. */
public class MenuConsola {
    private final Scanner teclado = new Scanner(System.in);
    private final GestorArchivos archivos = new GestorArchivos(Path.of("datos", "sistema.dat"));
    private DatosSistema datos;

    public void iniciar() {
        try {
            datos = archivos.cargar();
            System.out.println("Datos cargados: " + datos.getJugadores().size() + " jugadores y " + datos.getTorneos().size() + " torneos.");
        } catch (IOException | ClassNotFoundException ex) {
            System.out.println("No se pudieron cargar los datos existentes: " + ex.getMessage());
            System.out.println("No se iniciará un sistema vacío para evitar sobrescribir información.");
            return;
        }
        while (true) {
            mostrarMenu();
            int opcion = numero("Opción: ");
            if (opcion == 0) {
                guardarCambios();
                System.out.println("Programa cerrado.");
                break;
            }
            try {
                switch (opcion) {
                    case 1 -> registrarJugador();
                    case 2 -> mostrarJugadores();
                    case 3 -> crearTorneo();
                    case 4 -> mostrarTorneos();
                    case 5 -> inscribirJugador();
                    case 6 -> iniciarTorneo();
                    case 7 -> generarRonda();
                    case 8 -> mostrarPartidos();
                    case 9 -> registrarResultado();
                    case 10 -> mostrarClasificacion();
                    case 11 -> guardarCambios();
                    default -> System.out.println("Opción fuera del menú.");
                }
            } catch (IllegalArgumentException | IllegalStateException | UnsupportedOperationException ex) {
                System.out.println("Aviso: " + ex.getMessage());
            }
        }
    }

    private void mostrarMenu() {
        System.out.println("\n========== SISTEMA DE TORNEOS ==========\n" +
                "1. Registrar jugador\n" +
                "2. Ver jugadores\n" +
                "3. Crear torneo\n" +
                "4. Ver torneos\n" +
                "5. Inscribir jugador\n" +
                "6. Iniciar torneo\n" +
                "7. Generar siguiente ronda\n" +
                "8. Ver enfrentamientos\n" +
                "9. Registrar resultado\n" +
                "10. Ver clasificación\n" +
                "11. Guardar datos\n" +
                "0. Guardar y salir");
    }

    private String texto(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            if (!teclado.hasNextLine()) {
                System.out.println("\nFin de entrada. Se cierra el programa.");
                guardarCambios();
                System.exit(0);
            }
            String s = teclado.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("Debes escribir un valor.");
        }
    }
    private int numero(String mensaje) {
        while (true) {
            try { return Integer.parseInt(texto(mensaje)); }
            catch (NumberFormatException ex) { System.out.println("Escribe un número entero válido."); }
        }
    }
    private int positivo(String mensaje) {
        int n;
        do { n = numero(mensaje); if (n < 1) System.out.println("El número debe ser positivo."); } while (n < 1);
        return n;
    }
    private int noNegativo(String mensaje) {
        int n;
        do { n = numero(mensaje); if (n < 0) System.out.println("No se permiten negativos."); } while (n < 0);
        return n;
    }
    private LocalDate fecha(String mensaje) {
        while (true) {
            try { return LocalDate.parse(texto(mensaje + " (AAAA-MM-DD): ")); }
            catch (DateTimeParseException ex) { System.out.println("Formato de fecha incorrecto. Ejemplo: 2026-12-10."); }
        }
    }
    private Torneo torneo() { return datos.buscarTorneo(positivo("ID del torneo: ")); }
    private void guardarCambios() {
        try { archivos.guardar(datos); System.out.println("Información guardada en datos/sistema.dat y exportada a CSV."); }
        catch (IOException ex) { System.out.println("ERROR al guardar. Revisa permisos y espacio disponible: " + ex.getMessage()); }
    }
    private void registrarJugador() {
        String nombre = texto("Nombre: ");
        String pais = texto("País: ");
        String nickname = texto("Nickname: ");
        String posicion = texto("Rol o posición: ");
        int edad = noNegativo("Edad: ");
        Jugador j = datos.agregarJugador(nombre, pais, nickname, posicion, edad);
        System.out.println("Jugador registrado con ID " + j.getIdParticipante());
        guardarCambios();
    }
    private void mostrarJugadores() {
        if (datos.getJugadores().isEmpty()) { System.out.println("No hay jugadores registrados."); return; }
        for (Jugador j : datos.getJugadores()) System.out.println(j.consultarDatos() + " | " + j.consultarEstadisticas());
    }
    private void crearTorneo() {
        String nombre = texto("Nombre del torneo: ");
        String videojuego = texto("Nombre del videojuego: ");
        String genero = texto("Género del videojuego: ");
        String desarrolladora = texto("Desarrolladora: ");
        int cupos = positivo("Máximo de participantes (mínimo 2): ");
        LocalDate inicio = fecha("Fecha de inicio");
        LocalDate fin = fecha("Fecha de fin");
        int id = datos.siguienteIdTorneo();
        Videojuego juego = new Videojuego(id, videojuego, genero, desarrolladora);
        Torneo t = new GestionTorneos(datos.getAdministrador()).crearTorneo(id, nombre, inicio, fin,
                cupos, Modalidad.INDIVIDUAL, FormatoTorneo.ELIMINACION_DIRECTA, juego);
        System.out.println("Nuevo torneo ID " + t.getIdTorneo() + " (eliminación directa individual).");
        guardarCambios();
    }
    private void mostrarTorneos() {
        if (datos.getTorneos().isEmpty()) { System.out.println("No hay torneos registrados."); return; }
        for (Torneo t : datos.getTorneos()) {
            System.out.println(t.getIdTorneo() + " | " + t.getNombre() + " | " + t.getVideojuego().getNombre() +
                    " | Estado: " + t.getEstado() + " | Inscritos: " + t.getParticipantesConfirmados().size());
            if (t.getEstado() == EstadoTorneo.FINALIZADO) System.out.println("  Campeón: " + t.obtenerCampeon().getNombre());
        }
    }
    private void inscribirJugador() {
        Torneo t = torneo();
        mostrarJugadores();
        Jugador j = datos.buscarJugador(positivo("ID del jugador: "));
        Inscripcion i = new Inscripcion(datos.siguienteIdInscripcion(), j, t);
        new GestionInscripciones().registrar(i);
        i.confirmar();
        System.out.println("Inscripción confirmada: " + j.getNickname() + " en " + t.getNombre());
        guardarCambios();
    }
    private void iniciarTorneo() {
        Torneo t = torneo();
        t.iniciarTorneo();
        System.out.println("Torneo iniciado: " + t.getNombre());
        guardarCambios();
    }
    private void generarRonda() {
        Torneo t = torneo();
        Ronda r = t.generarCalendario();
        System.out.println("Ronda " + r.getNumero() + " generada:");
        listarPartidos(r.getPartidos());
        guardarCambios();
    }
    private void listarPartidos(List<Partido> partidos) {
        for (Partido p : partidos) {
            String marcador = p.getResultado() == null ? "" :
                    " | " + p.getResultado().getPuntosA() + "-" + p.getResultado().getPuntosB();
            System.out.println("  Partido " + p.getIdPartido() + ": " + p.getParticipanteA().getNombre() +
                    " vs " + p.getParticipanteB().getNombre() + " | " + p.getEstado() + marcador);
        }
    }
    private void mostrarPartidos() {
        Torneo t = torneo();
        if (t.getRondas().isEmpty()) { System.out.println("No se generaron rondas."); return; }
        for (Ronda r : t.getRondas()) {
            System.out.println("Ronda " + r.getNumero() + ":");
            listarPartidos(r.getPartidos());
        }
    }
    private void registrarResultado() {
        Torneo t = torneo();
        if (t.getEstado() != EstadoTorneo.EN_CURSO) { System.out.println("El torneo no está en curso."); return; }
        mostrarPartidosDe(t);
        int id = positivo("ID del partido a finalizar: ");
        Partido p = t.getRondas().stream().flatMap(r -> r.getPartidos().stream())
                .filter(partido -> partido.getIdPartido() == id).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No se encontró ese partido"));
        if (p.getEstado() != EstadoPartido.PROGRAMADO) throw new IllegalStateException("Este partido ya fue iniciado o finalizado");
        int a = noNegativo("Puntos de " + p.getParticipanteA().getNombre() + ": ");
        int b = noNegativo("Puntos de " + p.getParticipanteB().getNombre() + ": ");
        if (a == b) { System.out.println("No se admiten empates. No se registró el resultado."); return; }
        p.iniciarPartido();
        p.registrarResultado(new Resultado(datos.siguienteIdResultado(), a, b));
        p.finalizarPartido();
        t.actualizarClasificacion();
        System.out.println("Ganador del partido: " + p.obtenerGanador().getNombre());
        Ronda ultima = t.getRondas().get(t.getRondas().size()-1);
        if (ultima.verificarEliminacion()) {
            if (ultima.avanzarParticipantes().size() == 1) {
                t.finalizarTorneo();
                System.out.println("TORNEO FINALIZADO. Campeón: " + t.obtenerCampeon().getNombre());
            } else System.out.println("La ronda terminó. Genera la siguiente ronda desde el menú (opción 7).");
        }
        guardarCambios();
    }
    private void mostrarPartidosDe(Torneo t) {
        if (t.getRondas().isEmpty()) { System.out.println("Primero genera una ronda (opción 7)."); return; }
        listarPartidos(t.getRondas().get(t.getRondas().size()-1).getPartidos());
    }
    private void mostrarClasificacion() {
        Torneo t = torneo();
        System.out.println(t.getClasificacion().mostrarClasificacion());
        if (t.getEstado() == EstadoTorneo.FINALIZADO) System.out.println("Campeón: " + t.obtenerCampeon().getNombre());
    }
}
