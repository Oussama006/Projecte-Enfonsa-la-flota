package src;

public class BoardUtils {

    public static final int SIZE = 5;

    public static void clearBoard(char[][] board) {

        for (int i = 0; i < SIZE; i++) {

            for (int j = 0; j < SIZE; j++) {

                board[i][j] = ' ';
            }
        }
    }

    public static int[] parseCoordinate(char fila, char colChar) {

        int f = fila - 'A';
        int c = Character.getNumericValue(colChar) - 1;

        return new int[]{f, c};
    }

    public static boolean isInBounds(int f, int c) {

        return f >= 0 && f < SIZE && c >= 0 && c < SIZE;
    }

    public static void displayBoard(char[][] board) {

        System.out.println();
        System.out.print(" ");

        for (int j = 1; j <= SIZE; j++) {

            System.out.print(" " + j);
        }

        System.out.println();

        for (int i = 0; i < SIZE; i++) {

            System.out.print((char) ('A' + i) + " ");

            for (int j = 0; j < SIZE; j++) {

                System.out.print(board[i][j] + " ");
            }

            System.out.println();
        }

        System.out.println();
    }
}
