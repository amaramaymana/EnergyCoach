package com.example.energycoach.utils;

import android.util.Base64;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hachage des mots de passe avec PBKDF2 et un sel aléatoire.
 * Format stocké : algorithme$itérations$sel$hash (sel et hash en Base64).
 */
public final class PasswordHasher {

    private static final String ALG_SHA256 = "PBKDF2WithHmacSHA256";
    private static final String ALG_SHA1 = "PBKDF2WithHmacSHA1"; // repli pour API 24-25
    private static final int ITERATIONS = 120000;
    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;

    private PasswordHasher() {
    }

    public static String hash(String password) {
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);

        String algorithm = ALG_SHA256;
        byte[] derived;
        try {
            derived = derive(password, salt, ITERATIONS, KEY_BITS, algorithm);
        } catch (GeneralSecurityException e) {
            algorithm = ALG_SHA1;
            try {
                derived = derive(password, salt, ITERATIONS, KEY_BITS, algorithm);
            } catch (GeneralSecurityException ex) {
                throw new IllegalStateException("PBKDF2 indisponible", ex);
            }
        }

        return algorithm + "$" + ITERATIONS + "$"
                + Base64.encodeToString(salt, Base64.NO_WRAP) + "$"
                + Base64.encodeToString(derived, Base64.NO_WRAP);
    }

    public static boolean verify(String password, String stored) {
        if (password == null || stored == null) {
            return false;
        }
        String[] parts = stored.split("\\$");
        if (parts.length != 4) {
            return false;
        }
        try {
            String algorithm = parts[0];
            if (!ALG_SHA256.equals(algorithm) && !ALG_SHA1.equals(algorithm)) {
                return false;
            }
            int iterations = Integer.parseInt(parts[1]);
            byte[] salt = Base64.decode(parts[2], Base64.NO_WRAP);
            byte[] expected = Base64.decode(parts[3], Base64.NO_WRAP);
            byte[] actual = derive(password, salt, iterations, expected.length * 8, algorithm);
            // Comparaison en temps constant
            return MessageDigest.isEqual(expected, actual);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] derive(String password, byte[] salt, int iterations,
                                 int keyBits, String algorithm) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, keyBits);
        try {
            return SecretKeyFactory.getInstance(algorithm).generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }
}