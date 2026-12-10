
import java.net.*;
import java.io.*;
import java.security.*;
import java.util.concurrent.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import javax.crypto.SecretKey;

public class Server {
    private static final Set<String> connectedClients = ConcurrentHashMap.newKeySet();

    private static final AtomicInteger clientCounter = new AtomicInteger(0);

    private static final int PORT = 5000;

    public static void main(String[] args) {

        ExecutorService pool = Executors.newCachedThreadPool();

        try (ServerSocket server = new ServerSocket(PORT)) {

            KeyPair rsaKeys = loadOrCreateRSAKeys();
            System.out.println("Server SHA-256 Fingerprint:");
            System.out.println(CryptoUtil.getFingerprint(
                    rsaKeys.getPublic().getEncoded()));

            System.out.println("SecureChat Server Started!");
            System.out.println("Listening on port: " + PORT);
            System.out.println("Waiting for clients...\n");

            while (true) {

                Socket client = server.accept();

                String clientId = "Client-" + clientCounter.incrementAndGet();

                connectedClients.add(clientId);

                System.out.println(clientId + " connected!");
                System.out.println("Currently online: " + connectedClients.size());

                pool.execute(() -> handleClient(client, rsaKeys, clientId));
            }

        } catch (Exception e) {
            System.out.println("Server Error: " + e.getMessage());
        } finally {
            pool.shutdown();
        }
    }

    private static KeyPair loadOrCreateRSAKeys() throws Exception {

        Path privatePath = Paths.get("server_private.key");
        Path publicPath = Paths.get("server_public.key");

        KeyFactory factory = KeyFactory.getInstance("RSA");

        if (Files.exists(privatePath) && Files.exists(publicPath)) {

            PrivateKey privateKey = factory.generatePrivate(
                    new PKCS8EncodedKeySpec(Files.readAllBytes(privatePath)));

            PublicKey publicKey = factory.generatePublic(
                    new X509EncodedKeySpec(Files.readAllBytes(publicPath)));

            System.out.println("Existing RSA keys loaded.");

            return new KeyPair(publicKey, privateKey);
        }

        KeyPair keys = CryptoUtil.generateRSAKeys();

        Files.write(privatePath, keys.getPrivate().getEncoded());
        Files.write(publicPath, keys.getPublic().getEncoded());

        System.out.println("New RSA keys generated and saved.");

        return keys;
    }

    private static void handleClient(Socket client, KeyPair rsaKeys, String clientId) {

    try (
        Socket socket = client;
        DataOutputStream out =
                new DataOutputStream(socket.getOutputStream());
        DataInputStream in =
                new DataInputStream(socket.getInputStream())
    ) {

        // Send RSA public key to client
        byte[] publicKey = rsaKeys.getPublic().getEncoded();

        out.writeInt(publicKey.length);
        out.write(publicKey);
        out.flush();

        // Receive encrypted AES key
        int keyLength = in.readInt();

        if (keyLength <= 0 || keyLength > 1024) {
            throw new IOException("Invalid key length");
        }

        byte[] encryptedKey = new byte[keyLength];
        in.readFully(encryptedKey);

        // Recover AES key
        SecretKey aesKey = CryptoUtil.decryptAESKey(
                encryptedKey, rsaKeys.getPrivate());

        System.out.println(clientId + ": Secure key exchange completed!");

        String message;

        while ((message = in.readUTF()) != null) {

            // Decrypt incoming message
            String decrypted = CryptoUtil.decrypt(message, aesKey);

            System.out.println(clientId + " message: " + decrypted);

            if (decrypted.equalsIgnoreCase("EXIT")) {
                break;
            }

            // Encrypt acknowledgment
            String response = CryptoUtil.encrypt(
                    "Message received successfully!", aesKey);

            out.writeUTF(response);
            out.flush();
        }

    } catch (Exception e) {
        System.out.println(clientId + " connection error: "
                + e.getMessage());

    } finally {

        // Remove disconnected client from online list
        connectedClients.remove(clientId);

        System.out.println(clientId + " disconnected.");
        System.out.println("Currently online: "
                + connectedClients.size());

        System.out.println("Client session ended.\n");
    }
}
}