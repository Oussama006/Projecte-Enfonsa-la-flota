package src;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.RandomAccessFile;
import java.util.Scanner;

public class Juego {

    static Scanner in = new Scanner(System.in);

    static char[][] tablero = new char[5][5];
    static char[][] tableroJugador = new char[5][5];

    static void inicialitzar() {

        for (int i = 0; i < 5; i++) {

            for (int j = 0; j < 5; j++) {

                tablero[i][j] = ' ';
                tableroJugador[i][j] = ' ';
            }
        }
    }

    static void colocarBarco(char fila, int columna) {
        int f = fila - 'A';
        int c = columna - 1;
        tablero[f][c] = 'B';
    }

    static void carregarBarcos(BufferedReader br) {

        try {

            String linea;

            while ((linea = br.readLine()) != null) {

                for (int i = 0; i < linea.length(); i += 2) {

                    char fila = linea.charAt(i);

                    int columna = Character.getNumericValue(
                            linea.charAt(i + 1));

                    colocarBarco(fila, columna);
                }
            }
            br.close();

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    private static void carregarBarcos() {

        try {

            BufferedReader br = new BufferedReader(
                    new FileReader("vaixells.txt"));

            carregarBarcos(br);

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    static String mostrarTablero(char[][] tableroParam) {

        StringBuilder sb = new StringBuilder();
        sb.append("\n");
        sb.append("  1 2 3 4 5\n");

        for (int i = 0; i < 5; i++) {

            sb.append((char) ('A' + i)).append(" ");

            for (int j = 0; j < 5; j++) {

                sb.append(tableroParam[i][j]).append(" ");
            }

            sb.append("\n");
        }

        sb.append("\n");
        return sb.toString();
    }

    private static void mostrarTablero() {

        System.out.print(mostrarTablero(tableroJugador));
    }

    static boolean esCoordenadaValida(String jugada) {
        if (jugada.length() != 2) {
            return false;
        }
        char fila = jugada.charAt(0);
        int columna = Character.getNumericValue(jugada.charAt(1));
        int f = fila - 'A';
        int c = columna - 1;
        return f >= 0 && f <= 4 && c >= 0 && c <= 4;
    }

    static char disparar(int f, int c) {
        if (tablero[f][c] == 'B') {
            tableroJugador[f][c] = 'T';
            return 'T';
        } else {
            tableroJugador[f][c] = 'A';
            return 'A';
        }
    }

    public static void jugar(int maximoDisparos) {

        inicialitzar();

        carregarBarcos();

        try {
            RandomAccessFile raf = new RandomAccessFile(
                    "juego.dat",
                    "rw");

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

                char resultado = disparar(f, c);

                if (resultado == 'T') {
                    System.out.println("TOCADO");
                } else {
                    System.out.println("AGUA");
                }

                raf.seek(raf.length());

                raf.writeChar(fila);
                raf.writeInt(columna);
                raf.writeChar(resultado);
            }

            raf.close();

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    public static void recuperarPartida() {

        try {

            for (int i = 0; i < 5; i++) {

                for (int j = 0; j < 5; j++) {

                    tableroJugador[i][j] = ' ';
                }
            }

            RandomAccessFile raf = new RandomAccessFile(
                    "juego.dat",
                    "r");

            long registros = raf.length() / 8;

            System.out.println("RECUPERANDO PARTIDA");

            for (int i = 0; i < registros; i++) {

                System.out.println(
                        "Pulsa ENTER para siguiente jugada");

                in.nextLine();

                raf.seek(i * 8);

                char fila = raf.readChar();

                int columna = raf.readInt();

                char resultado = raf.readChar();

                tableroJugador[fila - 'A'][columna - 1] = resultado;

                mostrarTablero();
            }

            raf.close();

        } catch (Exception e) {

            System.out.println(
                    "No existe ninguna partida guardada");
        }
    }
}
