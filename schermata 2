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


public class Main extends Application {
    @Override
    public void start(Stage stage) {

        //TITOLO
        Label Lobby = new Label (" LOBBY ");
        Lobby.setFont(new Font(50));
        Lobby.setTextFill(Color.BLACK);
        //AVVIO
        Button button = new Button("PREMI PER AVVIARE");
        button.setFont(new Font(25));
        button.setTextFill(Color.BLACK);

        button.setOnAction(e -> {System.out.println("Hai scritto: " + "AVVIO");});
        VBox layout = new VBox(30, Lobby, button);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: lightblue;");

            Scene scene = new Scene(layout, 1080, 820);

        stage.setScene(scene);
        stage.setTitle("Game Lobby - By: Daniele Consolo, Leo Maviglia, Carlo Zampigay, Giacomo Agrelli");
        stage.show();


        
    }

    public static void main(String[] args) {
        launch();




        
    }
}
