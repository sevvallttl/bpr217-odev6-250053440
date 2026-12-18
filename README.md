# Okuma Günlüğü (BPR 217 - Ödev 6)

**Hazırlayan:** Şevval Tutal (250053440)  
**Üniversite / Bölüm:** Alanya Üniversitesi - Bilgisayar Programcılığı

## Proje Hakkında
Ödev 5'te geliştirilen konsol tabanlı **Okuma Günlüğü** uygulamasının JavaFX ile masaüstü arayüze taşınmış halidir. Veriler `veri/kitaplar.csv` ve `veri/oturumlar.csv` dosyalarında tutulur ve yapılan değişiklikler otomatik olarak kaydedilir.

## Paket Yapısı
* `okumagunlugu.model`: `Kitap`, `OkumaOturumu`, `Tur`, `OkumaDurumu`
* `okumagunlugu.depo`: `KitapDeposu`, `CsvKitapDeposu` (atlanan bozuk satır sayısı takibi dahil)
* `okumagunlugu.servis`: `Kitaplik`
* `okumagunlugu.arayuz`: `OkumaGunluguUygulamasi`, `Baslat`

## Özellikler
* CSV dosyalarından otomatik veri yükleme ve bozuk satır varsa açılışta bilgi uyarısı gösterme
* 7 sütunlu `TableView` ile kitapları listeleme (`Kod`, `Başlık`, `Yazar`, `Tür`, `Sayfa`, `Durum`, `Puan`)
* Başlık/yazar arama, tür ve durum filtreleme, sıralama ve tek tıkla filtre temizleme
* Kitap ekleme, seçili kitabı onaylı silme, okuma oturumu ekleme ve puan verme
* Alt kısımda anlık toplam kitap / oturum / sayfa özeti ve **Tür Bazlı Özet** penceresi

## Çalıştırma
IntelliJ IDEA üzerinde projeyi açıp `src/main/java/okumagunlugu/arayuz/Baslat.java` sınıfını çalıştırmanız yeterlidir.