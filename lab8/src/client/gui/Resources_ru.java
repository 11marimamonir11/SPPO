package client.gui;

import java.util.ListResourceBundle;

public class Resources_ru extends ListResourceBundle {
    @Override
    protected Object[][] getContents() {
        return new Object[][]{
                {"title", "Менеджер коллекции HumanBeing"},
                {"auth_title", "Авторизация / Регистрация"},
                {"username", "Имя пользователя"},
                {"password", "Пароль"},
                {"login_btn", "Войти / Зарегистрироваться"},
                {"user_label", "Вы вошли как:"},
                {"lang_label", "Язык:"},
                {"tab_table", "Таблица объектов"},
                {"tab_visual", "Визуализация"},
                {"btn_add", "Добавить"},
                {"btn_edit", "Редактировать"},
                {"btn_remove", "Удалить выбранное"},
                {"btn_clear", "Очистить мои"},
                {"btn_info", "Информация"},
                {"btn_script", "Выполнить скрипт"},
                {"btn_add_min", "Добавить, если min"},
                {"btn_remove_greater", "Удалить больше"},
                {"btn_filter_speed", "Фильтр по скорости"},
                {"btn_descending", "Показать по убыванию"},
                {"col_id", "ID"},
                {"col_name", "Имя"},
                {"col_x", "Коорд. X"},
                {"col_y", "Коорд. Y"},
                {"col_date", "Дата создания"},
                {"col_hero", "Наст. герой"},
                {"col_toothpick", "Зубочистка"},
                {"col_speed", "Скорость удара"},
                {"col_soundtrack", "Саундтрек"},
                {"col_waiting", "Ожидание (мин)"},
                {"col_mood", "Настроение"},
                {"col_car_name", "Имя машины"},
                {"col_car_cool", "Крутая машина"},
                {"col_owner", "Владелец"},
                {"filter_label", "Фильтр:"},
                {"dialog_hb_title", "Редактор HumanBeing"},
                {"dialog_ok", "Сохранить"},
                {"dialog_cancel", "Отмена"},
                {"error", "Ошибка"},
                {"success", "Успех"},
                {"invalid_fields", "Проверьте введенные значения."},
                {"not_owner", "Вы не владеете этим объектом или его не существует."},
                {"details_title", "Детали объекта"},
                {"confirm_delete", "Вы уверены, что хотите удалить этот элемент?"}
        };
    }
}
