import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/*
 * Il collegamento con il server.
 * Ogni messaggio inizia con 4 cifre: la lunghezza del testo.
 * Il server mette un a capo dopo ogni messaggio, quindi leggiamo righe intere.
 */
public class ClientConnection {

    public interface Listener {
        void onMessage(String message);

        void onClosed(String reason);
    }

    private final Socket socket;
    private final PrintWriter writer;
    private final Listener listener;
    private volatile boolean closed = false;

    public ClientConnection(String ip, int port, Listener listener) throws IOException {
        this.listener = listener;
        this.socket = new Socket();
        this.socket.connect(new InetSocketAddress(ip, port), 5000);
        this.socket.setTcpNoDelay(true);
        this.writer = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

        Thread reader = new Thread(this::readLoop, "server-reader");
        reader.setDaemon(true);
        reader.start();
    }

    private void readLoop() {
        try {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            String line;
            while ((line = in.readLine()) != null) {
                if (line.length() < 4) {
                    continue;
                }
                listener.onMessage(line.substring(4));
            }
            if (!closed) {
                listener.onClosed("il server ha chiuso la connessione");
            }
        } catch (IOException e) {
            if (!closed) {
                listener.onClosed(e.getMessage());
            }
        }
    }

    /*
     * Manda un messaggio, con lo stesso prefisso di 4 cifre della classe
     * Thread_Functions.Client_handler.
     */
    public void send(String message) {
        if (closed || message == null) {
            return;
        }
        String length = Integer.toString(message.length());
        while (length.length() < 4) {
            length = "0" + length;
        }
        writer.println(length + message);
        writer.flush();
    }

    public void close() {
        closed = true;
        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }
}
