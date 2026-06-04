package src;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Scanner;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;

public class Main {

    static Scanner in = new Scanner(System.in);

    public static void main(String[] args) {

        try {
            DocumentBuilderFactory factory =
                    DocumentBuilderFactory.newInstance();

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
                    );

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

                System.out.print("Contraseña: ");
                String contraseñaRegister =
                        in.nextLine();

                Usuario usuario =
                        new Usuario(
                                nombreRegister,
                                contraseñaRegister
                        );

                ObjectOutputStream oos =
                        new ObjectOutputStream(
                                new FileOutputStream(
                                        "usuarios.dat"
                                )
                        );

                oos.writeObject(usuario);

                oos.close();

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

            ObjectInputStream ois =
                    new ObjectInputStream(
                            new FileInputStream(
                                    "usuarios.dat"
                            )
                    );

            Usuario usuarioLogin =
                    (Usuario) ois.readObject();

            ois.close();

            if (!usuarioLogin.getNombre().equals(nombreLogin)
                    ||
                    !usuarioLogin.getContraseña().equals(contraseñaLogin)) {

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

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}