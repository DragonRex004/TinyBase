package de.dragonrex.util;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;

public final class Crypto {

    private static final String CIPHER = "AES/CBC/PKCS5Padding";

    private Crypto() {}

    public static SecretKey keyFromPassword(String password) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            byte[] key = sha.digest(password.getBytes());
            return new SecretKeySpec(Arrays.copyOf(key, 16), "AES");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static Cipher encrypt(SecretKey key, byte[] iv) throws Exception {
        Cipher c = Cipher.getInstance(CIPHER);
        c.init(Cipher.ENCRYPT_MODE, key, new IvParameterSpec(iv));
        return c;
    }

    public static Cipher decrypt(SecretKey key, byte[] iv) throws Exception {
        Cipher c = Cipher.getInstance(CIPHER);
        c.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(iv));
        return c;
    }

    public static byte[] randomIV() {
        byte[] iv = new byte[16];
        new SecureRandom().nextBytes(iv);
        return iv;
    }
}
