
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.security.SecureRandom;
import java.util.Base64;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PublicKey;
import java.security.PrivateKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;


public class CryptoUtil {

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int NONCE_LENGTH = 12;
    private static final int TAG_LENGTH = 128;

    // Generate AES-256 encryption key
    public static SecretKey generateKey() throws Exception {
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(256);
        return keyGen.generateKey();
    }

    // Encrypt the message
    public static String encrypt(String message, SecretKey key)
            throws Exception {

        byte[] nonce = new byte[NONCE_LENGTH];
        new SecureRandom().nextBytes(nonce);

        Cipher cipher = Cipher.getInstance(ALGORITHM);

        GCMParameterSpec spec =
                new GCMParameterSpec(TAG_LENGTH, nonce);

        cipher.init(Cipher.ENCRYPT_MODE, key, spec);

        byte[] encrypted = cipher.doFinal(
                message.getBytes(java.nio.charset.StandardCharsets.UTF_8));

        byte[] combined = new byte[nonce.length + encrypted.length];

        System.arraycopy(nonce, 0, combined, 0, nonce.length);
        System.arraycopy(encrypted, 0, combined,
                nonce.length, encrypted.length);

        return Base64.getEncoder().encodeToString(combined);
    }

    // Decrypt the message
    public static String decrypt(String encryptedMessage, SecretKey key)
            throws Exception {

        byte[] combined =
                Base64.getDecoder().decode(encryptedMessage);

        byte[] nonce = new byte[NONCE_LENGTH];
        System.arraycopy(combined, 0, nonce, 0, NONCE_LENGTH);

        byte[] encrypted = new byte[combined.length - NONCE_LENGTH];

        System.arraycopy(combined, NONCE_LENGTH,
                encrypted, 0, encrypted.length);

        Cipher cipher = Cipher.getInstance(ALGORITHM);

        GCMParameterSpec spec =
                new GCMParameterSpec(TAG_LENGTH, nonce);

        cipher.init(Cipher.DECRYPT_MODE, key, spec);

        byte[] decrypted = cipher.doFinal(encrypted);

        return new String(decrypted,
                java.nio.charset.StandardCharsets.UTF_8);
    }

    // Generate RSA key pair
    public static KeyPair generateRSAKeys() throws Exception {
        KeyPairGenerator generator =
                KeyPairGenerator.getInstance("RSA");

        generator.initialize(2048);

        return generator.generateKeyPair();
    }

    // Encrypt AES key using RSA public key
    public static byte[] encryptAESKey(
            SecretKey aesKey, PublicKey publicKey) throws Exception {

        Cipher cipher = Cipher.getInstance(
                "RSA/ECB/OAEPWithSHA-256AndMGF1Padding");

        cipher.init(Cipher.ENCRYPT_MODE, publicKey);

        return cipher.doFinal(aesKey.getEncoded());
    }

    // Decrypt AES key using RSA private key
    public static SecretKey decryptAESKey(
            byte[] encryptedKey, PrivateKey privateKey)
            throws Exception {

        Cipher cipher = Cipher.getInstance(
                "RSA/ECB/OAEPWithSHA-256AndMGF1Padding");

        cipher.init(Cipher.DECRYPT_MODE, privateKey);

        byte[] decryptedKey = cipher.doFinal(encryptedKey);

        return new SecretKeySpec(decryptedKey, "AES");
    }
    // Generates a SHA-256 fingerprint of an RSA public key
public static String getFingerprint(byte[] publicKey)
        throws Exception {

    byte[] hash = MessageDigest.getInstance("SHA-256")
            .digest(publicKey);

    StringBuilder result = new StringBuilder();

    for (byte b : hash) {
        result.append(String.format("%02X", b));
    }

    return result.toString();
}

}
