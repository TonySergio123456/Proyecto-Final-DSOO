package servicio;

import modelo.Administrador;
import modelo.Jugador;
import modelo.Torneo;
import modelo.Inscripcion;
import modelo.Resultado;
import modelo.Ronda;
import modelo.Partido;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Mantiene las listas de la aplicación durante su ejecución. */
public class DatosSistema implements Serializable {
    private static final long serialVersionUID = 1L;
    private final Administrador administrador = new Administrador(1, "Administrador local", "local@ejemplo.com", "sinLogin");
    private final List<Jugador> jugadores = new ArrayList<>();

    public Administrador getAdministrador() { return administrador; }
    public List<Jugador> getJugadores() { return Collections.unmodifiableList(jugadores); }
    public List<Torneo> getTorneos() { return administrador.getTorneos(); }

    public Jugador agregarJugador(String nombre, String pais, String nickname, String posicion, int edad) {
        if (jugadores.stream().anyMatch(j -> j.getNickname().equalsIgnoreCase(nickname.trim())))
            throw new IllegalArgumentException("Ya existe un jugador con ese nickname");
        Jugador j = new Jugador(siguienteIdJugador(), nombre, pais, nickname, posicion, edad);
        jugadores.add(j);
        return j;
    }
    public Jugador buscarJugador(int id) {
        return jugadores.stream().filter(j -> j.getIdParticipante() == id).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No existe un jugador con ese ID"));
    }
    public Torneo buscarTorneo(int id) {
        return getTorneos().stream().filter(t -> t.getIdTorneo() == id).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No existe un torneo con ese ID"));
    }
    public int siguienteIdJugador() {
        return jugadores.stream().mapToInt(Jugador::getIdParticipante).max().orElse(0) + 1;
    }
    public int siguienteIdTorneo() {
        return getTorneos().stream().mapToInt(Torneo::getIdTorneo).max().orElse(0) + 1;
    }
    public int siguienteIdInscripcion() {
        return getTorneos().stream().flatMap(t -> t.getInscripciones().stream())
                .mapToInt(Inscripcion::getIdInscripcion).max().orElse(0) + 1;
    }
    public int siguienteIdResultado() {
        return getTorneos().stream().flatMap(t -> t.getRondas().stream()).flatMap(r -> r.getPartidos().stream())
                .map(Partido::getResultado).filter(r -> r != null)
                .mapToInt(Resultado::getIdResultado).max().orElse(0) + 1;
    }
}
