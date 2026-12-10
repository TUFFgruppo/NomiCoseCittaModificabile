import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
public class Main extends Application { public void start(Stage stage) {
// Titolo centrato
Label titolo = new Label("Nomi Cose Citta'");
titolo.setFont(new Font(45));
titolo.setTextFill(Color.BLACK);
TextField textField = new TextField();
textField.setPromptText("Scrivi qui...");
textField.setMinWidth(120);
textField.setPrefWidth(120);
textField.setMaxWidth(120);
// Pulsante
Button button = new Button("ENTRA");
button.setOnAction(e -> System.out.println("Hai scritto: " + textField.getText()));
// Layout verticale
VBox layout = new VBox(10);
layout.setAlignment(Pos.CENTER);
layout.getChildren().addAll(titolo, textField, button);
layout.setPrefSize(2700, 900);
// Sfondo azzurro
layout.setStyle("-fx-background-color: lightblue;");
Scene scene = new Scene (layout, 2700, 900);
stage.setScene(scene);
stage.setTitle("Di: Daniele Consolo, Leo Maviglia, Carlo Zampieri, Giacomo Agrelli");
stage.show(); } public static void main(String[] args) { launch(); } }

