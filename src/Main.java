package src;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Scanner;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

public class Main {

    static Scanner in = new Scanner(System.in);

    public static void main(String[] args) {

        Configuracion configuracion;

        try {
            configuracion = cargarConfiguracion();
        } catch (FileNotFoundException e) {
            System.out.println(
                    "Error: No se encuentra el fichero de configuración (configuracion.xml).");
            return;
        } catch (ParserConfigurationException | SAXException e) {
            System.out.println(
                    "Error: El fichero de configuración tiene un formato inválido: "
                            + e.getMessage());
            return;
        } catch (IOException e) {
            System.out.println(
                    "Error al leer la configuración: " + e.getMessage());
            return;
        }

        System.out.println(configuracion.getTitulo());

        File fitxer = new File("usuarios.dat");

        if (!fitxer.exists()) {
            try {
                registrarUsuario();
            } catch (IOException e) {
                System.out.println(
                        "Error al guardar el registro de usuario: "
                                + e.getMessage());
                return;
            }
        }

        Usuario usuarioLogin;

        try {
            usuarioLogin = loginUsuario();
        } catch (FileNotFoundException e) {
            System.out.println(
                    "Error: No se encuentra el fichero de usuarios (usuarios.dat).");
            return;
        } catch (IOException e) {
            System.out.println(
                    "Error al leer los datos de usuario: " + e.getMessage());
            return;
        } catch (ClassNotFoundException e) {
            System.out.println(
                    "Error: El fichero de usuarios está corrupto.");
            return;
        }

        if (usuarioLogin == null) {
            System.out.println("Login incorrecto.");
            return;
        }

        System.out.println(
                "Login correcto. Bienvenido "
                        + usuarioLogin.getNombre());

        menuPrincipal(configuracion);
    }

    private static Configuracion cargarConfiguracion()
            throws IOException, ParserConfigurationException, SAXException {

        DocumentBuilderFactory factory =
                DocumentBuilderFactory.newInstance();

        DocumentBuilder builder =
                factory.newDocumentBuilder();

        Document documento =
                builder.parse("configuracion.xml");

        NodeList titleNodes =
                documento.getElementsByTagName("title");
        if (titleNodes.getLength() == 0) {
            throw new SAXException(
                    "Falta el elemento <title> en la configuración.");
        }

        NodeList maxShotsNodes =
                documento.getElementsByTagName("max-shots");
        if (maxShotsNodes.getLength() == 0) {
            throw new SAXException(
                    "Falta el elemento <max-shots> en la configuración.");
        }

        String titulo = titleNodes.item(0).getTextContent();

        String maxShotsText = maxShotsNodes.item(0).getTextContent();
        int maximoDisparos;
        try {
            maximoDisparos = Integer.parseInt(maxShotsText.trim());
        } catch (NumberFormatException e) {
            throw new SAXException(
                    "El valor de <max-shots> no es un número válido: "
                            + maxShotsText);
        }

        return new Configuracion(titulo, maximoDisparos);
    }

    private static void registrarUsuario() throws IOException {

        System.out.println("=== REGISTRO ===");

        System.out.print("Nombre: ");
        String nombreRegister = in.nextLine();

        System.out.print("Contraseña: ");
        String contraseñaRegister = in.nextLine();

        Usuario usuario = new Usuario(
                nombreRegister,
                contraseñaRegister);

        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream("usuarios.dat"))) {
            oos.writeObject(usuario);
        }

        System.out.println("Usuario registrado correctamente.");
    }

    private static Usuario loginUsuario()
            throws IOException, ClassNotFoundException {

        System.out.println("\n=== LOGIN ===");

        System.out.print("Nombre: ");
        String nombreLogin = in.nextLine();

        System.out.print("Contraseña: ");
        String contraseñaLogin = in.nextLine();

        Usuario usuarioLogin;

        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream("usuarios.dat"))) {
            usuarioLogin = (Usuario) ois.readObject();
        }

        if (!usuarioLogin.getNombre().equals(nombreLogin)
                ||
                !usuarioLogin.getContraseña().equals(contraseñaLogin)) {
            return null;
        }

        return usuarioLogin;
    }

    private static void menuPrincipal(Configuracion configuracion) {

        while (true) {

            System.out.println();
            System.out.println("===== MENU =====");
            System.out.println("J - Jugar");
            System.out.println("R - Recuperar partida");
            System.out.println("S - Salir");

            String opcion = in.nextLine().toUpperCase();

            switch (opcion) {

                case "J":

                    Juego.jugar(
                            configuracion.getMaximoDisparos());

                    break;

                case "R":

                    Juego.recuperarPartida();

                    break;

                case "S":

                    System.out.println("Adiós.");

                    return;

                default:

                    System.out.println(
                            "Opción no válida.");
            }
        }
    }
}
