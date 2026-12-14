package com.example.calculator; // Объявление пакета приложения калькулятора

import javafx.application.Application; // Импорт базового класса JavaFX-приложения
import javafx.fxml.FXMLLoader; // Импорт загрузчика FXML-файлов
import javafx.scene.Parent; // Импорт базового узла графа сцены
import javafx.scene.Scene; // Импорт класса сцены (содержимого окна)
import javafx.scene.input.KeyEvent; // Импорт события клавиатуры
import javafx.stage.Stage; // Импорт класса окна (Stage)

import java.io.IOException; // Импорт исключения ввода-вывода при загрузке FXML

public class CalculatorApp extends Application {

    @Override
    public void start(Stage stage) throws IOException { // Точка входа в графическое приложение JavaFX
        FXMLLoader loader = new FXMLLoader(getClass().getResource("calculator.fxml")); // Создаём загрузчик для файла calculator.fxml
        Parent root = loader.load(); // Загружаем иерархию элементов интерфейса из FXML
        CalculatorController controller = loader.getController(); // Получаем экземпляр контроллера, созданного загрузчиком

        Scene scene = new Scene(root, 320, 440); // Создаём сцену с начальными размерами 320x440 пикселей
        // Добавляем фильтр событий клавиатуры на уровне всей сцены, чтобы ввод работал независимо от фокуса кнопок
        scene.addEventFilter(KeyEvent.KEY_PRESSED, controller::handleKeyPress);

        stage.setTitle("Калькулятор (JavaFX)"); // Устанавливаем заголовок окна
        stage.setScene(scene); // Привязываем сцену к окну
        stage.setMinWidth(260); // Задаём минимальную ширину окна для сохранения работоспособности интерфейса
        stage.setMinHeight(360); // Задаём минимальную высоту окна
        stage.show(); // Отображаем окно на экране
    }

    public static void main(String[] args) { // Стандартный метод main для запуска JVM
        launch(args); // Запускаем жизненный цикл приложения JavaFX
    }
}