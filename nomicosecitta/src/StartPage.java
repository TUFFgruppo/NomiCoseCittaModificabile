import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/*
 * Schermata 1: la pagina iniziale, dal file "tremeu1" del repository.
 * Stesso titolo, stesso colore, stesso pulsante ENTRA.
 * Adesso ha anche i campi che servono al collegamento: IP, porta, numero di giocatori.
 */
public class StartPage {

    public interface ConnectHandler {
        void connect(String ip, int port, int players);
    }

    private final Scene scene;
    private final TextField ipField = new TextField("127.0.0.1");
    private final TextField portField = new TextField("7777");
    private final TextField playersField = new TextField("2");
    private final Button enterButton = new Button("ENTRA");
    private final Label status = new Label(" ");

    public StartPage(ConnectHandler handler) {
        // Titolo centrato
        Label titolo = new Label("Nomi Cose Citta'");
        titolo.setFont(new Font(45));
        titolo.setTextFill(Color.BLACK);

        Label hint = new Label("IP e porta del server. Il numero di giocatori lo scrive solo il primo.");
        hint.setFont(new Font(16));

        ipField.setMaxWidth(240);
        portField.setMaxWidth(120);
        playersField.setMaxWidth(120);

        HBox ipRow = row("IP del server:", ipField);
        HBox portRow = row("Porta:", portField);
        HBox playersRow = row("Giocatori (solo il primo):", playersField);

        // Pulsante
        enterButton.setFont(new Font(25));
        enterButton.setTextFill(Color.BLACK);
        enterButton.setOnAction(e -> {
            String ip = ipField.getText().trim();
            int port = parseInt(portField.getText());
            int players = parseInt(playersField.getText());

            if (ip.isEmpty()) {
                setStatus("Scrivi l'IP del server.");
                return;
            }
            if (port < 1 || port > 65535) {
                setStatus("La porta deve essere un numero tra 1 e 65535.");
                return;
            }
            if (players < 1) {
                setStatus("Il numero di giocatori deve essere almeno 1.");
                return;
            }
            handler.connect(ip, port, players);
        });

        status.setFont(new Font(18));
        status.setTextFill(Color.DARKRED);
        status.setWrapText(true);
        status.setMaxWidth(900);

        // Layout verticale
        VBox layout = new VBox(16, titolo, hint, ipRow, portRow, playersRow, enterButton, status);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));
        layout.setPrefSize(1080, 820);
        // Sfondo azzurro
        layout.setStyle("-fx-background-color: lightblue;");

        scene = new Scene(layout, 1080, 820);
    }

    private HBox row(String text, TextField field) {
        Label label = new Label(text);
        label.setFont(new Font(18));
        label.setMinWidth(260);
        field.setFont(new Font(18));
        HBox box = new HBox(18, label, field);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    private int parseInt(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public void show(Stage stage) {
        stage.setScene(scene);
        stage.setTitle("Di: Daniele Consolo, Leo Maviglia, Carlo Zampieri, Giacomo Agrelli");
        stage.show();
    }

    public void setStatus(String text) {
        status.setText(text);
    }

    public void lock() {
        ipField.setDisable(true);
        portField.setDisable(true);
        playersField.setDisable(true);
        enterButton.setDisable(true);
    }

    public void unlock() {
        ipField.setDisable(false);
        portField.setDisable(false);
        playersField.setDisable(false);
        enterButton.setDisable(false);
    }
}
