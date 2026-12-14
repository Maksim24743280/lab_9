package com.example.geometry2d; // Объявление пакета геометрических фигур

import javafx.scene.canvas.GraphicsContext; // Импорт графического контекста холста
import javafx.scene.paint.Color; // Импорт класса цвета

public class RectangleFigure extends Figure { // Класс прямоугольника, наследующий базовую фигуру

    private final double width; // Ширина прямоугольника
    private final double height; // Высота прямоугольника

    public RectangleFigure(double x, double y, double width, double height, Color color) { // Конструктор прямоугольника
        super(x, y, color); // Передаём координаты центра и цвет в родительский конструктор
        this.width = width; // Сохраняем ширину
        this.height = height; // Сохраняем высоту
    }

    @Override
    public void draw(GraphicsContext gc) { // Реализация отрисовки прямоугольника на холсте
        double left = x - width / 2.0; // Вычисляем левую границу относительно центра X
        double top = y - height / 2.0; // Вычисляем верхнюю границу относительно центра Y
        gc.setFill(color); // Устанавливаем цвет заливки
        gc.fillRect(left, top, width, height); // Рисуем заполненный прямоугольник
        gc.setStroke(Color.BLACK); // Устанавливаем чёрный цвет контура
        gc.setLineWidth(1.5); // Устанавливаем толщину обводки
        gc.strokeRect(left, top, width, height); // Рисуем рамку прямоугольника
    }

    @Override
    public boolean contains(double px, double py) { // Проверка попадания курсора внутрь прямоугольника
        double halfW = width / 2.0; // Половина ширины
        double halfH = height / 2.0; // Половина высоты
        return px >= x - halfW && px <= x + halfW && py >= y - halfH && py <= y + halfH; // Проверка попадания в границы X и Y
    }
}