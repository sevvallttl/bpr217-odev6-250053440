package okumagunlugu.depo;

import okumagunlugu.model.Kitap;
import okumagunlugu.model.OkumaOturumu;

import java.io.IOException;
import java.util.List;

public interface KitapDeposu {
    void kitaplariKaydet(List<Kitap> kitaplar) throws IOException;

    List<Kitap> kitaplariYukle() throws IOException;

    void oturumlariKaydet(List<OkumaOturumu> oturumlar) throws IOException;

    List<OkumaOturumu> oturumlariYukle() throws IOException;
}