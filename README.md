# SecureChat
### A Multithreaded Client-Server Messaging System Using Java TCP Sockets and AES-256 Encryption

## 1. Overview

SecureChat is a secure client-server messaging application developed using Java. It demonstrates TCP socket communication, encrypted message transmission, RSA-based session-key exchange, server authentication and multithreaded client handling.

The application allows multiple clients to connect to a central server, exchange encrypted messages and receive encrypted acknowledgments.

## 2. Features

- TCP-based client-server communication.
- AES-256-GCM message encryption.
- RSA-2048 session-key exchange.
- SHA-256 server fingerprint verification.
- Encrypted server acknowledgments.
- Multithreaded handling of simultaneous clients.
- Unique client identification.
- Live online-client tracking.
- Connection and disconnection handling.
- Input and key-length validation.

## 3. Technologies Used

| Technology | Purpose |
|---|---|
| Java 25 | Programming language |
| TCP Sockets | Network communication |
| AES-256-GCM | Message encryption |
| RSA-2048 | Session-key exchange |
| SHA-256 | Server fingerprint verification |
| ExecutorService | Multithreading |
| VS Code | Development environment |

## 4. System Architecture

The project follows a centralised client-server architecture.

1. The server starts and listens on port 5000.
2. Clients connect through TCP sockets.
3. The server sends its RSA public key.
4. The client verifies the server's SHA-256 fingerprint.
5. The client generates an AES session key and encrypts it using the server's RSA public key.
6. The server decrypts the session key using its RSA private key.
7. The client encrypts messages using AES-256-GCM.
8. The server decrypts and displays the original message.
9. The server sends an encrypted acknowledgment.
10. Multiple clients are handled concurrently using a thread pool.

## 5. Project Structure

```text
SecureChat/
│
├── Client.java
├── Server.java
├── CryptoUtil.java
├── CryptoTest.java
├── README.md
└── .gitignore
```

The server also generates the following runtime files:

- `server_private.key` – Server's private RSA key.
- `server_public.key` – Server's public RSA key.

These files are generated automatically when the server first runs.

## 6. Cryptographic Implementation

### AES-256-GCM

AES is used for encrypting messages and acknowledgments.

- 256-bit encryption key.
- Random 12-byte nonce for each message.
- 128-bit authentication tag.
- Base64 encoding for transmitting encrypted data.

### RSA-2048

RSA is used for securely exchanging the AES session key.

The client encrypts the AES key using the server's public key, and the server decrypts it using its private key.

### SHA-256 Fingerprint Verification

The client calculates a SHA-256 fingerprint of the server's public key and compares it with a trusted fingerprint configured in `Client.java`.

If the fingerprints do not match, the connection is rejected.

The fingerprint must be obtained through a trusted channel. If the server's RSA keys are regenerated, the trusted fingerprint must be updated.

## 7. Installation and Execution

### Prerequisites

- Java JDK installed.
- Visual Studio Code or another Java IDE.
- Git (optional, for cloning the repository).

### Step 1: Clone the repository

```bash
git clone YOUR_REPOSITORY_URL
cd SecureChat
```

### Step 2: Compile the project

```bash
javac *.java
```

### Step 3: Start the server

```bash
java Server
```

The server starts listening on port 5000.

### Step 4: Start the client

Open another terminal:

```bash
java Client
```

### Step 5: Exchange messages

Enter a message in the client terminal. The server decrypts and displays the original message, then returns an encrypted acknowledgment.

Type `EXIT` to disconnect a client.

### Step 6: Connect multiple clients

Open additional terminals and execute:

```bash
java Client
```

Each client receives a unique ID, and the server updates the online-client count.

## 8. Testing

The following tests were performed:

| Test Case | Result |
|---|---|
| AES encryption and decryption | Passed |
| TCP connection establishment | Passed |
| RSA session-key exchange | Passed |
| Correct server fingerprint | Passed |
| Incorrect fingerprint rejection | Passed |
| Encrypted acknowledgment | Passed |
| Multiple simultaneous clients | Passed |
| Online-client tracking | Passed |
| Client disconnection | Passed |
| Connection-refused handling | Passed |

## 9. Example Output

### Server

```text
SecureChat Server Started!
Listening on port: 5000

Client-1 connected!
Currently online: 1

Client-2 connected!
Currently online: 2

Client-1 message: Hello Server!
Client-2 message: Hello Server!

Client-1 disconnected.
Currently online: 1

Client-2 disconnected.
Currently online: 0
```

### Client

```text
Connected to SecureChat Server!
Server identity verified successfully!
Secure key exchange completed!

Enter message (EXIT to quit): Hello Server!
Server: Message received successfully!
```

### Fingerprint rejection

```text
SECURITY ALERT: Server fingerprint mismatch!
Connection rejected.
```

## 10. Learning Outcomes

Through this project, we explored:

- TCP socket programming in Java.
- Client-server architecture.
- Symmetric and asymmetric cryptography.
- Secure session-key exchange.
- Server authentication.
- Multithreading and concurrent connections.
- Network error handling and client session management.

## 11. Security Notes

- Never commit or share the server's private RSA key.
- Do not commit generated `.class` files.
- Keep the trusted server fingerprint updated when using a new server identity.
- This is an educational secure-messaging prototype, not a replacement for production TLS.

## 12. Project Objective

SecureChat demonstrates the integration of computer networking and cryptographic techniques to develop a secure, concurrent client-server messaging application using Java.
