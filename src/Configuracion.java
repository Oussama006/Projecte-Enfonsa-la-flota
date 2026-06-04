package src;

public class Configuracion {
    private String titulo;
    private int maximoDisparos;

    public Configuracion(String titulo, int maximoDisparos) {
        this.titulo = titulo;
        this.maximoDisparos = maximoDisparos;
    }

    public String getTitulo() {
        return titulo;
    }

    public int getMaximoDisparos() {
        return maximoDisparos;
    }
}