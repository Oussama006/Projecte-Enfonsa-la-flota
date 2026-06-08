package src;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public class Usuario {

    private String nombre;
    private String salt;
    private String passwordHash;

    public Usuario(String nombre, String plainPassword) {
        this.nombre = nombre;
        this.salt = generateSalt();
        this.passwordHash = hashPassword(plainPassword, this.salt);
    }

    private Usuario(String nombre, String salt, String passwordHash) {
        this.nombre = nombre;
        this.salt = salt;
        this.passwordHash = passwordHash;
    }

    public static Usuario fromStoredCredentials(
            String nombre, String salt, String passwordHash) {
        return new Usuario(nombre, salt, passwordHash);
    }

    public String getNombre() {
        return nombre;
    }

    public String getSalt() {
        return salt;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public boolean verifyPassword(String plainPassword) {
        String candidateHash = hashPassword(plainPassword, this.salt);
        return MessageDigest.isEqual(
                this.passwordHash.getBytes(StandardCharsets.UTF_8),
                candidateHash.getBytes(StandardCharsets.UTF_8)
        );
    }

    private static String generateSalt() {
        byte[] saltBytes = new byte[16];
        new SecureRandom().nextBytes(saltBytes);
        return Base64.getEncoder().encodeToString(saltBytes);
    }

    private static String hashPassword(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt.getBytes(StandardCharsets.UTF_8));
            byte[] hash = md.digest(
                    password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}
