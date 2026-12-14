package com.example.calculator; // Объявление пакета калькулятора

import javafx.event.ActionEvent; // Импорт класса события нажатия кнопки
import javafx.fxml.FXML; // Импорт аннотации для связывания элементов FXML с полями и методами Java
import javafx.scene.control.Button; // Импорт класса кнопки
import javafx.scene.control.Label; // Импорт класса текстовой метки
import javafx.scene.control.TextField; // Импорт класса текстового поля
import javafx.scene.input.KeyCode; // Импорт кодов клавиш клавиатуры
import javafx.scene.input.KeyEvent; // Импорт события нажатия клавиши

public class CalculatorController {

    @FXML
    private TextField displayField; // Поле дисплея калькулятора из FXML

    @FXML
    private Label statusLabel; // Метка статуса/истории операций/ошибок из FXML

    private double firstOperand = 0.0; // Хранит первый операнд для последовательных вычислений
    private String pendingOperator = ""; // Хранит текущую ожидающую арифметическую операцию (+, -, *, /)
    private boolean startNewNumber = true; // Флаг: нужно ли начать ввод нового числа при следующем нажатии цифры
    private boolean hasError = false; // Флаг: находится ли калькулятор в состоянии ошибки (например, деление на 0)

    @FXML
    private void onDigitClick(ActionEvent event) { // Обработчик нажатия экранных кнопок с цифрами 0-9
        String digit = ((Button) event.getSource()).getText(); // Получаем текст нажатой кнопки
        appendDigit(digit); // Передаём цифру в метод обработки ввода цифры
    }

    @FXML
    private void onDotClick() { // Обработчик нажатия кнопки десятичной точки
        appendDot(); // Вызываем метод добавления точки
    }

    @FXML
    private void onSignClick() { // Обработчик смены знака числа (+/-)
        toggleSign(); // Вызываем метод инвертирования знака
    }

    @FXML
    private void onBackspaceClick() { // Обработчик удаления последнего символа (Backspace)
        backspace(); // Вызываем метод стирания символа
    }

    @FXML
    private void onClearClick() { // Обработчик полного сброса (C)
        clearAll(); // Вызываем метод сброса состояния
    }

    @FXML
    private void onOperatorClick(ActionEvent event) { // Обработчик нажатия кнопок операторов (+, -, *, /)
        String operator = ((Button) event.getSource()).getText(); // Получаем символ оператора с кнопки
        applyOperator(operator); // Применяем оператор
    }

    @FXML
    private void onEqualsClick() { // Обработчик нажатия кнопки равно (=)
        calculateFinalResult(); // Выполняем финальный расчёт
    }

    public void handleKeyPress(KeyEvent event) { // Метод обработки нажатий клавиш физической клавиатуры
        KeyCode code = event.getCode(); // Получаем код нажатой клавиши
        String text = event.getText(); // Получаем символьное представление клавиши

        if (code == KeyCode.ENTER || "=".equals(text)) { // Если нажата клавиша Enter или символ '='
            calculateFinalResult(); // Вычисляем результат
            event.consume(); // Поглощаем событие, чтобы оно не активировало сфокусированную кнопку повторно
        } else if (code == KeyCode.BACK_SPACE) { // Если нажата клавиша Backspace
            backspace(); // Удаляем последний символ
            event.consume(); // Поглощаем событие
        } else if (code == KeyCode.ESCAPE || code == KeyCode.DELETE) { // Если нажата Escape или Delete
            clearAll(); // Сбрасываем калькулятор
            event.consume(); // Поглощаем событие
        } else if (text != null && text.length() == 1) { // Если введён одиночный символ
            char ch = text.charAt(0); // Извлекаем символ
            if (Character.isDigit(ch)) { // Если символ — цифра от '0' до '9'
                appendDigit(String.valueOf(ch)); // Добавляем цифру на дисплей
            } else if (ch == '.' || ch == ',') { // Если нажата точка или запятая (удобно для русской раскладки)
                appendDot(); // Добавляем десятичную точку
            } else if (ch == '+' || ch == '-' || ch == '*' || ch == '/') { // Если введён один из 4 операторов
                applyOperator(String.valueOf(ch)); // Применяем оператор
            }
            event.consume(); // Любые другие символы игнорируются, что полностью запрещает некорректный ввод
        }
    }

    private void appendDigit(String digit) { // Логика безопасного добавления цифры
        if (hasError) { // Если ранее была ошибка (например, деление на 0)
            clearAll(); // Автоматически сбрасываем состояние ошибки перед вводом нового числа
        }
        String current = displayField.getText(); // Считываем текущий текст на дисплее
        if (startNewNumber) { // Если ожидается ввод нового числа
            displayField.setText(digit); // Заменяем текст на новую цифру
            startNewNumber = false; // Сбрасываем флаг начала нового числа
        } else { // Если продолжаем дописывать цифры к текущему числу
            if ("0".equals(current)) { // Предотвращаем ввод ведущих нулей вида "0005"
                displayField.setText(digit); // Заменяем единственный ноль на новую цифру
            } else if ("-0".equals(current)) { // Предотвращаем ввод вида "-05"
                displayField.setText("-" + digit); // Заменяем "-0" на "-цифра"
            } else {
                displayField.setText(current + digit); // Дописываем цифру в конец числа
            }
        }
    }

    private void appendDot() { // Логика безопасного добавления десятичной точки
        if (hasError) { // Если была ошибка
            clearAll(); // Сбрасываем состояние
        }
        if (startNewNumber) { // Если точка нажата в начале ввода нового числа
            displayField.setText("0."); // Автоматически подставляем "0." вместо некорректного "."
            startNewNumber = false; // Число начато
            return; // Завершаем метод
        }
        String current = displayField.getText(); // Считываем текущий текст дисплея
        if (!current.contains(".")) { // Проверяем, что точки в числе ещё нет (запрет двух точек "1.2.3")
            displayField.setText(current + "."); // Добавляем точку в конец числа
        }
    }

    private void toggleSign() { // Логика смены знака числа (работа с положительными и отрицательными числами)
        if (hasError) { // Если была ошибка
            clearAll(); // Сбрасываем состояние
            return; // Выходим
        }
        String current = displayField.getText(); // Получаем текущее значение на экране
        if ("0".equals(current) || "0.".equals(current)) { // Ноль не меняет знак
            return; // Ничего не делаем
        }
        if (current.startsWith("-")) { // Если число уже отрицательное
            displayField.setText(current.substring(1)); // Убираем знак минус спереди
        } else { // Если число положительное
            displayField.setText("-" + current); // Добавляем знак минус спереди
        }
        startNewNumber = false; // Пользователь редактирует текущее число
    }

    private void backspace() { // Логика удаления последнего символа
        if (hasError) { // Если на экране ошибка
            clearAll(); // Сбрасываем всё
            return; // Выходим
        }
        if (startNewNumber) { // Если число ещё не начали вводить заново
            return; // Не стираем уже зафиксированный результат
        }
        String current = displayField.getText(); // Получаем текущий текст
        if (current.length() <= 1 || (current.length() == 2 && current.startsWith("-"))) { // Если осталась 1 цифра или "-цифра"
            displayField.setText("0"); // Возвращаем дисплей к безопасному нулю
            startNewNumber = true; // Следующая цифра заменит ноль
        } else {
            displayField.setText(current.substring(0, current.length() - 1)); // Отрезаем последний символ
        }
    }

    private void clearAll() { // Полный сброс калькулятора в исходное состояние
        firstOperand = 0.0; // Обнуляем первый операнд
        pendingOperator = ""; // Очищаем ожидающий оператор
        startNewNumber = true; // Готовы к вводу нового числа
        hasError = false; // Снимаем флаг ошибки
        displayField.setText("0"); // Выводим "0" на дисплей
        statusLabel.setStyle("-fx-text-fill: #555555; -fx-font-size: 13px;"); // Возвращаем обычный серый цвет статуса
        statusLabel.setText("Готов к работе"); // Обновляем текст статуса
    }

    private void applyOperator(String newOperator) { // Обработка последовательного выполнения операций
        if (hasError) { // Если калькулятор в состоянии ошибки
            clearAll(); // Сбрасываем ошибку
        }
        double currentValue = parseDisplayValue(); // Считываем текущее вещественное число с экрана

        if (!pendingOperator.isEmpty() && !startNewNumber) { // Если уже был выбран оператор и введено второе число
            if (!executeCalculation(currentValue)) { // Выполняем предыдущую операцию последовательно
                return; // Если произошла ошибка (деление на 0), прерываем выполнение
            }
        } else {
            firstOperand = currentValue; // Запоминаем первое число (или перезаписываем оператор, если число не менялось)
        }

        pendingOperator = newOperator; // Сохраняем новый оператор
        startNewNumber = true; // Следующий ввод цифр начнёт второй операнд
        statusLabel.setStyle("-fx-text-fill: #555555; -fx-font-size: 13px;"); // Обычный стиль строки состояния
        statusLabel.setText(formatNumber(firstOperand) + " " + pendingOperator); // Показываем накопленный результат и оператор
    }

    private void calculateFinalResult() { // Вычисление результата по нажатию '=' или Enter
        if (hasError || pendingOperator.isEmpty()) { // Если ошибка или операция не выбрана
            return; // Ничего не делаем
        }
        double secondOperand = parseDisplayValue(); // Считываем второй операнд с дисплея
        String expression = formatNumber(firstOperand) + " " + pendingOperator + " " + formatNumber(secondOperand) + " ="; // Формируем строку выражения

        if (executeCalculation(secondOperand)) { // Пытаемся выполнить вычисление
            statusLabel.setText(expression); // Показываем завершённое выражение в статусе
            pendingOperator = ""; // Сбрасываем ожидающий оператор
            startNewNumber = true; // Следующий ввод цифры начнёт новое вычисление
        }
    }

    private boolean executeCalculation(double secondOperand) { // Выполнение арифметического действия с проверкой деления на ноль
        double result; // Переменная для результата
        switch (pendingOperator) { // Выбираем действие по оператору
            case "+" -> result = firstOperand + secondOperand; // Сложение
            case "-" -> result = firstOperand - secondOperand; // Вычитание
            case "*" -> result = firstOperand * secondOperand; // Умножение
            case "/" -> { // Деление
                if (secondOperand == 0.0) { // Проверка деления на ноль
                    showError("Ошибка: деление на ноль невозможно"); // Выводим понятное сообщение об ошибке
                    return false; // Возвращаем false как признак ошибки
                }
                result = firstOperand / secondOperand; // Выполняем деление
            }
            default -> result = secondOperand; // Запасной вариант
        }

        if (Double.isNaN(result) || Double.isInfinite(result)) { // Проверка на переполнение Double
            showError("Ошибка: недопустимый результат"); // Выводим сообщение об ошибке
            return false; // Возвращаем признак ошибки
        }

        firstOperand = result; // Сохраняем результат как первый операнд для цепочки вычислений
        displayField.setText(formatNumber(result)); // Выводим отформатированный результат на дисплей
        return true; // Операция прошла успешно
    }

    private void showError(String message) { // Перевод калькулятора в режим отображения ошибки
        hasError = true; // Устанавливаем флаг ошибки
        pendingOperator = ""; // Сбрасываем оператор
        startNewNumber = true; // Следующий ввод начнётся с чистого листа
        displayField.setText("Ошибка"); // Пишем "Ошибка" на основном дисплее
        statusLabel.setStyle("-fx-text-fill: #d32f2f; -fx-font-weight: bold; -fx-font-size: 13px;"); // Выделяем статус красным цветом
        statusLabel.setText(message); // Выводим подробный текст ошибки
    }

    private double parseDisplayValue() { // Безопасный парсинг числа с дисплея
        String text = displayField.getText(); // Берём текст с экрана
        if (text.endsWith(".")) { // Если пользователь нажал оператор сразу после точки (например "5.")
            text = text.substring(0, text.length() - 1); // Убираем висящую точку
        }
        if ("-".equals(text) || text.isEmpty()) { // Защита от пустой строки или одинокого минуса
            return 0.0; // Возвращаем 0.0
        }
        return Double.parseDouble(text); // Преобразуем строку в вещественное число double
    }

    private String formatNumber(double value) { // Форматирование числа без лишних ".0" для целых значений
        if (value == (long) value) { // Если дробная часть равна нулю
            return String.format("%d", (long) value); // Выводим как целое число
        }
        return String.valueOf(value); // Иначе выводим как вещественное число
    }
}