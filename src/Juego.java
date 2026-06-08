package src;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Scanner;

public class Juego {

    static Scanner in = new Scanner(System.in);

    static char[][] tablero = new char[5][5];
    static char[][] tableroJugador = new char[5][5];

    private static void inicialitzar() {

        for (int i = 0; i < 5; i++) {

            for (int j = 0; j < 5; j++) {

                tablero[i][j] = ' ';
                tableroJugador[i][j] = ' ';
            }
        }
    }

    private static void carregarBarcos() throws IOException {

        try (BufferedReader br = new BufferedReader(
                new FileReader("vaixells.txt"))) {

            String linea;

            while ((linea = br.readLine()) != null) {

                for (int i = 0; i < linea.length(); i += 2) {

                    char fila = linea.charAt(i);

                    int columna = Character.getNumericValue(
                            linea.charAt(i + 1));

                    int f = fila - 'A';
                    int c = columna - 1;

                    if (f < 0 || f >= 5 || c < 0 || c >= 5) {
                        throw new IOException(
                                "Coordenada de barco fuera del tablero: "
                                        + fila + columna);
                    }

                    tablero[f][c] = 'B';
                }
            }
        }
    }

    private static void mostrarTablero() {

        System.out.println();
        System.out.println("  1 2 3 4 5");

        for (int i = 0; i < 5; i++) {

            System.out.print((char) ('A' + i) + " ");

            for (int j = 0; j < 5; j++) {

                System.out.print(tableroJugador[i][j] + " ");
            }

            System.out.println();
        }

        System.out.println();
    }

    public static void jugar(int maximoDisparos) {

        inicialitzar();

        try {
            carregarBarcos();
        } catch (FileNotFoundException e) {
            System.out.println(
                    "Error: No se encuentra el fichero de barcos (vaixells.txt).");
            return;
        } catch (IOException e) {
            System.out.println(
                    "Error al cargar los barcos: " + e.getMessage());
            return;
        }

        try (RandomAccessFile raf = new RandomAccessFile(
                "juego.dat",
                "rw")) {

            raf.setLength(0);

            for (int dis = 0; dis < maximoDisparos; dis++) {

                mostrarTablero();

                System.out.print("Introduce coordenadas (Ej: A1): ");

                String jugada = in.nextLine().toUpperCase();

                if (jugada.length() != 2) {

                    System.out.println("Coordenadas incorrectas");
                    dis--;
                    continue;
                }

                char fila = jugada.charAt(0);

                int columna = Character.getNumericValue(
                        jugada.charAt(1));

                int f = fila - 'A';
                int c = columna - 1;

                if (f < 0 || f > 4 || c < 0 || c > 4) {

                    System.out.println("Fuera del tablero");
                    dis--;
                    continue;
                }

                char resultado;

                if (tablero[f][c] == 'B') {

                    tableroJugador[f][c] = 'T';

                    resultado = 'T';

                    System.out.println("TOCADO");

                } else {

                    tableroJugador[f][c] = 'A';

                    resultado = 'A';

                    System.out.println("AGUA");
                }
                raf.seek(raf.length());

                raf.writeChar(fila);
                raf.writeInt(columna);
                raf.writeChar(resultado);
            }

        } catch (FileNotFoundException e) {
            System.out.println(
                    "Error: No se puede crear/abrir el fichero de partida (juego.dat).");
        } catch (IOException e) {
            System.out.println(
                    "Error de E/S durante la partida: " + e.getMessage());
        }
    }

    public static void recuperarPartida() {

        for (int i = 0; i < 5; i++) {

            for (int j = 0; j < 5; j++) {

                tableroJugador[i][j] = ' ';
            }
        }

        try (RandomAccessFile raf = new RandomAccessFile(
                "juego.dat",
                "r")) {

            if (raf.length() == 0) {
                System.out.println(
                        "No existe ninguna partida guardada.");
                return;
            }

            long registros = raf.length() / 8;

            System.out.println("RECUPERANDO PARTIDA");

            for (int i = 0; i < registros; i++) {

                System.out.println(
                        "Pulsa ENTER para siguiente jugada");

                in.nextLine();

                raf.seek((long) i * 8);

                char fila = raf.readChar();

                int columna = raf.readInt();

                char resultado = raf.readChar();

                int f = fila - 'A';
                int c = columna - 1;

                if (f < 0 || f >= 5 || c < 0 || c >= 5) {
                    System.out.println(
                            "Error: Datos corruptos en jugada "
                                    + (i + 1) + ". Abortando recuperación.");
                    return;
                }

                tableroJugador[f][c] = resultado;

                mostrarTablero();
            }

        } catch (FileNotFoundException e) {
            System.out.println(
                    "No existe ninguna partida guardada.");
        } catch (IOException e) {
            System.out.println(
                    "Error al leer la partida guardada: " + e.getMessage());
        }
    }
}
