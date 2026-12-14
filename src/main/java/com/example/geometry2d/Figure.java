package com.example.geometry2d; // Объявление пакета геометрических фигур

import javafx.scene.canvas.GraphicsContext; // Импорт графического контекста для рисования на холсте Canvas
import javafx.scene.paint.Color; // Импорт класса цвета JavaFX

public abstract class Figure { // Абстрактный класс, описывающий общие свойства любой 2D-фигуры

    protected double x; // Координата X центра фигуры на холсте
    protected double y; // Координата Y центра фигуры на холсте
    protected Color color; // Цвет заливки фигуры

    public Figure(double x, double y, Color color) { // Конструктор базовой фигуры
        this.x = x; // Инициализируем координату X
        this.y = y; // Инициализируем координату Y
        this.color = color; // Инициализируем цвет
    }

    public abstract void draw(GraphicsContext gc); // Абстрактный метод отрисовки фигуры на холсте

    public abstract boolean contains(double px, double py); // Абстрактный метод проверки попадания точки (px, py) внутрь фигуры

    public void moveBy(double dx, double dy) { // Метод смещения фигуры на заданную дельту (dx, dy)
        this.x += dx; // Сдвигаем координату X
        this.y += dy; // Сдвигаем координату Y
    }

    public Color getColor() { // Геттер текущего цвета фигуры
        return color; // Возвращаем цвет
    }

    public void setColor(Color color) { // Сеттер для смены цвета фигуры (при клике правой кнопкой мыши)
        this.color = color; // Устанавливаем новый цвет
    }
}