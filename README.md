# Sistema de Gestión de Torneos de Videojuegos

Proyecto final del curso **Desarrollo de Software Orientado a Objetos**, desarrollado en Java a partir de un diagrama de clases UML. La versión del **Sprint 4** incorpora una interfaz gráfica de escritorio con **Java Swing**, pero también permite seguir utilizando el menú de consola del Sprint 3.

## Información del trabajo

| Dato | Información |
|---|---|
| Universidad | Universidad Nacional de San Agustín de Arequipa (UNSA) |
| Curso | Desarrollo de Software Orientado a Objetos |
| Estudiante | Tony Sergio Palomino Frisancho |
| Rol | Líder y único integrante |
| Lenguaje | Java 17 o superior |
| Librerías externas | No se necesitan |
| Base de datos | No se requiere; los datos se guardan en archivos locales |

## ¿Qué hace la aplicación?

La aplicación administra torneos individuales de videojuegos con **eliminación directa**. Permite:

- Registrar jugadores, con nombre, país, nickname, rol y edad.
- Crear torneos indicando videojuego, fechas y capacidad.
- Inscribir jugadores, validar duplicados y controlar los cupos disponibles.
- Iniciar torneos y generar semifinales, finales y otras rondas.
- Consultar los enfrentamientos e introducir los marcadores de cada partida.
- Impedir resultados empatados, determinar los ganadores y calcular clasificaciones.
- Mostrar el campeón cuando finaliza la competición.
- Guardar y recuperar información al cerrar y volver a abrir el programa.
- Exportar listados de jugadores, torneos y partidos en CSV.

Las operaciones se realizan desde un menú lateral con seis secciones: **Inicio, Jugadores, Torneos, Inscripciones, Partidos y Clasificación**.

> **Alcance:** actualmente se gestionan torneos **individuales de eliminación directa**. El modelo incluye la clase `Equipo`, pero la gestión de equipos y la doble eliminación todavía no están disponibles en la interfaz.

## Cómo ejecutar en Windows

**Requisito:** tener instalado **JDK 17 o superior**. Compruébalo con:

```powershell
java -version
javac -version
```

### Forma sencilla

1. Descarga el repositorio como ZIP desde GitHub y **descomprímelo**.
2. Abre la carpeta que contiene `Main.java`.
3. Haz doble clic en **`ejecutar.bat`**.
4. Se compilarán los archivos y se abrirá la ventana del Sistema de Torneos.

### Desde VS Code o PowerShell

Abre la terminal en la carpeta principal y ejecuta:

```powershell
javac -encoding UTF-8 -d . (Get-ChildItem -Recurse -Filter *.java).FullName
java Main
```

**Importante:** debes ejecutar los comandos desde la carpeta donde está `Main.java`.

### ¿Quieres usar el menú antiguo?

Se conserva la versión interactiva de consola del Sprint 3:

```powershell
java Main --consola
```

También puedes utilizar `ejecutar_consola.bat` en Windows. **Ambos modos utilizan los mismos datos**.

## Cómo usar la interfaz

1. En **Jugadores**, pulsa `+ Registrar jugador` y completa el formulario. Registra al menos dos jugadores.
2. En **Torneos**, pulsa `Nuevo torneo`. Indica el videojuego, los cupos y las fechas.
3. En **Inscripciones**, selecciona el torneo y el jugador, y pulsa `Confirmar inscripción` para cada participante.
4. Vuelve a **Torneos**, selecciona el torneo en la tabla y pulsa `Iniciar torneo`.
5. Con el torneo seleccionado, pulsa `Generar ronda`.
6. En **Partidos**, selecciona un partido de la tabla y pulsa `Registrar resultado`. Escribe los puntos de cada participante.
7. Cuando se completen todos los partidos de una ronda y queden más de un participante, pulsa `Siguiente ronda`.
8. En **Clasificación**, selecciona el torneo para ver la tabla y, cuando esté terminado, al campeón.

Los cambios se guardan automáticamente tras cada operación. También existe el botón **Guardar cambios** en la esquina superior derecha.

## Organización

```text
Proyecto-Final-DSOO/
├── Main.java                   # Abre Swing; --consola mantiene el menú del Sprint 3
├── MenuConsola.java            # Menú antiguo en consola
├── interfaz/
│   ├── VentanaPrincipal.java   # Diseño con menú lateral, formularios y tablas
│   └── Estilos.java            # Colores, botones, tarjetas e iconos
├── modelo/                     # Clases del UML
├── enums/                      # Enumeraciones
├── servicio/
│   ├── GestionAplicacion.java  # Une interfaz y lógica
│   ├── DatosSistema.java       # Datos en memoria
│   ├── GestorArchivos.java     # Guardado/carga y CSV
│   ├── GestionTorneos.java
│   └── GestionInscripciones.java
├── pruebas/
│   ├── DemoSprint1.java
│   ├── PruebasSprint2.java
│   ├── PruebasSprint3.java
│   ├── PruebasSprint4.java
│   └── CapturasSprint4.java
├── evidencias/                 # UML e imágenes reales de pruebas e interfaz
├── datos/                      # Datos locales; no deben subirse a GitHub
├── ejecutar.bat                # Versión gráfica (Windows)
├── ejecutar_consola.bat        # Versión consola (Windows)
├── .gitignore
└── README.md
```

## Guardado de datos

Los datos se guardan en `datos/sistema.dat`, utilizando serialización Java. La carpeta también contiene los archivos `jugadores.csv`, `torneos.csv` y `partidas.csv`, que sirven como reportes legibles.

**No modifiques `sistema.dat` manualmente ni utilices archivos `.dat` desconocidos.** Se recomienda hacer una copia de seguridad si hay información importante. Los archivos de datos generados por el usuario no se incluyen en el repositorio.

El Sprint 4 sigue usando el sistema de guardado del Sprint 3, por lo que **puedes conservar la carpeta `datos`** de la versión anterior cuando actualices el código.

## Pruebas de funcionamiento

Después de compilar, puedes ejecutar:

```powershell
java pruebas.DemoSprint1
java pruebas.PruebasSprint2
java pruebas.PruebasSprint3
java pruebas.PruebasSprint4
```

Resultados obtenidos durante la preparación de esta versión:

| Pruebas | Resultado |
|---|---|
| Sprint 2 | 7 verificaciones correctas |
| Sprint 3 | 10 verificaciones correctas |
| Sprint 4 | 18 verificaciones correctas |

Las pruebas del Sprint 4 verifican las operaciones utilizadas por la interfaz: registros, validaciones, torneos, inscripciones, rondas, resultados, clasificación y recuperación de información. Se realizaron además pruebas de apertura y captura de la ventana Swing en un entorno gráfico.

## Evolución del proyecto

- **Sprint 1:** creación de las clases Java según el UML y demostración inicial.
- **Sprint 2:** torneo de cuatro jugadores, validaciones, semifinales, final, clasificación y estructura organizada en paquetes.
- **Sprint 3:** registro interactivo en consola, guardado automático y lectura de datos.
- **Sprint 4:** interfaz gráfica Swing, formularios, tablas y operaciones conectadas con la lógica del Sprint 3.
- **Mejora visual final:** tema gamer Arena // Esports Control con colores neón, paneles estilo HUD, botones angulares, estadísticas destacadas, ranking con posiciones especiales y estados vacíos; se conserva la lógica del sistema.

## Tema gamer de la interfaz

La interfaz tiene una estética de **centro de control de esports**: fondo azul casi negro, líneas de cuadrícula, acentos cian y violeta, tarjetas con esquinas recortadas, indicadores y una pantalla de inicio con un emblema de enfrentamiento «VS». Se puede navegar por las mismas seis secciones desde el menú lateral.

La clasificación destaca los tres primeros puestos con colores diferentes y el sistema muestra una indicación cuando todavía no hay jugadores, torneos o resultados registrados. Los formularios también utilizan el tema oscuro. El diseño está hecho en **Java Swing / Java2D**; no necesita descargar imágenes, temas ni bibliotecas adicionales para funcionar.

**Las capturas muestran datos de demostración**, no datos que aparezcan automáticamente en cada instalación. Al iniciar por primera vez, primero debes registrar jugadores y crear torneos.

## Capturas reales de la versión gamer

**Centro de operaciones**

![Inicio del tema gamer](evidencias/sprint4_inicio.png)

**Jugadores y registros**

![Tabla de jugadores](evidencias/gamer_jugadores.png)

**Partidas y marcadores**

![Centro de partidas](evidencias/sprint4_partidos.png)

**Clasificación**

![Clasificación de jugadores](evidencias/sprint4_clasificacion.png)

**Diseño de formulario**

![Formulario de registro](evidencias/gamer_formulario.png)

## Diagramas

**Esquema de organización del Sprint 4**

![Arquitectura Sprint 4](evidencias/arquitectura_sprint4.png)

**Diagrama UML original**

![UML original](evidencias/diagrama_uml.png)

## Pendientes y limitaciones

- Las opciones gráficas disponibles se concentran en torneos individuales de eliminación directa.
- La doble eliminación no está implementada.
- No existe registro o autenticación de usuarios.
- Los datos se guardan en archivos locales, no en un servidor o una base de datos externa.
- Los equipos aparecen en el modelo UML, pero todavía no pueden administrarse desde las pantallas.

## Integrante

**Tony Sergio Palomino Frisancho** — estudiante de primer año, segundo semestre.
