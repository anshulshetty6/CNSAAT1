
import javax.crypto.SecretKey;

public class CryptoTest {

    public static void main(String[] args) throws Exception {

        SecretKey key = CryptoUtil.generateKey();

        String original = "Hello Server! This is a secure message.";

        String encrypted = CryptoUtil.encrypt(original, key);

        String decrypted = CryptoUtil.decrypt(encrypted, key);

        System.out.println("Original: " + original);
        System.out.println("Encrypted: " + encrypted);
        System.out.println("Decrypted: " + decrypted);

        System.out.println("\nTest Result: " +
                (original.equals(decrypted) ? "PASSED" : "FAILED"));
    }
}
