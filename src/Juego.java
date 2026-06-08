package src;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.RandomAccessFile;
import java.util.Scanner;

public class Juego {

    static char[][] tablero = new char[BoardUtils.SIZE][BoardUtils.SIZE];
    static char[][] tableroJugador = new char[BoardUtils.SIZE][BoardUtils.SIZE];

    private static void inicialitzar() {

        BoardUtils.clearBoard(tablero);
        BoardUtils.clearBoard(tableroJugador);
    }

    private static void carregarBarcos() {

        try {

            BufferedReader br = new BufferedReader(
                    new FileReader("vaixells.txt"));

            String linea;

            while ((linea = br.readLine()) != null) {

                for (int i = 0; i < linea.length(); i += 2) {

                    int[] coord = BoardUtils.parseCoordinate(
                            linea.charAt(i),
                            linea.charAt(i + 1)
                    );

                    tablero[coord[0]][coord[1]] = 'B';
                }
            }
            br.close();

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    public static void jugar(int maximoDisparos) {

        Scanner in = InputUtils.getScanner();

        inicialitzar();

        carregarBarcos();

        try {
            RandomAccessFile raf = new RandomAccessFile(
                    GameRecord.FILE_PATH,
                    "rw");

            raf.setLength(0);

            for (int dis = 0; dis < maximoDisparos; dis++) {

                BoardUtils.displayBoard(tableroJugador);

                System.out.print("Introduce coordenadas (Ej: A1): ");

                String jugada = in.nextLine().toUpperCase();

                if (jugada.length() != 2) {

                    System.out.println("Coordenadas incorrectas");
                    dis--;
                    continue;
                }

                int[] coord = BoardUtils.parseCoordinate(
                        jugada.charAt(0),
                        jugada.charAt(1)
                );

                int f = coord[0];
                int c = coord[1];

                if (!BoardUtils.isInBounds(f, c)) {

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

                char fila = jugada.charAt(0);
                int columna = Character.getNumericValue(
                        jugada.charAt(1));

                new GameRecord(fila, columna, resultado)
                        .write(raf);
            }

            raf.close();

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    public static void recuperarPartida() {

        Scanner in = InputUtils.getScanner();

        try {

            BoardUtils.clearBoard(tableroJugador);

            RandomAccessFile raf = new RandomAccessFile(
                    GameRecord.FILE_PATH,
                    "r");

            long registros = GameRecord.countRecords(raf);

            System.out.println("RECUPERANDO PARTIDA");

            for (int i = 0; i < registros; i++) {

                System.out.println(
                        "Pulsa ENTER para siguiente jugada");

                in.nextLine();

                GameRecord record = GameRecord.read(raf, i);

                int[] coord = BoardUtils.parseCoordinate(
                        record.fila,
                        Character.forDigit(record.columna, 10)
                );

                tableroJugador[coord[0]][coord[1]] = record.resultado;

                BoardUtils.displayBoard(tableroJugador);
            }

            raf.close();

        } catch (Exception e) {

            System.out.println(
                    "No existe ninguna partida guardada");
        }
    }
}
