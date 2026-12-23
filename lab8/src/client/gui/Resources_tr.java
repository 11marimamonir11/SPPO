package client.gui;

import java.util.ListResourceBundle;

public class Resources_tr extends ListResourceBundle {
    @Override
    protected Object[][] getContents() {
        return new Object[][]{
                {"title", "HumanBeing Koleksiyon Yöneticisi"},
                {"auth_title", "Yetkilendirme / Kayıt Ol"},
                {"username", "Kullanıcı Adı"},
                {"password", "Şifre"},
                {"login_btn", "Giriş Yap / Kaydol"},
                {"user_label", "Oturum açan:"},
                {"lang_label", "Dil:"},
                {"tab_table", "Tablo Görünümü"},
                {"tab_visual", "Görselleştirme Alanı"},
                {"btn_add", "Öğe Ekle"},
                {"btn_edit", "Seçileni Düzenle"},
                {"btn_remove", "Seçileni Sil"},
                {"btn_clear", "Ögelerimi Temizle"},
                {"btn_info", "Bilgi Al"},
                {"btn_script", "Betik Çalıştır"},
                {"btn_add_min", "Minimum İse Ekle"},
                {"btn_remove_greater", "Büyük Olanları Sil"},
                {"btn_filter_speed", "Hıza Göre Filtrele"},
                {"btn_descending", "Azalan Sırala"},
                {"col_id", "Kimlik (ID)"},
                {"col_name", "İsim"},
                {"col_x", "X Koordinatı"},
                {"col_y", "Y Koordinatı"},
                {"col_date", "Oluşturma Tarihi"},
                {"col_hero", "Gerçek Kahraman"},
                {"col_toothpick", "Kürdan Var mı"},
                {"col_speed", "Etki Hızı"},
                {"col_soundtrack", "Film Müziği"},
                {"col_waiting", "Bekleme Süresi"},
                {"col_mood", "Ruh Hali"},
                {"col_car_name", "Araba İsmi"},
                {"col_car_cool", "Araba Havalı"},
                {"col_owner", "Sahibi"},
                {"filter_label", "Filtre:"},
                {"dialog_hb_title", "HumanBeing Düzenleyici"},
                {"dialog_ok", "Kaydet"},
                {"dialog_cancel", "İptal"},
                {"error", "Hata"},
                {"success", "Başarılı"},
                {"invalid_fields", "Lütfen girdilerinizi kontrol edin."},
                {"not_owner", "Bu nesne size ait değil veya mevcut değil."},
                {"details_title", "Nesne Detayları"},
                {"confirm_delete", "Bu öğeyi silmek istediğinizden emin misiniz?"}
        };
    }
}
