package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.*;

class JuegoTest {

    @BeforeEach
    void setUp() {
        Juego.inicialitzar();
    }

    // --- Board initialization ---

    @Test
    void inicialitzarClearsBoards() {
        Juego.tablero[0][0] = 'B';
        Juego.tableroJugador[2][3] = 'T';

        Juego.inicialitzar();

        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                assertEquals(' ', Juego.tablero[i][j]);
                assertEquals(' ', Juego.tableroJugador[i][j]);
            }
        }
    }

    @Test
    void boardDimensionsAreFiveByFive() {
        assertEquals(5, Juego.tablero.length);
        assertEquals(5, Juego.tablero[0].length);
        assertEquals(5, Juego.tableroJugador.length);
        assertEquals(5, Juego.tableroJugador[0].length);
    }

    // --- Ship placement ---

    @Test
    void colocarBarcoPlacesShipOnBoard() {
        Juego.colocarBarco('A', 3);
        assertEquals('B', Juego.tablero[0][2]);
    }

    @Test
    void colocarBarcoAtCorners() {
        Juego.colocarBarco('A', 1);
        Juego.colocarBarco('A', 5);
        Juego.colocarBarco('E', 1);
        Juego.colocarBarco('E', 5);
        assertEquals('B', Juego.tablero[0][0]);
        assertEquals('B', Juego.tablero[0][4]);
        assertEquals('B', Juego.tablero[4][0]);
        assertEquals('B', Juego.tablero[4][4]);
    }

    @Test
    void colocarBarcoDoesNotAffectOtherCells() {
        Juego.colocarBarco('C', 3);
        assertEquals(' ', Juego.tablero[2][1]);
        assertEquals(' ', Juego.tablero[1][2]);
        assertEquals('B', Juego.tablero[2][2]);
    }

    // --- Loading ships from reader ---

    @Test
    void carregarBarcosFromReader() {
        String data = "A3A4\nB5C5\nC1D1E1\n";
        BufferedReader br = new BufferedReader(new StringReader(data));

        Juego.carregarBarcos(br);

        assertEquals('B', Juego.tablero[0][2]); // A3
        assertEquals('B', Juego.tablero[0][3]); // A4
        assertEquals('B', Juego.tablero[1][4]); // B5
        assertEquals('B', Juego.tablero[2][4]); // C5
        assertEquals('B', Juego.tablero[2][0]); // C1
        assertEquals('B', Juego.tablero[3][0]); // D1
        assertEquals('B', Juego.tablero[4][0]); // E1
    }

    @Test
    void carregarBarcosFromEmptyReader() {
        BufferedReader br = new BufferedReader(new StringReader(""));
        Juego.carregarBarcos(br);

        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                assertEquals(' ', Juego.tablero[i][j]);
            }
        }
    }

    @Test
    void carregarBarcosSingleShip() {
        BufferedReader br = new BufferedReader(new StringReader("B2\n"));
        Juego.carregarBarcos(br);
        assertEquals('B', Juego.tablero[1][1]);
    }

    // --- Coordinate validation ---

    @Test
    void validCoordinates() {
        assertTrue(Juego.esCoordenadaValida("A1"));
        assertTrue(Juego.esCoordenadaValida("E5"));
        assertTrue(Juego.esCoordenadaValida("C3"));
    }

    @Test
    void invalidCoordinatesTooShort() {
        assertFalse(Juego.esCoordenadaValida("A"));
        assertFalse(Juego.esCoordenadaValida(""));
    }

    @Test
    void invalidCoordinatesTooLong() {
        assertFalse(Juego.esCoordenadaValida("A12"));
        assertFalse(Juego.esCoordenadaValida("ABC"));
    }

    @Test
    void invalidCoordinatesOutOfBounds() {
        assertFalse(Juego.esCoordenadaValida("F1"));
        assertFalse(Juego.esCoordenadaValida("A6"));
        assertFalse(Juego.esCoordenadaValida("A0"));
    }

    @Test
    void coordinateValidationIsCaseSensitive() {
        // Lowercase letters result in negative row indices
        assertFalse(Juego.esCoordenadaValida("a1"));
    }

    // --- Shooting ---

    @Test
    void dispararHitsShip() {
        Juego.tablero[0][0] = 'B';
        char result = Juego.disparar(0, 0);
        assertEquals('T', result);
        assertEquals('T', Juego.tableroJugador[0][0]);
    }

    @Test
    void dispararMissesWater() {
        char result = Juego.disparar(0, 0);
        assertEquals('A', result);
        assertEquals('A', Juego.tableroJugador[0][0]);
    }

    @Test
    void dispararMultipleShots() {
        Juego.tablero[1][2] = 'B';
        Juego.tablero[3][4] = 'B';

        assertEquals('T', Juego.disparar(1, 2));
        assertEquals('A', Juego.disparar(0, 0));
        assertEquals('T', Juego.disparar(3, 4));
        assertEquals('A', Juego.disparar(4, 4));
    }

    @Test
    void dispararDoesNotModifyHiddenBoard() {
        Juego.tablero[2][2] = 'B';
        Juego.disparar(2, 2);
        assertEquals('B', Juego.tablero[2][2]);
    }

    // --- Board display ---

    @Test
    void mostrarTableroContainsHeader() {
        char[][] board = new char[5][5];
        for (int i = 0; i < 5; i++)
            for (int j = 0; j < 5; j++)
                board[i][j] = ' ';

        String output = Juego.mostrarTablero(board);
        assertTrue(output.contains("1 2 3 4 5"));
    }

    @Test
    void mostrarTableroContainsRowLabels() {
        char[][] board = new char[5][5];
        for (int i = 0; i < 5; i++)
            for (int j = 0; j < 5; j++)
                board[i][j] = ' ';

        String output = Juego.mostrarTablero(board);
        assertTrue(output.contains("A "));
        assertTrue(output.contains("B "));
        assertTrue(output.contains("C "));
        assertTrue(output.contains("D "));
        assertTrue(output.contains("E "));
    }

    @Test
    void mostrarTableroShowsHitAndMiss() {
        char[][] board = new char[5][5];
        for (int i = 0; i < 5; i++)
            for (int j = 0; j < 5; j++)
                board[i][j] = ' ';
        board[0][0] = 'T';
        board[1][1] = 'A';

        String output = Juego.mostrarTablero(board);
        assertTrue(output.contains("T"));
        assertTrue(output.contains("A"));
    }

    // --- Integration: load then shoot ---

    @Test
    void loadShipsThenShootAtThem() {
        String data = "A1A2\n";
        BufferedReader br = new BufferedReader(new StringReader(data));
        Juego.carregarBarcos(br);

        assertEquals('T', Juego.disparar(0, 0)); // A1 hit
        assertEquals('T', Juego.disparar(0, 1)); // A2 hit
        assertEquals('A', Juego.disparar(0, 2)); // A3 miss
    }
}
