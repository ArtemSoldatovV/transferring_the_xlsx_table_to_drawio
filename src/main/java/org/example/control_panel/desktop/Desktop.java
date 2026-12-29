package org.example.control_panel.desktop;


import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.FlowPane;
import javafx.scene.text.Text;
import javafx.geometry.Orientation;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.example.Converting_Tabular_Data;
import org.example.Main_Creating;
import org.example.error_handling.Error_output_to_user;

public class Desktop extends Application{
    public static void main(String[] args) {

        Application.launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        int max_int = 2147483647;


        Text title_draw = new Text("путь до файла draw");
        TextField etfp_draw = new TextField();//Entering_the_file_path_draw
        Text title_style = new Text("стиль от 1 до 5");
        //style int
        ObservableList<Integer> langs = FXCollections.observableArrayList(1,2,3,4,5);
        ComboBox<Integer> style = new ComboBox<Integer>(langs);
        style.setValue(1);

        Button btn_table_text = new Button("Добавить таблицу (текст) в файл");
        Text table_t = new Text("текст таблицы");
        TextArea table_text = new TextArea();

        Button btn_excel = new Button("Добавить таблицу excel в файл");
        Text text_excel = new Text("путь до файла excel");
        TextField etfp_excel = new TextField();//Entering_the_file_path_excel
//        Tooltip dd = new Tooltip();
//        etfp_excel.setTooltip(dd);
        Text text_sheet_excel = new Text("название листа");
        TextField sheet_excel = new TextField();
        Text text_area_excel = new Text("области таблицы");
        TextField area_excel = new TextField();
        Text explanation_area_excel = new Text("инструкция по вводу данных: области таблицы обозначается таким шаблоном\n СтолбецСтрока:СтолбецСтрока пример: F1:H6");

        Label error_mes = new Label();


        //cell
        Text text_cell_height = new Text("высота ячейки");
        Spinner<Integer> cell_height = new Spinner<>(0, max_int, 40);
        cell_height.setEditable(true);
        Text text_cell_width = new Text("ширина ячейки");
        Spinner<Integer> cell_width = new Spinner<>(0, max_int, 60);
        cell_width.setEditable(true);
        //position
        Text text_position_x = new Text("расположение таблицы по оси X");
        Spinner<Integer> position_x = new Spinner<>(-max_int, max_int, 0);
        position_x.setEditable(true);
        Text text_position_y = new Text("расположение таблицы по оси Y");
        Spinner<Integer> position_y = new Spinner<>(-max_int, max_int, 0);
        position_y.setEditable(true);



        Button btn = new Button("Click");
//        btn.setOnAction(event -> lbl.setText("Input: " + etfp_excel.getText()));


        btn_table_text.setOnAction(event -> error_mes.setText( work(etfp_draw.getText(),style.getValue()
                ,cell_height.getValue(),cell_width.getValue(),position_x.getValue(),position_y.getValue()
                ,table_text.getText()
            )  )   );

        btn_excel.setOnAction(event ->error_mes.setText(  work(etfp_draw.getText(),style.getValue()
                ,cell_height.getValue(),cell_width.getValue(),position_x.getValue(),position_y.getValue()
                ,etfp_excel.getText(),sheet_excel.getText(),area_excel.getText()
            )  )   );




                FlowPane root = new FlowPane(Orientation.VERTICAL, 10, 10,
                title_draw, etfp_draw, title_style, style
                , btn_table_text, table_t, table_text
                , btn_excel, text_excel, etfp_excel, text_sheet_excel, sheet_excel, text_area_excel, area_excel, explanation_area_excel
                , text_cell_height ,cell_height, text_cell_width, cell_width, text_position_x, position_x, text_position_y, position_y
                , error_mes
                );
        Scene scene = new Scene(root, 700, 930);

        stage.setScene(scene);
        stage.setTitle("Desktop transferring the xlsx table to drawio");
        stage.show();
    }

    public String work(String name_of_the_draw_file, int style, int height, int width, int x, int y, String text_table){
        Error_output_to_user eotu = Error_output_to_user.getInstance();
        Main_Creating m_c = new Main_Creating();
        Converting_Tabular_Data c_t_d = new Converting_Tabular_Data();

        String text = c_t_d.JSON_to_normal_string(text_table);
        Pattern check_table_text = Pattern.compile("([\\w\\Wа-яА-я]*\\\\t|[\\w\\Wа-яА-я][^ ]* |[\\w\\Wа-яА-я][^ ]*$)*");
        if (!check_table_text.matcher(text_table).matches()){
            return "Ошибка: текст таблицы неправильный или повреждённы";
        } else if (!check(name_of_the_draw_file).equals("")
        ){
            return check(name_of_the_draw_file);
        }
        else {
            m_c.work(name_of_the_draw_file, text, style, height, width, x, y);
        }

        if (eotu.error_occurred()) {
            return eotu.error_output();
        }
        else {
            return "Все прошло успешно";
        }
    }
    public String work(String name_of_the_draw_file, int style, int height, int width, int x, int y, String name_of_the_excel_file, String name_sheet, String area_excel){
        Error_output_to_user eotu = Error_output_to_user.getInstance();
        Main_Creating m_c = new Main_Creating();

        Pattern coordinates_of_the_selected_table = Pattern.compile("([a-zA-Z]*[0-9]*:[a-zA-Z]*[0-9]*)");
        if (!coordinates_of_the_selected_table.matcher(area_excel).matches()){
            return "Ошибка: не верное запись зоны таблицы";
        }
        else if (!check(name_of_the_draw_file).equals("")
        ){
            return check(name_of_the_draw_file);
        }
        else if (eotu.error_occurred()) {
            return eotu.error_output();
        }else {
            m_c.work(name_of_the_draw_file, style, height, width, x, y, name_of_the_excel_file, name_sheet,area_excel);
        }

        if (eotu.error_occurred()) {
            return eotu.error_output();
        }
        else {
            return "Все прошло успешно";
        }
    }

    public String check(String String_name_of_the_excel_file){
        Pattern check_path = Pattern.compile("([A-Z]:[\\\\a-zA-Zа-яА-Я0-9 ]*[a-zA-Zа-яА-Я0-9 ]\\.[a-zA-Z0-9]*)");
        if (!check_path.matcher(String_name_of_the_excel_file).matches()){
            return "Ошибка: путь до файл .drawio имеет невозможные символы";
        }
        return "";
    }
}
