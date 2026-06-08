package src;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ConfiguracionTest {

    @Test
    void constructorStoresValues() {
        Configuracion cfg = new Configuracion("Enfonsa la flota", 15);
        assertEquals("Enfonsa la flota", cfg.getTitulo());
        assertEquals(15, cfg.getMaximoDisparos());
    }

    @Test
    void differentValuesAreReturnedCorrectly() {
        Configuracion cfg = new Configuracion("Test", 99);
        assertEquals("Test", cfg.getTitulo());
        assertEquals(99, cfg.getMaximoDisparos());
    }

    @Test
    void zeroMaxShotsAllowed() {
        Configuracion cfg = new Configuracion("Zero", 0);
        assertEquals(0, cfg.getMaximoDisparos());
    }

    @Test
    void emptyTitleAllowed() {
        Configuracion cfg = new Configuracion("", 5);
        assertEquals("", cfg.getTitulo());
    }

    @Test
    void nullTitleAllowed() {
        Configuracion cfg = new Configuracion(null, 10);
        assertNull(cfg.getTitulo());
    }
}
