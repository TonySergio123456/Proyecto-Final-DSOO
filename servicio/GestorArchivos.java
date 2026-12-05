package servicio;

import modelo.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;

/** Guarda una copia recuperable del sistema y exporta archivos CSV legibles. */
public class GestorArchivos {
    private final Path archivo;

    public GestorArchivos(Path archivo) { this.archivo = archivo; }

    public DatosSistema cargar() throws IOException, ClassNotFoundException {
        if (Files.notExists(archivo)) return new DatosSistema();
        try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(archivo))) {
            Object obj = entrada.readObject();
            if (!(obj instanceof DatosSistema datos)) throw new IOException("El archivo no contiene datos del sistema");
            return datos;
        }
    }

    public void guardar(DatosSistema datos) throws IOException {
        Path dir = archivo.toAbsolutePath().getParent();
        Files.createDirectories(dir);
        Path temporal = Files.createTempFile(dir, "torneos-", ".tmp");
        try {
            try (ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(temporal))) {
                salida.writeObject(datos);
            }
            try {
                Files.move(temporal, archivo.toAbsolutePath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temporal, archivo.toAbsolutePath(), StandardCopyOption.REPLACE_EXISTING);
            }
        } finally { Files.deleteIfExists(temporal); }
        // Los CSV son reportes de consulta; para restaurar se usa sistema.dat.
        exportarCsv(datos, dir);
    }

    private String c(String valor) {
        return "\"" + (valor == null ? "" : valor).replace("\"", "\"\"") + "\"";
    }

    private void exportarCsv(DatosSistema datos, Path dir) throws IOException {
        StringBuilder jugadores = new StringBuilder("id,nombre,pais,nickname,posicion,edad\n");
        for (Jugador j : datos.getJugadores()) {
            jugadores.append(j.getIdParticipante()).append(',').append(c(j.getNombre())).append(',')
                    .append(c(j.getPais())).append(',').append(c(j.getNickname())).append(',')
                    .append(c(j.getPosicion())).append(',').append(j.getEdad()).append('\n');
        }
        Files.writeString(dir.resolve("jugadores.csv"), jugadores, StandardCharsets.UTF_8);

        StringBuilder torneos = new StringBuilder("id,nombre,videojuego,modalidad,formato,estado\n");
        StringBuilder partidas = new StringBuilder("torneo,ronda,partido,jugador_a,jugador_b,estado,puntos_a,puntos_b\n");
        for (Torneo t : datos.getTorneos()) {
            torneos.append(t.getIdTorneo()).append(',').append(c(t.getNombre())).append(',')
                    .append(c(t.getVideojuego().getNombre())).append(',').append(t.getModalidad()).append(',')
                    .append(t.getFormato()).append(',').append(t.getEstado()).append('\n');
            for (Ronda r : t.getRondas()) {
                for (Partido p : r.getPartidos()) {
                    partidas.append(t.getIdTorneo()).append(',').append(r.getNumero()).append(',')
                            .append(p.getIdPartido()).append(',').append(c(p.getParticipanteA().getNombre())).append(',')
                            .append(c(p.getParticipanteB().getNombre())).append(',').append(p.getEstado()).append(',');
                    if (p.getResultado() != null) partidas.append(p.getResultado().getPuntosA()).append(',').append(p.getResultado().getPuntosB());
                    else partidas.append(',');
                    partidas.append('\n');
                }
            }
        }
        Files.writeString(dir.resolve("torneos.csv"), torneos, StandardCharsets.UTF_8);
        Files.writeString(dir.resolve("partidas.csv"), partidas, StandardCharsets.UTF_8);
    }
}
