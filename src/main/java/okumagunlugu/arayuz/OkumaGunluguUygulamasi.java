package okumagunlugu.arayuz;

import javafx.application.Application;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import okumagunlugu.depo.CsvKitapDeposu;
import okumagunlugu.model.Kitap;
import okumagunlugu.model.OkumaDurumu;
import okumagunlugu.model.OkumaOturumu;
import okumagunlugu.model.Tur;
import okumagunlugu.servis.Kitaplik;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class OkumaGunluguUygulamasi extends Application {

    private static final Locale TR_LOCALE = Locale.forLanguageTag("tr-TR");

    private CsvKitapDeposu depo;
    private Kitaplik kitaplik;
    private ObservableList<Kitap> gosterilenKitaplar;
    private TableView<Kitap> kitapTablosu;

    private TextField aramaKutusu;
    private ComboBox<String> turSecimi;
    private ComboBox<String> durumSecimi;
    private ComboBox<String> siralamaSecimi;

    @Override
    public void start(Stage pencere) {
        depo = new CsvKitapDeposu();
        verileriYukle();

        BorderPane anaDuzen = new BorderPane();
        anaDuzen.setPadding(new Insets(12));

        // Üst başlık + filtre/arama çubuğu
        Label baslikEtiketi = new Label("Okuma Günlüğü");
        baslikEtiketi.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label hazirlayanEtiketi = new Label("Hazırlayan: Şevval Tutal (250053440)");
        HBox filtreCubugu = filtreCubuguOlustur();

        VBox ustKisim = new VBox(8, baslikEtiketi, hazirlayanEtiketi, filtreCubugu);
        ustKisim.setPadding(new Insets(0, 0, 10, 0));
        anaDuzen.setTop(ustKisim);

        // Orta alan: 7 sütunlu tablo
        kitapTablosu = tabloOlustur();
        gosterilenKitaplar = FXCollections.observableArrayList();
        kitapTablosu.setItems(gosterilenKitaplar);
        anaDuzen.setCenter(kitapTablosu);

        tabloGuncelle();

        Scene sahne = new Scene(anaDuzen, 1000, 620);
        pencere.setTitle("Okuma Günlüğü");
        pencere.setScene(sahne);
        pencere.show();
    }

    private HBox filtreCubuguOlustur() {
        aramaKutusu = new TextField();
        aramaKutusu.setPromptText("Başlık veya yazar ara...");
        aramaKutusu.setPrefWidth(220);

        turSecimi = new ComboBox<>();
        turSecimi.getItems().add("Tümü");
        for (Tur tur : Tur.values()) {
            turSecimi.getItems().add(tur.getGorunenAd());
        }
        turSecimi.setValue("Tümü");

        durumSecimi = new ComboBox<>();
        durumSecimi.getItems().add("Tümü");
        for (OkumaDurumu durum : OkumaDurumu.values()) {
            durumSecimi.getItems().add(durum.getGorunenAd());
        }
        durumSecimi.setValue("Tümü");

        siralamaSecimi = new ComboBox<>();
        siralamaSecimi.getItems().addAll(
                "Varsayılan (Kod)",
                "Başlık (A-Z)",
                "Sayfa (Azdan Çoğa)",
                "Sayfa (Çoktan Aza)",
                "Puan (Yüksekten Düşüğe)"
        );
        siralamaSecimi.setValue("Varsayılan (Kod)");

        Button temizleButonu = new Button("Temizle");
        temizleButonu.setOnAction(e -> {
            aramaKutusu.clear();
            turSecimi.setValue("Tümü");
            durumSecimi.setValue("Tümü");
            siralamaSecimi.setValue("Varsayılan (Kod)");
        });

        // Değişiklik oldukça tabloyu anında güncelle
        aramaKutusu.textProperty().addListener((obs, eski, yeni) -> tabloGuncelle());
        turSecimi.valueProperty().addListener((obs, eski, yeni) -> tabloGuncelle());
        durumSecimi.valueProperty().addListener((obs, eski, yeni) -> tabloGuncelle());
        siralamaSecimi.valueProperty().addListener((obs, eski, yeni) -> tabloGuncelle());

        HBox cubuk = new HBox(8,
                new Label("Ara:"), aramaKutusu,
                new Label("Tür:"), turSecimi,
                new Label("Durum:"), durumSecimi,
                new Label("Sırala:"), siralamaSecimi,
                temizleButonu
        );
        cubuk.setAlignment(Pos.CENTER_LEFT);
        return cubuk;
    }

    private void tabloGuncelle() {
        String aranan = aramaKutusu.getText() == null ? "" : aramaKutusu.getText().trim().toLowerCase(TR_LOCALE);
        String seciliTur = turSecimi.getValue();
        String seciliDurum = durumSecimi.getValue();

        List<Kitap> sonuc = new ArrayList<>(kitaplik.filtrele(kitap -> {
            boolean metinUygun = aranan.isEmpty()
                    || kitap.getBaslik().toLowerCase(TR_LOCALE).contains(aranan)
                    || kitap.getYazar().toLowerCase(TR_LOCALE).contains(aranan);
            boolean turUygun = seciliTur == null || seciliTur.equals("Tümü")
                    || kitap.getTur().getGorunenAd().equals(seciliTur);
            boolean durumUygun = seciliDurum == null || seciliDurum.equals("Tümü")
                    || kitap.getDurum().getGorunenAd().equals(seciliDurum);
            return metinUygun && turUygun && durumUygun;
        }));

        String seciliSiralama = siralamaSecimi.getValue();
        if ("Başlık (A-Z)".equals(seciliSiralama)) {
            sonuc.sort(Comparator.comparing(k -> k.getBaslik().toLowerCase(TR_LOCALE)));
        } else if ("Sayfa (Azdan Çoğa)".equals(seciliSiralama)) {
            sonuc.sort(Comparator.comparingInt(Kitap::getSayfaSayisi));
        } else if ("Sayfa (Çoktan Aza)".equals(seciliSiralama)) {
            sonuc.sort(Comparator.comparingInt(Kitap::getSayfaSayisi).reversed());
        } else if ("Puan (Yüksekten Düşüğe)".equals(seciliSiralama)) {
            sonuc.sort(Comparator.comparingInt(Kitap::getPuan).reversed());
        } else {
            sonuc.sort(Comparator.comparing(Kitap::getKitapKodu));
        }

        gosterilenKitaplar.setAll(sonuc);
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