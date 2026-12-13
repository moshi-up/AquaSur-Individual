package cl.duoc.aquasur;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(
                HelloApplication.class.getResource("view/vista-ordenes.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 860, 440);
        stage.setTitle("AquaSur");
        stage.setScene(scene);
        stage.show();
    }
}
