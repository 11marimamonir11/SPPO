package client.gui;

import java.util.ListResourceBundle;

public class Resources_en_CA extends ListResourceBundle {
    @Override
    protected Object[][] getContents() {
        return new Object[][]{
                {"title", "HumanBeing Collection Manager"},
                {"auth_title", "Authorization / Registration"},
                {"username", "Username"},
                {"password", "Password"},
                {"login_btn", "Log In / Register"},
                {"user_label", "Logged in as:"},
                {"lang_label", "Language:"},
                {"tab_table", "Table View"},
                {"tab_visual", "Visualization Canvas"},
                {"btn_add", "Add Object"},
                {"btn_edit", "Edit Selected"},
                {"btn_remove", "Delete Selected"},
                {"btn_clear", "Clear My Objects"},
                {"btn_info", "Get Info"},
                {"btn_script", "Execute Script"},
                {"btn_add_min", "Add If Min"},
                {"btn_remove_greater", "Remove Greater"},
                {"btn_filter_speed", "Filter by Speed"},
                {"btn_descending", "Print Descending"},
                {"col_id", "ID"},
                {"col_name", "Name"},
                {"col_x", "Coord X"},
                {"col_y", "Coord Y"},
                {"col_date", "Creation Date"},
                {"col_hero", "Real Hero"},
                {"col_toothpick", "Has Toothpick"},
                {"col_speed", "Impact Speed"},
                {"col_soundtrack", "Soundtrack"},
                {"col_waiting", "Waiting (min)"},
                {"col_mood", "Mood"},
                {"col_car_name", "Car Name"},
                {"col_car_cool", "Car Cool"},
                {"col_owner", "Owner"},
                {"filter_label", "Filter:"},
                {"dialog_hb_title", "HumanBeing Editor"},
                {"dialog_ok", "Save"},
                {"dialog_cancel", "Cancel"},
                {"error", "Error"},
                {"success", "Success"},
                {"invalid_fields", "Please check your inputs. Some fields are invalid."},
                {"not_owner", "You do not own this object or it does not exist."},
                {"details_title", "Object Details"},
                {"confirm_delete", "Are you sure you want to delete this item?"}
        };
    }
}
