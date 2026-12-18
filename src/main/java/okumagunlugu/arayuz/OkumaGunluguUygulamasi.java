package okumagunlugu.arayuz;

import javafx.application.Application;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import okumagunlugu.depo.CsvKitapDeposu;
import okumagunlugu.model.Kitap;
import okumagunlugu.model.OkumaOturumu;
import okumagunlugu.servis.Kitaplik;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class OkumaGunluguUygulamasi extends Application {

    private CsvKitapDeposu depo;
    private Kitaplik kitaplik;
    private ObservableList<Kitap> gosterilenKitaplar;
    private TableView<Kitap> kitapTablosu;

    @Override
    public void start(Stage pencere) {
        depo = new CsvKitapDeposu();
        verileriYukle();

        BorderPane anaDuzen = new BorderPane();
        anaDuzen.setPadding(new Insets(12));

        // Üst başlık alanı
        Label baslikEtiketi = new Label("Okuma Günlüğü");
        baslikEtiketi.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label hazirlayanEtiketi = new Label("Hazırlayan: Şevval Tutal (250053440)");
        VBox ustKisim = new VBox(4, baslikEtiketi, hazirlayanEtiketi);
        ustKisim.setPadding(new Insets(0, 0, 10, 0));
        anaDuzen.setTop(ustKisim);

        // Orta alan: 7 sütunlu tablo
        kitapTablosu = tabloOlustur();
        gosterilenKitaplar = FXCollections.observableArrayList(kitaplik.getKitaplar());
        kitapTablosu.setItems(gosterilenKitaplar);
        anaDuzen.setCenter(kitapTablosu);

        Scene sahne = new Scene(anaDuzen, 1000, 620);
        pencere.setTitle("Okuma Günlüğü");
        pencere.setScene(sahne);
        pencere.show();
    }

    private void verileriYukle() {
        List<Kitap> kitaplar = new ArrayList<>();
        List<OkumaOturumu> oturumlar = new ArrayList<>();

        try {
            kitaplar = depo.kitaplariYukle();
            oturumlar = depo.oturumlariYukle();
            int atlanan = depo.getAtlananSatirSayisi();
            if (atlanan > 0) {
                uyariGoster(
                        Alert.AlertType.INFORMATION,
                        "Veri Yükleme Bilgisi",
                        atlanan + " adet bozuk satır atlandı."
                );
            }
        } catch (IOException hata) {
            uyariGoster(
                    Alert.AlertType.ERROR,
                    "Dosya Okuma Hatası",
                    "CSV dosyaları okunurken hata oluştu: " + hata.getMessage()
            );
        }

        kitaplik = new Kitaplik(kitaplar, oturumlar);
    }

    private TableView<Kitap> tabloOlustur() {
        TableView<Kitap> tablo = new TableView<>();
        tablo.setPlaceholder(new Label("Gösterilecek kitap bulunamadı."));
        tablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<Kitap, String> kodSutunu = new TableColumn<>("Kod");
        kodSutunu.setCellValueFactory(veri -> new SimpleStringProperty(veri.getValue().getKitapKodu()));
        kodSutunu.setPrefWidth(80);

        TableColumn<Kitap, String> baslikSutunu = new TableColumn<>("Başlık");
        baslikSutunu.setCellValueFactory(veri -> new SimpleStringProperty(veri.getValue().getBaslik()));
        baslikSutunu.setPrefWidth(220);

        TableColumn<Kitap, String> yazarSutunu = new TableColumn<>("Yazar");
        yazarSutunu.setCellValueFactory(veri -> new SimpleStringProperty(veri.getValue().getYazar()));
        yazarSutunu.setPrefWidth(160);

        TableColumn<Kitap, String> turSutunu = new TableColumn<>("Tür");
        turSutunu.setCellValueFactory(veri -> new SimpleStringProperty(veri.getValue().getTur().getGorunenAd()));
        turSutunu.setPrefWidth(110);

        TableColumn<Kitap, Number> sayfaSutunu = new TableColumn<>("Sayfa");
        sayfaSutunu.setCellValueFactory(veri -> new SimpleIntegerProperty(veri.getValue().getSayfaSayisi()));
        sayfaSutunu.setPrefWidth(75);

        TableColumn<Kitap, String> durumSutunu = new TableColumn<>("Durum");
        durumSutunu.setCellValueFactory(veri -> new SimpleStringProperty(veri.getValue().getDurum().getGorunenAd()));
        durumSutunu.setPrefWidth(110);

        TableColumn<Kitap, String> puanSutunu = new TableColumn<>("Puan");
        puanSutunu.setCellValueFactory(veri -> {
            int puan = veri.getValue().getPuan();
            return new SimpleStringProperty(puan == 0 ? "-" : puan + "/5");
        });
        puanSutunu.setPrefWidth(70);

        tablo.getColumns().addAll(
                kodSutunu, baslikSutunu, yazarSutunu, turSutunu, sayfaSutunu, durumSutunu, puanSutunu
        );
        return tablo;
    }

    private void uyariGoster(Alert.AlertType tip, String baslik, String mesaj) {
        Alert alert = new Alert(tip);
        alert.setTitle(baslik);
        alert.setHeaderText(null);
        alert.setContentText(mesaj);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}