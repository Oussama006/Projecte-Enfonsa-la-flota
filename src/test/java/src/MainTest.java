package src;

import org.junit.jupiter.api.Test;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;

import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    @Test
    void xmlConfigParsesTitle() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();

        InputStream is = getClass().getClassLoader()
                .getResourceAsStream("configuracion.xml");
        assertNotNull(is, "configuracion.xml must be on the test classpath");

        Document doc = builder.parse(is);
        String titulo = doc.getElementsByTagName("title")
                .item(0).getTextContent();

        assertEquals("Enfonsa la flota", titulo);
    }

    @Test
    void xmlConfigParsesMaxShots() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();

        InputStream is = getClass().getClassLoader()
                .getResourceAsStream("configuracion.xml");
        assertNotNull(is);

        Document doc = builder.parse(is);
        int maxShots = Integer.parseInt(
                doc.getElementsByTagName("max-shots")
                        .item(0).getTextContent());

        assertEquals(15, maxShots);
    }

    @Test
    void xmlConfigCreatesConfiguracion() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();

        InputStream is = getClass().getClassLoader()
                .getResourceAsStream("configuracion.xml");
        assertNotNull(is);

        Document doc = builder.parse(is);
        String titulo = doc.getElementsByTagName("title")
                .item(0).getTextContent();
        int maxShots = Integer.parseInt(
                doc.getElementsByTagName("max-shots")
                        .item(0).getTextContent());

        Configuracion cfg = new Configuracion(titulo, maxShots);
        assertEquals("Enfonsa la flota", cfg.getTitulo());
        assertEquals(15, cfg.getMaximoDisparos());
    }
}
