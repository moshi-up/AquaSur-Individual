package cl.duoc.aquasur;

import cl.duoc.aquasur.controller.OrdenesController;
import cl.duoc.aquasur.dao.ClienteDAO;
import cl.duoc.aquasur.dao.OrdenDAO;
import cl.duoc.aquasur.repository.AquaSurRepository;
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
        AquaSurRepository repository = new AquaSurRepository(new ClienteDAO(), new OrdenDAO());
        OrdenesController controlador = fxmlLoader.getController();
        controlador.configurarRepositorio(repository);
        stage.setTitle("AquaSur");
        stage.setScene(scene);
        stage.show();
    }
}
