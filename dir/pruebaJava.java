import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Sistema integral de gestión de notas y rendimiento de alumnos.
 * Este programa reúne en un único ejemplo ejecutable todos los conceptos del manual:
 * estructuras de selección, bucles, saltos, modularidad, excepciones, aserciones y Javadoc.
 *
 * @author Estudiante Java
 * @version 1.0
 */
public class GestionNotasIntegral {

    /**
     * Punto de entrada principal de la aplicación.
     *
     * @param args Argumentos de línea de comandos (no utilizados).
     */
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Matriz 2D (Tema 2.5): filas = alumnos (3), columnas = exámenes (3)
        // Incluye un valor negativo (-1.0) para demostrar filtrado y manejo de errores
        double[][] notasAlumnos = {
            {8.5, 9.0, 7.5},
            {4.0, -1.0, 6.0},
            {9.5, 9.8, 10.0}
        };

        int opcion = 0;

        // Bucle do-while (Tema 2.2): ideal para menús interactivos (se ejecuta al menos 1 vez)
        do {
            mostrarMenu();

            // Bloque try-catch-finally (Tema 5.3, 5.5, 5.6) para lectura robusta por teclado
            try {
                System.out.print("Selecciona una opción: ");
                opcion = sc.nextInt();
                sc.nextLine(); // Limpieza de buffer

                // Switch moderno con flechas -> (Tema 1.4 y 1.6)
                switch (opcion) {
                    case 1 -> mostrarResumenGeneral(notasAlumnos);
                    case 2 -> buscarNotaObjetivo(notasAlumnos, sc);
                    case 3 -> calcularMediaIndividual(notasAlumnos, sc);
                    case 4 -> System.out.println("Saliendo del sistema...");
                    default -> System.out.println("Opción no válida. Elige entre 1 y 4.");
                }

            } catch (InputMismatchException e) {
                // Captura si el usuario introduce letras en lugar de números (Tema 5.4)
                System.out.println("Error de entrada: debes introducir un número entero.");
                sc.nextLine(); // Limpiar buffer obligatorio tras InputMismatchException
                opcion = 0;    // Reiniciar opción para no salir por error
            } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
                // Multi-catch (Tema 5.5) y métodos informativos (Tema 5.7)
                System.out.println("Error de validación o rango: " + e.getMessage());
            } finally {
                // Se ejecuta SIEMPRE tras cada iteración del menú (Tema 5.6)
                System.out.println("--- Operación de ciclo finalizada ---\n");
            }

        } while (opcion != 4);

        // Cierre del recurso Scanner y uso de return en main (Tema 3.3)
        sc.close();
        System.out.println("Programa terminado correctamente.");
        return;
    }

    /**
     * Muestra por consola las opciones disponibles del menú.
     * Ejemplo de método void sin parámetros (Tema 4.2).
     */
    public static void mostrarMenu() {
        System.out.println("=== GESTIÓN ACADÉMICA ===");
        System.out.println("1. Mostrar resumen y estadísticas de la clase");
        System.out.println("2. Buscar si existe una nota exacta (con break etiquetado)");
        System.out.println("3. Calcular calificación de un alumno específico");
        System.out.println("4. Salir");
    }

    /**
     * Recorre la matriz de notas aplicando patrones algorítmicos:
     * contador, acumulador, búsqueda de extremos y salto continue.
     *
     * @param matriz Matriz bidimensional con las calificaciones.
     */
    public static void mostrarResumenGeneral(double[][] matriz) {
        // Guarda defensiva con cortocircuito && (Tema 1.3)
        if (matriz == null || matriz.length == 0) {
            System.out.println("No hay datos registrados.");
            return;
        }

        // Patrones algorítmicos (Tema 2.3): inicialización de extremos con el primer elemento real
        double notaMaxima = matriz[0][0];
        double notaMinima = matriz[0][0];
        double sumaTotal = 0.0; // Acumulador
        int contadorValidas = 0; // Contador

        // Bucles anidados para matriz 2D (Tema 2.5)
        for (int i = 0; i < matriz.length; i++) {
            for (int j = 0; j < matriz[i].length; j++) {
                double notaActual = matriz[i][j];

                // Estructura de salto continue (Tema 3.2): descarta notas corruptas (< 0)
                if (notaActual < 0.0 || notaActual > 10.0) {
                    System.out.println("[Aviso] Nota inválida ignorada en [" + i + "][" + j + "]: " + notaActual);
                    continue;
                }

                sumaTotal += notaActual;
                contadorValidas++;

                if (notaActual > notaMaxima) {
                    notaMaxima = notaActual;
                }
                if (notaActual < notaMinima) {
                    notaMinima = notaActual;
                }
            }
        }

        // Aserción interna (Tema 6): verifica invariante de programación (ejecutar con java -ea)
        assert contadorValidas > 0 : "Error interno: no se encontró ninguna nota válida";

        double mediaGlobal = sumaTotal / contadorValidas;
        String mencion = obtenerCalificacionTexto(mediaGlobal);

        System.out.printf("Notas válidas procesadas: %d%n", contadorValidas);
        System.out.printf("Media global: %.2f (%s)%n", mediaGlobal, mencion);
        System.out.printf("Nota máxima: %.2f | Nota mínima: %.2f%n", notaMaxima, notaMinima);
    }

    /**
     * Busca una nota concreta en toda la matriz utilizando una bandera booleana
     * y un break etiquetado para detener ambos bucles en cuanto aparece.
     *
     * @param matriz Matriz de notas.
     * @param sc     Objeto Scanner activo para leer la nota a buscar.
     */
    public static void buscarNotaObjetivo(double[][] matriz, Scanner sc) {
        System.out.print("Introduce la nota exacta a buscar (ej. 9.8): ");
        double objetivo = sc.nextDouble();
        sc.nextLine();

        // Patrón bandera booleana (Tema 2.3)
        boolean encontrada = false;
        int filaEncontrada = -1;
        int colEncontrada = -1;

        // Etiqueta para ruptura total de bucles anidados (Tema 3.1)
        busquedaGlobal:
        for (int i = 0; i < matriz.length; i++) {
            for (int j = 0; j < matriz[i].length; j++) {
                if (matriz[i][j] == objetivo) {
                    encontrada = true;
                    filaEncontrada = i;
                    colEncontrada = j;
                    break busquedaGlobal; // Sale de ambos bucles de golpe
                }
            }
        }

        // Estructura condicional if-else (Tema 1.2)
        if (encontrada) {
            System.out.printf("Nota %.2f localizada en Alumno %d, Examen %d.%n",
                    objetivo, filaEncontrada, colEncontrada);
        } else {
            System.out.printf("La nota %.2f no figura en el registro.%n", objetivo);
        }
    }

    /**
     * Calcula la media de un alumno concreto propagando posibles excepciones
     * de validación hacia el método llamador (main).
     *
     * @param matriz Matriz de notas.
     * @param sc     Scanner para leer el índice del alumno.
     * @throws IllegalArgumentException Si el índice del alumno está fuera de rango.
     */
    public static void calcularMediaIndividual(double[][] matriz, Scanner sc)
            throws IllegalArgumentException { // Cláusula throws (Tema 5.9)

        System.out.print("Introduce el índice del alumno (0 a " + (matriz.length - 1) + "): ");
        int indiceAlumno = sc.nextInt();
        sc.nextLine();

        // Validación manual con throw new (Tema 5.8)
        if (indiceAlumno < 0 || indiceAlumno >= matriz.length) {
            throw new IllegalArgumentException("El alumno " + indiceAlumno + " no existe.");
        }

        double suma = 0.0;
        int examenesValidos = 0;

        // Bucle mejorado for-each de solo lectura (Tema 2.4)
        for (double nota : matriz[indiceAlumno]) {
            if (nota >= 0.0 && nota <= 10.0) {
                suma += nota;
                examenesValidos++;
            }
        }

        // Bucle while de demostración: cuenta regresiva visual de procesamiento (Tema 2.2)
        int pasos = 2;
        while (pasos > 0) {
            pasos--;
        }

        double media = (examenesValidos > 0) ? (suma / examenesValidos) : 0.0;
        String estado = obtenerCalificacionTexto(media);

        // Uso de .equals() para comparar Strings (Tema 1.2)
        if (estado.equals("Sobresaliente")) {
            System.out.printf("¡Felicidades! Alumno %d tiene %.2f (%s).%n", indiceAlumno, media, estado);
        } else {
            System.out.printf("Alumno %d -> Media: %.2f (%s).%n", indiceAlumno, media, estado);
        }
    }

    /**
     * Convierte una nota numérica en su calificación textual utilizando
     * else-if encadenados y una expresión switch con yield.
     *
     * @param nota Calificación numérica entre 0.0 y 10.0.
     * @return Cadena con la calificación textual correspondiente.
     */
    public static String obtenerCalificacionTexto(double nota) {
        int tramo = (int) nota;

        // Expresión switch que devuelve valor directamente con yield (Tema 1.4)
        return switch (tramo) {
            case 9, 10 -> "Sobresaliente";
            case 7, 8 -> "Notable";
            case 6 -> "Bien";
            case 5 -> "Suficiente";
            default -> {
                // Bloque multilínea dentro de switch moderno requiere yield
                if (nota < 0.0 || nota > 10.0) {
                    yield "Nota fuera de escala";
                }
                yield "Insuficiente";
            }
        };
    }
}
