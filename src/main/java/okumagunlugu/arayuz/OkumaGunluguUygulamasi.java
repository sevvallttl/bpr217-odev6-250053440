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
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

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
    private Label ozetEtiketi;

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

        // Alt alan: işlem butonları + özet satırı
        HBox islemCubugu = islemCubuguOlustur();
        ozetEtiketi = new Label();
        ozetEtiketi.setStyle("-fx-font-size: 13px; -fx-padding: 6 0 0 0;");
        VBox altKisim = new VBox(4, islemCubugu, ozetEtiketi);
        anaDuzen.setBottom(altKisim);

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

    private HBox islemCubuguOlustur() {
        Button ekleButonu = new Button("Kitap Ekle");
        ekleButonu.setOnAction(e -> kitapEkleDiyaloguAc());

        Button oturumButonu = new Button("Oturum Ekle");
        oturumButonu.setOnAction(e -> oturumEkleDiyaloguAc());

        Button puanButonu = new Button("Puan Ver");
        puanButonu.setOnAction(e -> puanVerDiyaloguAc());

        Button silButonu = new Button("Seçili Kitabı Sil");
        silButonu.setOnAction(e -> seciliKitabiSil());

        Button ozetButonu = new Button("Tür Bazlı Özet");
        ozetButonu.setOnAction(e -> ozetDiyaloguAc());

        HBox cubuk = new HBox(10, ekleButonu, oturumButonu, puanButonu, silButonu, ozetButonu);
        cubuk.setAlignment(Pos.CENTER_LEFT);
        cubuk.setPadding(new Insets(10, 0, 0, 0));
        return cubuk;
    }

    private void kitapEkleDiyaloguAc() {
        Dialog<Kitap> diyalog = new Dialog<>();
        diyalog.setTitle("Yeni Kitap Ekle");
        diyalog.setHeaderText("Kitap bilgilerini girin");

        ButtonType kaydetButonTipi = new ButtonType("Kaydet", ButtonBar.ButtonData.OK_DONE);
        diyalog.getDialogPane().getButtonTypes().addAll(kaydetButonTipi, ButtonType.CANCEL);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(16));

        TextField kodAlani = new TextField();
        kodAlani.setPromptText("Ör. KT-008");
        TextField baslikAlani = new TextField();
        baslikAlani.setPromptText("Kitap adı");
        TextField yazarAlani = new TextField();
        yazarAlani.setPromptText("Yazar adı");
        ComboBox<Tur> turAlani = new ComboBox<>(FXCollections.observableArrayList(Tur.values()));
        turAlani.setValue(Tur.values()[0]);
        TextField sayfaAlani = new TextField();
        sayfaAlani.setPromptText("1 - 3000");

        form.add(new Label("Kitap Kodu:"), 0, 0);
        form.add(kodAlani, 1, 0);
        form.add(new Label("Başlık:"), 0, 1);
        form.add(baslikAlani, 1, 1);
        form.add(new Label("Yazar:"), 0, 2);
        form.add(yazarAlani, 1, 2);
        form.add(new Label("Tür:"), 0, 3);
        form.add(turAlani, 1, 3);
        form.add(new Label("Sayfa Sayısı:"), 0, 4);
        form.add(sayfaAlani, 1, 4);

        diyalog.getDialogPane().setContent(form);

        diyalog.setResultConverter(buton -> {
            if (buton == kaydetButonTipi) {
                try {
                    int sayfa = Integer.parseInt(sayfaAlani.getText().trim());
                    return new Kitap(
                            kodAlani.getText().trim(),
                            baslikAlani.getText().trim(),
                            yazarAlani.getText().trim(),
                            turAlani.getValue(),
                            sayfa
                    );
                } catch (NumberFormatException hata) {
                    uyariGoster(Alert.AlertType.WARNING, "Geçersiz Sayfa", "Sayfa sayısı tam sayı olmalıdır.");
                    return null;
                } catch (IllegalArgumentException hata) {
                    uyariGoster(Alert.AlertType.WARNING, "Geçersiz Bilgi", hata.getMessage());
                    return null;
                }
            }
            return null;
        });

        Optional<Kitap> sonuc = diyalog.showAndWait();
        sonuc.ifPresent(yeniKitap -> {
            try {
                kitaplik.kitapEkle(yeniKitap);
                verileriKaydet();
                tabloGuncelle();
            } catch (IllegalArgumentException | IllegalStateException hata) {
                uyariGoster(Alert.AlertType.WARNING, "Eklenemedi", hata.getMessage());
            }
        });
    }

    private void oturumEkleDiyaloguAc() {
        Kitap secili = kitapTablosu.getSelectionModel().getSelectedItem();
        if (secili == null) {
            uyariGoster(Alert.AlertType.INFORMATION, "Seçim Yok", "Lütfen oturum eklemek için tablodan bir kitap seçin.");
            return;
        }

        Dialog<Boolean> diyalog = new Dialog<>();
        diyalog.setTitle("Okuma Oturumu Ekle");
        diyalog.setHeaderText(secili.getBaslik() + " (" + secili.getKitapKodu() + ")");

        ButtonType kaydetButonTipi = new ButtonType("Ekle", ButtonBar.ButtonData.OK_DONE);
        diyalog.getDialogPane().getButtonTypes().addAll(kaydetButonTipi, ButtonType.CANCEL);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(16));

        DatePicker tarihAlani = new DatePicker(LocalDate.now());
        TextField sayfaAlani = new TextField();
        sayfaAlani.setPromptText("Ör. 30");

        form.add(new Label("Tarih:"), 0, 0);
        form.add(tarihAlani, 1, 0);
        form.add(new Label("Okunan Sayfa:"), 0, 1);
        form.add(sayfaAlani, 1, 1);

        diyalog.getDialogPane().setContent(form);

        diyalog.setResultConverter(buton -> {
            if (buton == kaydetButonTipi) {
                try {
                    LocalDate tarih = tarihAlani.getValue();
                    int okunanSayfa = Integer.parseInt(sayfaAlani.getText().trim());
                    kitaplik.oturumEkle(secili.getKitapKodu(), tarih, okunanSayfa);
                    verileriKaydet();
                    tabloGuncelle();
                    uyariGoster(
                            Alert.AlertType.INFORMATION,
                            "Oturum Eklendi",
                            secili.getBaslik() + " için " + okunanSayfa + " sayfalık okuma oturumu kaydedildi."
                    );
                    return true;
                } catch (NumberFormatException hata) {
                    uyariGoster(Alert.AlertType.WARNING, "Geçersiz Sayfa", "Okunan sayfa tam sayı olmalıdır.");
                    return false;
                } catch (IllegalArgumentException | IllegalStateException hata) {
                    uyariGoster(Alert.AlertType.WARNING, "Eklenemedi", hata.getMessage());
                    return false;
                }
            }
            return false;
        });

        diyalog.showAndWait();
    }

    private void puanVerDiyaloguAc() {
        Kitap secili = kitapTablosu.getSelectionModel().getSelectedItem();
        if (secili == null) {
            uyariGoster(Alert.AlertType.INFORMATION, "Seçim Yok", "Lütfen puan vermek için tablodan bir kitap seçin.");
            return;
        }

        Dialog<Boolean> diyalog = new Dialog<>();
        diyalog.setTitle("Puan Ver");
        diyalog.setHeaderText(secili.getBaslik() + " (" + secili.getKitapKodu() + ")");

        ButtonType kaydetButonTipi = new ButtonType("Kaydet", ButtonBar.ButtonData.OK_DONE);
        diyalog.getDialogPane().getButtonTypes().addAll(kaydetButonTipi, ButtonType.CANCEL);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(16));

        ComboBox<Integer> puanAlani = new ComboBox<>(FXCollections.observableArrayList(1, 2, 3, 4, 5));
        puanAlani.setValue(secili.getPuan() > 0 ? secili.getPuan() : 5);

        form.add(new Label("Puan (1-5):"), 0, 0);
        form.add(puanAlani, 1, 0);

        diyalog.getDialogPane().setContent(form);

        diyalog.setResultConverter(buton -> {
            if (buton == kaydetButonTipi) {
                try {
                    kitaplik.puanVer(secili.getKitapKodu(), puanAlani.getValue());
                    verileriKaydet();
                    tabloGuncelle();
                    return true;
                } catch (IllegalArgumentException | IllegalStateException hata) {
                    uyariGoster(Alert.AlertType.WARNING, "Puan Verilemedi", hata.getMessage());
                    return false;
                }
            }
            return false;
        });

        diyalog.showAndWait();
    }

    private void seciliKitabiSil() {
        Kitap secili = kitapTablosu.getSelectionModel().getSelectedItem();
        if (secili == null) {
            uyariGoster(Alert.AlertType.INFORMATION, "Seçim Yok", "Lütfen silmek için tablodan bir kitap seçin.");
            return;
        }

        Alert onay = new Alert(Alert.AlertType.CONFIRMATION);
        onay.setTitle("Kitap Silme Onayı");
        onay.setHeaderText(null);
        onay.setContentText("\"" + secili.getBaslik() + "\" (" + secili.getKitapKodu() + ") kitabını silmek istiyor musunuz?");
        Optional<ButtonType> cevap = onay.showAndWait();

        if (cevap.isPresent() && cevap.get() == ButtonType.OK) {
            kitaplik.kitapSil(secili.getKitapKodu());
            verileriKaydet();
            tabloGuncelle();
        }
    }

    private void verileriKaydet() {
        try {
            depo.kitaplariKaydet(kitaplik.getKitaplar());
            depo.oturumlariKaydet(kitaplik.getOturumlar());
        } catch (IOException hata) {
            uyariGoster(
                    Alert.AlertType.ERROR,
                    "Kaydetme Hatası",
                    "Veriler CSV dosyasına kaydedilemedi: " + hata.getMessage()
            );
        }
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
        ozetGuncelle();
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

    private void ozetGuncelle() {
        int toplamKitap = kitaplik.getKitaplar().size();
        int toplamOturum = kitaplik.getOturumlar().size();
        int toplamSayfa = 0;
        for (OkumaOturumu oturum : kitaplik.getOturumlar()) {
            toplamSayfa += oturum.okunanSayfa();
        }
        ozetEtiketi.setText(
                "Toplam: " + toplamKitap + " kitap  |  "
                        + toplamOturum + " okuma oturumu  |  "
                        + "Toplam okunan: " + toplamSayfa + " sayfa"
        );
    }

    private void ozetDiyaloguAc() {
        Map<Tur, Integer> dagilim = kitaplik.turBazindaOkunanSayfa();
        StringBuilder metin = new StringBuilder();
        if (dagilim.isEmpty()) {
            metin.append("Henüz kayıtlı okuma oturumu bulunmuyor.");
        } else {
            for (Map.Entry<Tur, Integer> giris : dagilim.entrySet()) {
                metin.append(giris.getKey().getGorunenAd())
                        .append(": ")
                        .append(giris.getValue())
                        .append(" sayfa\n");
            }
        }
        uyariGoster(Alert.AlertType.INFORMATION, "Tür Bazında Okunan Sayfalar", metin.toString());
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