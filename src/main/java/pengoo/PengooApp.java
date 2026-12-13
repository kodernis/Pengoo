package pengoo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

// hlavna trieda, spusti javafx a otvori login.
public class PengooApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // nacitanie login obrazovky.
        FXMLLoader loader = new FXMLLoader(
                PengooApp.class.getResource("/pengoo/ui/Login.fxml"),
                I18n.getBundle()
        );
        Parent root = loader.load();

        Scene scene = new Scene(root);

        //link css
        scene.getStylesheets().add(
                getClass().getResource("/css/style.css").toExternalForm()
        );

        stage.setScene(scene);
        stage.setTitle("Pengoo");
        // ikona okna.
        stage.getIcons().add(new Image(PengooApp.class.getResourceAsStream("/images/pengooLogo.png")));
        stage.show();
    }

    public static void main(String[] args) {
        Factory.INSTANCE.setDaoType(Factory.DaoType.REST);
        launch(args);
    }
}