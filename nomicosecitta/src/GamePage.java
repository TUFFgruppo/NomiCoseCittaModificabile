import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.util.List;

/*
 * Schermata 2, dal file "schermata 2" del repository.
 * Tiene il titolo " LOBBY " e il pulsante "PREMI PER AVVIARE".
 * Il pulsante manda il numero di giocatori, cosi il server apre la lobby.
 * Poi qui arrivano la lettera, le 6 domande, i risultati e i voti.
 */
public class GamePage {

    public interface StartHandler {
        void start();
    }

    public interface AnswersHandler {
        void send(String[] answers);
    }

    public interface VotesHandler {
        void send(String votes);
    }

    private final StartHandler startHandler;
    private final AnswersHandler answersHandler;
    private final VotesHandler votesHandler;

    private final Scene scene;
    private final VBox lobbyBox = new VBox(30);
    private final Button startButton = new Button("PREMI PER AVVIARE");
    private final Label letter = new Label("Lettera: -");
    private final Label status = new Label(" ");
    private final Label[] questionLabels = new Label[6];
    private final TextField[] answerFields = new TextField[6];
    private final Button sendAnswersButton = new Button("INVIA RISPOSTE");
    private final VBox gameArea = new VBox(12);
    private final VBox resultsBox = new VBox(8);
    private final ScrollPane resultsPane;

    private CheckBox[][] accept;
    private int clients = 1;
    private boolean answersSent = false;

    public GamePage(StartHandler startHandler, AnswersHandler answersHandler, VotesHandler votesHandler) {
        this.startHandler = startHandler;
        this.answersHandler = answersHandler;
        this.votesHandler = votesHandler;

        //TITOLO
        Label Lobby = new Label (" LOBBY ");
        Lobby.setFont(new Font(50));
        Lobby.setTextFill(Color.BLACK);
        //AVVIO
        startButton.setFont(new Font(25));
        startButton.setTextFill(Color.BLACK);
        startButton.setDisable(true);
        startButton.setOnAction(e -> {
            startButton.setDisable(true);
            startHandler.start();
        });

        lobbyBox.getChildren().addAll(Lobby, startButton);
        lobbyBox.setAlignment(Pos.CENTER);

        letter.setFont(new Font(30));
        letter.setTextFill(Color.DARKBLUE);

        VBox questionsBox = new VBox(8);
        for (int i = 0; i < 6; i++) {
            questionLabels[i] = new Label((i + 1) + ". ...");
            questionLabels[i].setFont(new Font(18));
            questionLabels[i].setMinWidth(230);

            answerFields[i] = new TextField();
            answerFields[i].setFont(new Font(18));
            answerFields[i].setPrefWidth(340);
            answerFields[i].setDisable(true);

            HBox row = new HBox(14, questionLabels[i], answerFields[i]);
            row.setAlignment(Pos.CENTER_LEFT);
            questionsBox.getChildren().add(row);
        }

        sendAnswersButton.setFont(new Font(22));
        sendAnswersButton.setDisable(true);
        sendAnswersButton.setOnAction(e -> submitAnswers());

        gameArea.getChildren().addAll(letter, questionsBox, sendAnswersButton);
        gameArea.setAlignment(Pos.CENTER);
        gameArea.setVisible(false);
        gameArea.setManaged(false);

        resultsBox.setPadding(new Insets(10));
        resultsPane = new ScrollPane(resultsBox);
        resultsPane.setFitToWidth(true);
        resultsPane.setVisible(false);
        resultsPane.setManaged(false);
        VBox.setVgrow(resultsPane, Priority.ALWAYS);

        status.setFont(new Font(18));
        status.setTextFill(Color.DARKRED);
        status.setWrapText(true);
        status.setMaxWidth(900);

        VBox layout = new VBox(14, lobbyBox, gameArea, resultsPane, status);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(16));
        layout.setStyle("-fx-background-color: lightblue;");

        scene = new Scene(layout, 1080, 820);
    }

    public void show(Stage stage) {
        stage.setScene(scene);
        stage.setTitle("Game Lobby - By: Daniele Consolo, Leo Maviglia, Carlo Zampigay, Giacomo Agrelli");
        stage.show();
    }

    public void setStatus(String text) {
        status.setText(text);
    }

    /* Apre il pulsante PREMI PER AVVIARE, solo per il primo giocatore. */
    public void enableStart() {
        startButton.setDisable(false);
    }

    public void setLetter(String text) {
        letter.setText("Lettera: " + text.toUpperCase());
    }

    public void setQuestion(int index, String text) {
        if (index < 0 || index >= 6) {
            return;
        }
        questionLabels[index].setText((index + 1) + ". " + text);
        answerFields[index].setDisable(false);
    }

    public void enableAnswers() {
        sendAnswersButton.setDisable(false);
    }

    /* La lobby è chiusa: sullo schermo ci sono le regole del gioco. */
    public void startGame() {
        lobbyBox.setVisible(false);
        lobbyBox.setManaged(false);
        gameArea.setVisible(true);
        gameArea.setManaged(true);
        setStatus("La lobby è chiusa. In attesa della lettera e delle domande...");
    }

    private void submitAnswers() {
        if (answersSent) {
            return;
        }
        String[] answers = new String[6];
        for (int i = 0; i < 6; i++) {
            answers[i] = answerFields[i].getText().trim();
            if (answers[i].isEmpty()) {
                setStatus("Riempi tutte e 6 le risposte.");
                return;
            }
            if (answers[i].contains("~") || answers[i].contains("[") || answers[i].contains("]")) {
                setStatus("Non usare il simbolo ~ né le parentesi quadre.");
                return;
            }
        }
        answersSent = true;
        lockFields();
        answersHandler.send(answers);
    }

    /*
     * Il server aspetta circa un secondo dopo che il primo giocatore manda le risposte.
     * Se questo giocatore non ha ancora mandato, manda quello che c'è sullo schermo,
     * con una lineetta al posto dei campi vuoti, cosi il server non si blocca.
     */
    public void sendNowIfNeeded() {
        if (answersSent) {
            return;
        }
        String[] answers = new String[6];
        for (int i = 0; i < 6; i++) {
            String text = answerFields[i].getText().trim();
            answers[i] = text.isEmpty() ? "-" : text;
            answers[i] = answers[i].replace("~", "-").replace("[", "").replace("]", "");
        }
        answersSent = true;
        lockFields();
        answersHandler.send(answers);
        setStatus("Il tempo è finito: le risposte che avevi scritto sono state inviate.");
    }

    private void lockFields() {
        for (TextField field : answerFields) {
            field.setDisable(true);
        }
        sendAnswersButton.setDisable(true);
    }

    /* Mostra le risposte di tutti i giocatori, con una casella di voto per ogni risposta. */
    public void showAnswers(String[][] answers, int clientCount) {
        this.clients = Math.max(1, clientCount);
        accept = new CheckBox[clients][6];

        resultsBox.getChildren().clear();

        Label title = new Label("RISULTATI");
        title.setFont(new Font(40));
        resultsBox.getChildren().add(title);

        Label hint = new Label("Togli la spunta alle risposte che non accetti, poi premi INVIA GIUDIZI.");
        hint.setFont(new Font(16));
        resultsBox.getChildren().add(hint);

        for (int q = 0; q < 6; q++) {
            Label question = new Label(questionLabels[q].getText());
            question.setFont(new Font(22));
            question.setTextFill(Color.DARKBLUE);
            resultsBox.getChildren().add(question);

            for (int c = 0; c < clients; c++) {
                CheckBox box = new CheckBox("Giocatore " + (c + 1) + ": " + answers[c][q]);
                box.setFont(new Font(18));
                box.setSelected(true);
                accept[c][q] = box;
                resultsBox.getChildren().add(box);
            }
        }

        Button sendVotesButton = new Button("INVIA GIUDIZI");
        sendVotesButton.setFont(new Font(22));
        sendVotesButton.setOnAction(e -> {
            sendVotesButton.setDisable(true);
            for (int c = 0; c < clients; c++) {
                for (int q = 0; q < 6; q++) {
                    accept[c][q].setDisable(true);
                }
            }
            votesHandler.send(votesString());
            setStatus("Giudizi inviati. In attesa della classifica...");
        });
        resultsBox.getChildren().add(sendVotesButton);

        resultsPane.setVisible(true);
        resultsPane.setManaged(true);
        setStatus("Tutte le risposte sono qui. Vota.");
    }

    /* Crea la stringa giocatore, domanda, giudizio, divisa con la tilde. */
    private String votesString() {
        StringBuilder text = new StringBuilder();
        for (int q = 0; q < 6; q++) {
            for (int c = 0; c < clients; c++) {
                if (text.length() > 0) {
                    text.append('~');
                }
                text.append(c).append(q).append(accept[c][q].isSelected() ? '1' : '0');
            }
        }
        return text.toString();
    }

    /* Mostra la classifica che il server manda alla fine della partita. */
    public void showLeaderboard(List<String> order) {
        Label title = new Label("CLASSIFICA");
        title.setFont(new Font(34));
        title.setTextFill(Color.BLACK);
        resultsBox.getChildren().add(title);

        for (int i = 0; i < order.size(); i++) {
            String player = order.get(i);
            Label row;
            if (i == 0) {
                row = new Label("1° posto: giocatore " + player + "  (vincitore)");
                row.setTextFill(Color.DARKGREEN);
            } else {
                row = new Label((i + 1) + "° posto: giocatore " + player);
            }
            row.setFont(new Font(20));
            resultsBox.getChildren().add(row);
        }

        resultsPane.setVisible(true);
        resultsPane.setManaged(true);
        setStatus("Partita finita.");
    }
}
