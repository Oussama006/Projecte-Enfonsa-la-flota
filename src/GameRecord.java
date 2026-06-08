package src;

import java.io.RandomAccessFile;

public class GameRecord {

    public static final String FILE_PATH = "juego.dat";
    public static final int RECORD_SIZE = 8;

    public final char fila;
    public final int columna;
    public final char resultado;

    public GameRecord(char fila, int columna, char resultado) {
        this.fila = fila;
        this.columna = columna;
        this.resultado = resultado;
    }

    public void write(RandomAccessFile raf) throws Exception {

        raf.seek(raf.length());
        raf.writeChar(fila);
        raf.writeInt(columna);
        raf.writeChar(resultado);
    }

    public static GameRecord read(RandomAccessFile raf, int index)
            throws Exception {

        raf.seek((long) index * RECORD_SIZE);

        char fila = raf.readChar();
        int columna = raf.readInt();
        char resultado = raf.readChar();

        return new GameRecord(fila, columna, resultado);
    }

    public static long countRecords(RandomAccessFile raf)
            throws Exception {

        return raf.length() / RECORD_SIZE;
    }
}
