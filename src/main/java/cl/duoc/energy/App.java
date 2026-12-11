package cl.duoc.energy;

import cl.duoc.energy.controller.MainController;
import cl.duoc.energy.dao.PersistenciaException;
import cl.duoc.energy.dao.ServicioDAOMySql;
import cl.duoc.energy.repository.ServicioRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        try {
            ServicioRepository repository = new ServicioRepository(new ServicioDAOMySql());

            FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl/duoc/energy/view/main-view.fxml"));
            Scene scene = new Scene(loader.load(), 1120, 680);
            scene.getStylesheets().add(App.class.getResource("/cl/duoc/energy/css/estilos.css").toExternalForm());

            MainController controller = loader.getController();
            controller.setRepository(repository);

            stage.setTitle("Gimnasio Energy - Sistema de Gestión de Planes (MVC + MySQL)");
            stage.setScene(scene);
            stage.show();
        } catch (PersistenciaException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error de conexión a Base de Datos");
            alert.setHeaderText("No se pudo conectar con MySQL");
            alert.setContentText(e.getMessage()
                    + "\n\nVerifica que MySQL esté iniciado y que ejecutaste bd/gimnasio_energy_mysql.sql.");
            alert.showAndWait();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
