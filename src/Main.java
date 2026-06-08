package src;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.Scanner;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;

public class Main {

    static Scanner in = new Scanner(System.in);

    public static void main(String[] args) {

        try {
            DocumentBuilderFactory factory =
                    DocumentBuilderFactory.newInstance();

            // XXE Prevention
            factory.setFeature(
                    "http://apache.org/xml/features/disallow-doctype-decl",
                    true);
            factory.setFeature(
                    "http://xml.org/sax/features/external-general-entities",
                    false);
            factory.setFeature(
                    "http://xml.org/sax/features/external-parameter-entities",
                    false);
            factory.setAttribute(
                    XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(
                    XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");

            DocumentBuilder builder =
                    factory.newDocumentBuilder();

            Document documento =
                    builder.parse("configuracion.xml");

            String titulo =
                    documento.getElementsByTagName("title")
                            .item(0)
                            .getTextContent();

            int maximoDisparos =
                    Integer.parseInt(
                            documento.getElementsByTagName("max-shots")
                                    .item(0)
                                    .getTextContent()
                                    .trim()
                    );

            if (maximoDisparos <= 0) {
                System.out.println(
                        "Error: max-shots debe ser positivo.");
                return;
            }

            Configuracion configuracion =
                    new Configuracion(
                            titulo,
                            maximoDisparos
                    );

            System.out.println(configuracion.getTitulo());

            File fitxer =
                    new File("usuarios.dat");

            if (!fitxer.exists()) {

                System.out.println("=== REGISTRO ===");

                System.out.print("Nombre: ");
                String nombreRegister =
                        in.nextLine();

                if (nombreRegister.isEmpty()) {
                    System.out.println(
                            "El nombre no puede estar vacío.");
                    return;
                }

                System.out.print("Contraseña: ");
                String contraseñaRegister =
                        in.nextLine();

                if (contraseñaRegister.isEmpty()) {
                    System.out.println(
                            "La contraseña no puede estar vacía.");
                    return;
                }

                Usuario usuario =
                        new Usuario(
                                nombreRegister,
                                contraseñaRegister
                        );

                try (BufferedWriter bw = new BufferedWriter(
                        new FileWriter("usuarios.dat"))) {
                    bw.write(usuario.getNombre());
                    bw.newLine();
                    bw.write(usuario.getSalt());
                    bw.newLine();
                    bw.write(usuario.getPasswordHash());
                    bw.newLine();
                }

                System.out.println(
                        "Usuario registrado correctamente."
                );
            }

            System.out.println("\n=== LOGIN ===");

            System.out.print("Nombre: ");
            String nombreLogin =
                    in.nextLine();

            System.out.print("Contraseña: ");
            String contraseñaLogin =
                    in.nextLine();

            Usuario usuarioLogin;

            try (BufferedReader br = new BufferedReader(
                    new FileReader("usuarios.dat"))) {
                String storedName = br.readLine();
                String storedSalt = br.readLine();
                String storedHash = br.readLine();

                if (storedName == null || storedSalt == null
                        || storedHash == null) {
                    System.out.println(
                            "Datos de usuario corruptos.");
                    return;
                }

                usuarioLogin = Usuario.fromStoredCredentials(
                        storedName, storedSalt, storedHash);
            }

            if (!usuarioLogin.getNombre().equals(nombreLogin)
                    ||
                    !usuarioLogin.verifyPassword(contraseñaLogin)) {

                System.out.println(
                        "Login incorrecto."
                );

                return;
            }

            System.out.println(
                    "Login correcto. Bienvenido "
                            + usuarioLogin.getNombre()
            );

            while (true) {

                System.out.println();
                System.out.println("===== MENU =====");
                System.out.println("J - Jugar");
                System.out.println("R - Recuperar partida");
                System.out.println("S - Salir");

                String opcion =
                        in.nextLine().toUpperCase();

                switch (opcion) {

                    case "J":

                        Juego.jugar(
                                configuracion.getMaximoDisparos()
                        );

                        break;

                    case "R":

                        Juego.recuperarPartida();

                        break;

                    case "S":

                        System.out.println("Adiós.");

                        return;

                    default:

                        System.out.println(
                                "Opción no válida."
                        );
                }
            }

        } catch (NumberFormatException e) {

            System.out.println(
                    "Error: configuración numérica no válida.");

        } catch (Exception e) {

            System.out.println(
                    "Error al iniciar la aplicación.");
        }
    }
}
