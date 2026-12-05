package servicio;

import enums.*;
import modelo.*;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/** Operaciones del sistema que utilizan tanto la interfaz gráfica como las pruebas. */
public class GestionAplicacion {
    private final DatosSistema datos;
    private final GestorArchivos archivos;

    public GestionAplicacion(Path archivoDatos) throws IOException, ClassNotFoundException {
        archivos = new GestorArchivos(archivoDatos);
        datos = archivos.cargar();
    }

    public DatosSistema getDatos() { return datos; }
    public List<Jugador> getJugadores() { return datos.getJugadores(); }
    public List<Torneo> getTorneos() { return datos.getTorneos(); }
    public Torneo buscarTorneo(int id) { return datos.buscarTorneo(id); }
    public void guardar() throws IOException { archivos.guardar(datos); }

    public Jugador registrarJugador(String nombre, String pais, String nickname, String rol, int edad) throws IOException {
        Jugador j = datos.agregarJugador(nombre, pais, nickname, rol, edad);
        guardar();
        return j;
    }

    public Torneo crearTorneo(String nombre, String videojuego, String genero, String desarrolladora,
                              int cupos, LocalDate inicio, LocalDate fin) throws IOException {
        int id = datos.siguienteIdTorneo();
        Videojuego juego = new Videojuego(id, videojuego, genero, desarrolladora);
        Torneo torneo = new GestionTorneos(datos.getAdministrador()).crearTorneo(
                id, nombre, inicio, fin, cupos, Modalidad.INDIVIDUAL, FormatoTorneo.ELIMINACION_DIRECTA, juego);
        guardar();
        return torneo;
    }

    public void inscribirJugador(int idTorneo, int idJugador) throws IOException {
        Torneo t = datos.buscarTorneo(idTorneo);
        Jugador j = datos.buscarJugador(idJugador);
        Inscripcion i = new Inscripcion(datos.siguienteIdInscripcion(), j, t);
        new GestionInscripciones().registrar(i);
        i.confirmar();
        guardar();
    }

    public void iniciarTorneo(int id) throws IOException {
        datos.buscarTorneo(id).iniciarTorneo();
        guardar();
    }

    public Ronda generarRonda(int id) throws IOException {
        Ronda ronda = datos.buscarTorneo(id).generarCalendario();
        guardar();
        return ronda;
    }

    public Partido buscarPartido(Torneo torneo, int idPartido) {
        return torneo.getRondas().stream().flatMap(r -> r.getPartidos().stream())
                .filter(p -> p.getIdPartido() == idPartido).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el partido"));
    }

    public String registrarResultado(int idTorneo, int idPartido, int puntosA, int puntosB) throws IOException {
        if (puntosA < 0 || puntosB < 0 || puntosA == puntosB)
            throw new IllegalArgumentException("Ingresa puntos no negativos y sin empate");
        Torneo t = datos.buscarTorneo(idTorneo);
        if (t.getEstado() != EstadoTorneo.EN_CURSO)
            throw new IllegalStateException("El torneo no está en curso");
        Partido p = buscarPartido(t, idPartido);
        if (p.getEstado() != EstadoPartido.PROGRAMADO)
            throw new IllegalStateException("El partido ya está iniciado o finalizado");
        p.iniciarPartido();
        p.registrarResultado(new Resultado(datos.siguienteIdResultado(), puntosA, puntosB));
        p.finalizarPartido();
        t.actualizarClasificacion();
        Ronda ultima = t.getRondas().get(t.getRondas().size() - 1);
        if (ultima.verificarEliminacion() && ultima.avanzarParticipantes().size() == 1) t.finalizarTorneo();
        guardar();
        return p.obtenerGanador().getNombre();
    }
}
