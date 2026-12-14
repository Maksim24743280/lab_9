package com.example.geometry2d; // Объявление пакета геометрических фигур

import javafx.scene.canvas.GraphicsContext; // Импорт графического контекста холста
import javafx.scene.paint.Color; // Импорт класса цвета

public class CircleFigure extends Figure { // Класс круга, наследующий базовую фигуру

    private final double radius; // Радиус круга

    public CircleFigure(double x, double y, double radius, Color color) { // Конструктор круга
        super(x, y, color); // Вызываем конструктор родительского класса Figure
        this.radius = radius; // Сохраняем радиус
    }

    @Override
    public void draw(GraphicsContext gc) { // Реализация отрисовки круга на холсте
        gc.setFill(color); // Устанавливаем цвет заливки
        // Рисуем заполненный овал: в JavaFX координаты задаются от верхнего левого угла описывающего прямоугольника
        gc.fillOval(x - radius, y - radius, radius * 2, radius * 2);
        gc.setStroke(Color.BLACK); // Устанавливаем чёрный цвет для контура
        gc.setLineWidth(1.5); // Устанавливаем толщину линии обводки
        gc.strokeOval(x - radius, y - radius, radius * 2, radius * 2); // Рисуем контур круга
    }

    @Override
    public boolean contains(double px, double py) { // Проверка, находится ли точка курсора внутри круга
        double dx = px - x; // Разница координат по X от центра круга до курсора
        double dy = py - y; // Разница координат по Y от центра круга до курсора
        return dx * dx + dy * dy <= radius * radius; // Уравнение круга: расстояние в квадрате <= радиус в квадрате
    }
}