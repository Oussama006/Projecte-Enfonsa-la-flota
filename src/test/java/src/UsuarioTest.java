package src;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioTest {

    @Test
    void constructorStoresNameAndPassword() {
        Usuario u = new Usuario("admin", "1234");
        assertEquals("admin", u.getNombre());
        assertEquals("1234", u.getContraseña());
    }

    @Test
    void differentUsersReturnDifferentValues() {
        Usuario u1 = new Usuario("alice", "passA");
        Usuario u2 = new Usuario("bob", "passB");
        assertNotEquals(u1.getNombre(), u2.getNombre());
        assertNotEquals(u1.getContraseña(), u2.getContraseña());
    }

    @Test
    void emptyNameAndPasswordAllowed() {
        Usuario u = new Usuario("", "");
        assertEquals("", u.getNombre());
        assertEquals("", u.getContraseña());
    }

    @Test
    void nullNameAndPasswordAllowed() {
        Usuario u = new Usuario(null, null);
        assertNull(u.getNombre());
        assertNull(u.getContraseña());
    }

    @Test
    void serializationRoundTrip() throws Exception {
        Usuario original = new Usuario("carlos", "secret");

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(original);
        oos.close();

        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        Usuario deserialized = (Usuario) ois.readObject();
        ois.close();

        assertEquals(original.getNombre(), deserialized.getNombre());
        assertEquals(original.getContraseña(), deserialized.getContraseña());
    }

    @Test
    void serializationPreservesUnicodeCharacters() throws Exception {
        Usuario original = new Usuario("José", "contraseña");

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(original);
        oos.close();

        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        Usuario deserialized = (Usuario) ois.readObject();
        ois.close();

        assertEquals("José", deserialized.getNombre());
        assertEquals("contraseña", deserialized.getContraseña());
    }
}
