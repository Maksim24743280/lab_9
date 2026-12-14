package com.example.shapesapp; // Объявление пакета приложения геометрических фигур

import javafx.application.Application; // Импорт базового класса приложения JavaFX
import javafx.fxml.FXMLLoader; // Импорт загрузчика FXML
import javafx.scene.Parent; // Импорт корневого узла сцены
import javafx.scene.Scene; // Импорт сцены
import javafx.stage.Stage; // Импорт окна приложения

import java.io.IOException; // Импорт исключения ввода-вывода

public class ShapesApp extends Application {

    @Override
    public void start(Stage stage) throws IOException { // Точка входа в графическое приложение
        FXMLLoader loader = new FXMLLoader(getClass().getResource("shapes.fxml")); // Загружаем разметку shapes.fxml
        Parent root = loader.load(); // Строим дерево узлов интерфейса из FXML

        Scene scene = new Scene(root, 800, 600); // Создаём сцену начального размера 800x600 пикселей
        stage.setTitle("Геометрические фигуры (JavaFX)"); // Устанавливаем заголовок окна
        stage.setScene(scene); // Привязываем сцену к окну
        stage.setMinWidth(520); // Минимальная ширина окна, чтобы кнопки верхней панели не обрезались
        stage.setMinHeight(350); // Минимальная высота окна
        stage.show(); // Показываем окно пользователю
    }

    public static void main(String[] args) { // Точка входа JVM
        launch(args); // Запускаем приложение JavaFX
    }
}