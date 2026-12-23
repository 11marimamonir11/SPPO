package client.gui;

import java.util.ListResourceBundle;

public class Resources_da extends ListResourceBundle {
    @Override
    protected Object[][] getContents() {
        return new Object[][]{
                {"title", "HumanBeing Samling Administrator"},
                {"auth_title", "Autorisation / Registrering"},
                {"username", "Brugernavn"},
                {"password", "Adgangskode"},
                {"login_btn", "Log ind / Registrer"},
                {"user_label", "Logget ind som:"},
                {"lang_label", "Sprog:"},
                {"tab_table", "Tabelvisning"},
                {"tab_visual", "Visualiseringspanel"},
                {"btn_add", "Tilføj objekt"},
                {"btn_edit", "Rediger valgte"},
                {"btn_remove", "Slet valgte"},
                {"btn_clear", "Ryd mine objekter"},
                {"btn_info", "Hent info"},
                {"btn_script", "Kør script"},
                {"btn_add_min", "Tilføj hvis mindst"},
                {"btn_remove_greater", "Fjern større"},
                {"btn_filter_speed", "Filtrer efter hastighed"},
                {"btn_descending", "Vis faldende"},
                {"col_id", "ID"},
                {"col_name", "Navn"},
                {"col_x", "Koord X"},
                {"col_y", "Koord Y"},
                {"col_date", "Oprettelsesdato"},
                {"col_hero", "Rigtig helt"},
                {"col_toothpick", "Har tandstikker"},
                {"col_speed", "Slaghastighed"},
                {"col_soundtrack", "Soundtrack"},
                {"col_waiting", "Ventetid"},
                {"col_mood", "Humør"},
                {"col_car_name", "Bilnavn"},
                {"col_car_cool", "Sej bil"},
                {"col_owner", "Ejer"},
                {"filter_label", "Filtrer:"},
                {"dialog_hb_title", "HumanBeing Redigering"},
                {"dialog_ok", "Gem"},
                {"dialog_cancel", "Annuller"},
                {"error", "Fejl"},
                {"success", "Succes"},
                {"invalid_fields", "Kontroller dine indtastninger."},
                {"not_owner", "Du ejer ikke dette objekt, eller det eksisterer ikke."},
                {"details_title", "Objektdetaljer"},
                {"confirm_delete", "Er du sikker på, at du vil slette dette element?"}
        };
    }
}
