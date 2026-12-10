
import java.net.*;
import java.io.*;
import java.security.*;
import java.security.spec.X509EncodedKeySpec;
import java.util.Scanner;

import javax.crypto.SecretKey;

public class Client {
    private static final String TRUSTED_FINGERPRINT =
        "D89D0BA3279C51B13AEC05950618AA0A28A3762AFE44F26818C935624FFB6537";

    public static void main(String[] args) {

        String serverAddress = "127.0.0.1";
        int port = 5000;

        try (
            Socket socket = new Socket(serverAddress, port);
            DataOutputStream out =
                    new DataOutputStream(socket.getOutputStream());
            DataInputStream in =
                    new DataInputStream(socket.getInputStream());
            Scanner scanner = new Scanner(System.in)
        ) {

            System.out.println("Connected to SecureChat Server!");

            // Receive RSA public key
            int publicKeyLength = in.readInt();

            if (publicKeyLength <= 0 || publicKeyLength > 4096) {
                throw new IOException("Invalid public key length");
            }

            byte[] publicKeyBytes = new byte[publicKeyLength];
            in.readFully(publicKeyBytes);

            KeyFactory keyFactory = KeyFactory.getInstance("RSA");

            PublicKey publicKey = keyFactory.generatePublic(
                    new X509EncodedKeySpec(publicKeyBytes));
            String receivedFingerprint = CryptoUtil.getFingerprint(
                publicKey.getEncoded());
            
            if (!TRUSTED_FINGERPRINT.equals(receivedFingerprint)) {
                System.out.println("SECURITY ALERT: Server fingerprint mismatch!");
                System.out.println("Connection rejected.");
                return;
            }
            System.out.println("Server identity verified successfully!");    


            // Generate AES session key
            SecretKey aesKey = CryptoUtil.generateKey();

            // Encrypt AES key using RSA
            byte[] encryptedKey =
                    CryptoUtil.encryptAESKey(aesKey, publicKey);

            out.writeInt(encryptedKey.length);
            out.write(encryptedKey);
            out.flush();

            System.out.println("Secure key exchange completed!");

            // Message exchange
            while (true) {

                System.out.print("\nEnter message (EXIT to quit): ");
                String message = scanner.nextLine();

                // Encrypt and send message
                String encrypted =
                        CryptoUtil.encrypt(message, aesKey);

                out.writeUTF(encrypted);
                out.flush();

                if (message.equalsIgnoreCase("EXIT")) {
                    System.out.println("Disconnected from server.");
                    break;
                }

                // Receive encrypted acknowledgment
                String encryptedResponse = in.readUTF();

                String response =
                        CryptoUtil.decrypt(encryptedResponse, aesKey);

                System.out.println("Server: " + response);
            }

        } catch (Exception e) {
            System.out.println("Client Error: " + e.getMessage());
        }
    }
}
