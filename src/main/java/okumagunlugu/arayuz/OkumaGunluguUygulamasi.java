package okumagunlugu.arayuz;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class OkumaGunluguUygulamasi extends Application {

    @Override
    public void start(Stage pencere) {
        BorderPane anaDuzen = new BorderPane();
        anaDuzen.setPadding(new Insets(12));

        Label baslikEtiketi = new Label("Okuma Günlüğü");
        baslikEtiketi.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label hazirlayanEtiketi = new Label("Hazırlayan: Şevval Tutal (250053440)");

        VBox ustKisim = new VBox(4, baslikEtiketi, hazirlayanEtiketi);
        anaDuzen.setTop(ustKisim);

        Scene sahne = new Scene(anaDuzen, 1000, 620);
        pencere.setTitle("Okuma Günlüğü");
        pencere.setScene(sahne);
        pencere.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}