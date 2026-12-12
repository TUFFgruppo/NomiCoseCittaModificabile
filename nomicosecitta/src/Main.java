import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/*
 * Un programma, una finestra, due schermate:
 * StartPage, la pagina iniziale con IP, porta e numero di giocatori.
 * GamePage, la lobby, la lettera, le 6 domande, i risultati e i voti.
 *
 * Fa gli stessi passi di Client.java, ma con i pulsanti al posto del terminale.
 * Il server non è stato modificato.
 */
public class Main extends Application {

    // Le stesse stringhe di Thread_Functions/Client_handler.java
    private static final String FIRST_CLIENT = "[Sei il primo player a joinare]";
    private static final String EXIT_LOBBY = "[Chiudi la lobby idiota]";
    private static final String A_CLIENT_ANSWERED = "[Un client ha risposto a tutte le domande]";
    private static final String SHOW_ANSWERS = "[Vai ai risultati perche hanno finito tutti]";
    private static final String ALL_JUDGED =
            "[Tutti i client hanno dato il proprio giudizio, dio mio fammi finire velocemente questo programma che son qui da troppe ore]";

    private Stage stage;
    private StartPage startPage;
    private GamePage gamePage;
    private ClientConnection connection;

    private int players = 2;
    private int clients = 1;
    private boolean isFirstClient = false;
    private boolean gameStarted = false;

    private final String[] questions = new String[6];
    private int questionCount = 0;

    private String answersToSend;
    private Timeline resend;

    @Override
    public void start(Stage stage) {
        this.stage = stage;

        startPage = new StartPage(this::connect);
        gamePage = new GamePage(this::sendPlayers, this::sendAnswers, this::sendVotes);

        startPage.show(stage);
    }

    // Connessione

    private void connect(String ip, int port, int playerCount) {
        players = playerCount;
        clients = playerCount;
        startPage.lock();
        startPage.setStatus("Connessione a " + ip + ":" + port + " ...");

        Thread thread = new Thread(() -> {
            try {
                ClientConnection client = new ClientConnection(ip, port, new ClientConnection.Listener() {
                    @Override
                    public void onMessage(String message) {
                        Main.this.onMessage(message);
                    }

                    @Override
                    public void onClosed(String reason) {
                        Main.this.onClosed(reason);
                    }
                });
                Platform.runLater(() -> {
                    connection = client;
                    startPage.setStatus("Connesso come client.");
                    gamePage.show(stage);
                    gamePage.setStatus("In attesa del primo giocatore...");
                });
            } catch (IOException e) {
                Platform.runLater(() -> {
                    startPage.unlock();
                    startPage.setStatus("Connessione fallita: " + e.getMessage());
                });
            }
        }, "connect");
        thread.setDaemon(true);
        thread.start();
    }

    private void onMessage(String message) {
        Platform.runLater(() -> handleMessage(message));
    }

    private void onClosed(String reason) {
        Platform.runLater(() -> {
            stopResend();
            if (connection != null) {
                connection.close();
                connection = null;
            }
            gamePage.setStatus("Connessione chiusa: " + reason);
            startPage.setStatus("Connessione chiusa: " + reason);
        });
    }

    /* Il primo giocatore preme PREMI PER AVVIARE: manda il numero di giocatori. */
    private void sendPlayers() {
        if (connection == null) {
            gamePage.setStatus("Non sei connesso al server.");
            return;
        }
        connection.send(Integer.toString(players));
        gamePage.setStatus("Lobby aperta per " + players + " giocatori. In attesa degli altri...");
    }

    // Messaggi dal server

    private void handleMessage(String message) {
        if (message.isEmpty() || connection == null) {
            return;
        }

        if (message.equals(FIRST_CLIENT)) {
            isFirstClient = true;
            gamePage.enableStart();
            gamePage.setStatus("Sei il primo giocatore. Premi PREMI PER AVVIARE per aprire la lobby con "
                    + players + " giocatori.");
            return;
        }

        if (message.equals(EXIT_LOBBY)) {
            gameStarted = true;
            gamePage.startGame();
            return;
        }

        if (message.equals(A_CLIENT_ANSWERED)) {
            if (!gameStarted) {
                return;
            }
            // Il server aspetta circa un secondo, poi legge le risposte. Manda adesso.
            gamePage.sendNowIfNeeded();
            gamePage.setStatus("Un giocatore ha finito. Il tempo è quasi finito!");
            return;
        }

        if (message.equals(SHOW_ANSWERS)) {
            stopResend();
            gamePage.setStatus("In attesa delle risposte degli altri giocatori...");
            return;
        }

        if (message.equals(ALL_JUDGED)) {
            gamePage.setStatus("In attesa della classifica...");
            return;
        }

        if (!gameStarted) {
            // Prima della partita arriva solo il numero di giocatori connessi.
            if (isNumber(message)) {
                clients = Integer.parseInt(message);
                gamePage.setStatus("Giocatori connessi: " + message);
            }
            return;
        }

        if (message.indexOf('~') >= 0) {
            String[] tokens = message.split("~");

            // La classifica è una lista di numeri di una cifra, per esempio 0~1~1.
            if (onlySingleDigits(tokens)) {
                gamePage.showLeaderboard(distinct(tokens));
                return;
            }

            // Le risposte, per esempio 0Roma~1Penne. Sei risposte per ogni giocatore.
            if (tokens.length % 6 == 0) {
                stopResend();
                clients = tokens.length / 6;
                gamePage.showAnswers(groupAnswers(tokens, clients), clients);
            }
            return;
        }

        // Il numero di giocatori connessi, dopo che è stato mandato il numero della lobby.
        if (isNumber(message)) {
            gamePage.setStatus("Giocatori connessi: " + message);
            return;
        }

        // La lettera scelta a caso dal server.
        if (message.length() == 1 && Character.isLetter(message.charAt(0))) {
            gamePage.setLetter(message);
            return;
        }

        // Una domanda: prima il numero della domanda, poi il testo.
        if (Character.isDigit(message.charAt(0))) {
            int index = message.charAt(0) - '0';
            if (index >= 0 && index < 6) {
                questions[index] = message.substring(1);
                questionCount++;
                gamePage.setQuestion(index, questions[index]);
                if (questionCount == 6) {
                    gamePage.enableAnswers();
                    gamePage.setStatus("Scrivi le 6 risposte, poi premi INVIA RISPOSTE.");
                }
            }
        }
    }

    private boolean isNumber(String text) {
        if (text.isEmpty()) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            if (!Character.isDigit(text.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private boolean onlySingleDigits(String[] tokens) {
        for (String token : tokens) {
            if (token.length() != 1 || !Character.isDigit(token.charAt(0))) {
                return false;
            }
        }
        return true;
    }

    private List<String> distinct(String[] tokens) {
        Set<String> seen = new LinkedHashSet<>();
        for (String token : tokens) {
            seen.add(token);
        }
        return new ArrayList<>(seen);
    }

    /*
     * Il server manda le risposte giocatore per giocatore: 6 risposte per il giocatore 0,
     * poi 6 per il giocatore 1, e cosi via. Qui diventano una tabella giocatore, domanda.
     */
    private String[][] groupAnswers(String[] tokens, int clientCount) {
        String[][] answers = new String[clientCount][6];
        for (int t = 0; t < tokens.length; t++) {
            String token = tokens[t];
            int player = t / 6;
            int question = token.charAt(0) - '0';
            if (player < clientCount && question >= 0 && question < 6) {
                answers[player][question] = token.substring(1);
            }
        }
        for (int p = 0; p < clientCount; p++) {
            for (int q = 0; q < 6; q++) {
                if (answers[p][q] == null) {
                    answers[p][q] = "?";
                }
            }
        }
        return answers;
    }

    // Risposte e voti

    private void sendAnswers(String[] answers) {
        if (connection == null) {
            gamePage.setStatus("Non sei più connesso al server.");
            return;
        }

        answersToSend = String.join("~", answers);
        connection.send(answersToSend);
        gamePage.setStatus("Risposte inviate. In attesa degli altri giocatori...");

        /*
         * Il server tiene l'ultimo messaggio che riceve. Manda le risposte ancora
         * per qualche secondo, perche il server le legge un momento dopo il primo giocatore.
         */
        stopResend();
        resend = new Timeline(new KeyFrame(Duration.millis(300), e -> {
            if (connection != null && answersToSend != null) {
                connection.send(answersToSend);
            }
        }));
        resend.setCycleCount(50);
        resend.play();
    }

    private void sendVotes(String votes) {
        if (connection == null) {
            return;
        }
        connection.send(votes);
    }

    private void stopResend() {
        if (resend != null) {
            resend.stop();
            resend = null;
        }
    }

    @Override
    public void stop() {
        stopResend();
        if (connection != null) {
            connection.close();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
