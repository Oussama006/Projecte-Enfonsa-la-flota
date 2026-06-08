package src;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;

public class FileUtils {

    public static void serializeObject(String path, Object obj)
            throws Exception {

        ObjectOutputStream oos =
                new ObjectOutputStream(
                        new FileOutputStream(path)
                );

        oos.writeObject(obj);
        oos.close();
    }

    public static Object deserializeObject(String path)
            throws Exception {

        ObjectInputStream ois =
                new ObjectInputStream(
                        new FileInputStream(path)
                );

        Object obj = ois.readObject();
        ois.close();

        return obj;
    }

    public static Document parseXmlDocument(String path)
            throws Exception {

        DocumentBuilderFactory factory =
                DocumentBuilderFactory.newInstance();

        DocumentBuilder builder =
                factory.newDocumentBuilder();

        return builder.parse(path);
    }
}
