package com.example.shapesapp; // Объявление пакета приложения для работы с фигурами

import com.example.geometry2d.CircleFigure; // Импорт класса круга из нашего пакета geometry2d
import com.example.geometry2d.Figure; // Импорт базового класса фигуры из пакета geometry2d
import com.example.geometry2d.RectangleFigure; // Импорт класса прямоугольника из пакета geometry2d
import javafx.fxml.FXML; // Импорт аннотации FXML
import javafx.scene.canvas.Canvas; // Импорт элемента холста Canvas
import javafx.scene.canvas.GraphicsContext; // Импорт графического контекста для рисования
import javafx.scene.input.MouseButton; // Импорт перечисления кнопок мыши (PRIMARY, SECONDARY)
import javafx.scene.input.MouseEvent; // Импорт события мыши
import javafx.scene.layout.Pane; // Импорт контейнера Pane
import javafx.scene.paint.Color; // Импорт класса цвета

import java.util.ArrayList; // Импорт динамического списка для хранения порядка наложения фигур (z-order)
import java.util.List; // Импорт интерфейса списка
import java.util.Random; // Импорт генератора случайных чисел

public class ShapesController {

    @FXML
    private Pane canvasContainer; // Контейнер-обёртка вокруг холста из FXML

    @FXML
    private Canvas drawingCanvas; // Холст для отрисовки геометрических фигур из FXML

    // Список фигур определяет порядок наложения (z-order): индекс 0 — самый нижний слой, конец списка — передний план
    private final List<Figure> figures = new ArrayList<>();
    private final Random random = new Random(); // Генератор случайных координат, размеров и цветов

    private Figure draggedFigure = null; // Ссылка на фигуру, которую пользователь сейчас перетаскивает ЛКМ
    private double lastMouseX; // Предыдущая координата X курсора мыши при перетаскивании
    private double lastMouseY; // Предыдущая координата Y курсора мыши при перетаскивании

    @FXML
    public void initialize() { // Метод автоматической инициализации контроллера после загрузки FXML
        // Привязываем ширину и высоту холста к размерам контейнера, чтобы при растягивании окна холст не обрезался
        drawingCanvas.widthProperty().bind(canvasContainer.widthProperty());
        drawingCanvas.heightProperty().bind(canvasContainer.heightProperty());

        // Перерисовываем все фигуры каждый раз, когда меняется ширина или высота холста
        drawingCanvas.widthProperty().addListener((obs, oldVal, newVal) -> redraw());
        drawingCanvas.heightProperty().addListener((obs, oldVal, newVal) -> redraw());

        // Регистрируем обработчики событий мыши на холсте
        drawingCanvas.setOnMousePressed(this::onMousePressed); // Нажатие кнопки мыши
        drawingCanvas.setOnMouseDragged(this::onMouseDragged); // Перемещение мыши с зажатой кнопкой
        drawingCanvas.setOnMouseReleased(this::onMouseReleased); // Отпускание кнопки мыши
    }

    @FXML
    private void onAddCircle() { // Обработчик нажатия кнопки «Добавить круг»
        double w = Math.max(drawingCanvas.getWidth(), 100); // Текущая ширина холста (с защитой от нуля при старте)
        double h = Math.max(drawingCanvas.getHeight(), 100); // Текущая высота холста
        double radius = 20 + random.nextDouble() * 40; // Случайный радиус от 20 до 60 пикселей
        // Случайные координаты центра так, чтобы круг полностью помещался в пределах видимого холста
        double x = radius + random.nextDouble() * Math.max(1, w - 2 * radius);
        double y = radius + random.nextDouble() * Math.max(1, h - 2 * radius);

        figures.add(new CircleFigure(x, y, radius, randomColor())); // Создаём круг и помещаем в конец списка (на передний план)
        redraw(); // Перерисовываем холст
    }

    @FXML
    private void onAddRectangle() { // Обработчик нажатия кнопки «Добавить прямоугольник»
        double w = Math.max(drawingCanvas.getWidth(), 100); // Текущая ширина холста
        double h = Math.max(drawingCanvas.getHeight(), 100); // Текущая высота холста
        double rectW = 40 + random.nextDouble() * 80; // Случайная ширина прямоугольника от 40 до 120 пикселей
        double rectH = 30 + random.nextDouble() * 70; // Случайная высота прямоугольника от 30 до 100 пикселей
        // Случайные координаты центра прямоугольника внутри границ холста
        double x = rectW / 2.0 + random.nextDouble() * Math.max(1, w - rectW);
        double y = rectH / 2.0 + random.nextDouble() * Math.max(1, h - rectH);

        figures.add(new RectangleFigure(x, y, rectW, rectH, randomColor())); // Добавляем прямоугольник на передний план
        redraw(); // Перерисовываем холст
    }

    @FXML
    private void onClearCanvas() { // Обработчик нажатия кнопки «Очистить холст»
        figures.clear(); // Удаляем все фигуры из списка
        draggedFigure = null; // Сбрасываем ссылку на перетаскиваемую фигуру
        redraw(); // Очищаем экран
    }

    private void onMousePressed(MouseEvent event) { // Обработка нажатия кнопки мыши по холсту
        double mx = event.getX(); // Получаем координату X клика
        double my = event.getY(); // Получаем координату Y клика

        // Ищем самую верхнюю фигуру под курсором, проходя список с конца (от переднего плана к заднему)
        Figure hitFigure = findTopFigureAt(mx, my);
        if (hitFigure == null) { // Если кликнули по пустому месту холста
            return; // Ничего не делаем
        }

        if (event.getButton() == MouseButton.PRIMARY) { // Если нажата левая кнопка мыши (ЛКМ)
            // Удаляем захваченную фигуру с её текущей позиции и добавляем в конец списка:
            // она выходит на первый план, а взаимный порядок остальных фигур по оси Z полностью сохраняется
            figures.remove(hitFigure);
            figures.add(hitFigure);

            draggedFigure = hitFigure; // Запоминаем фигуру для перетаскивания
            lastMouseX = mx; // Фиксируем начальную точку X захвата
            lastMouseY = my; // Фиксируем начальную точку Y захвата
            redraw(); // Перерисовываем холст, чтобы фигура сразу отобразилась поверх остальных
        } else if (event.getButton() == MouseButton.SECONDARY) { // Если нажата правая кнопка мыши (ПКМ)
            hitFigure.setColor(randomColor()); // Меняем цвет выбранной фигуры на случайный (порядок Z не трогаем)
            redraw(); // Перерисовываем холст с новым цветом фигуры
        }
    }

    private void onMouseDragged(MouseEvent event) { // Обработка перетаскивания мыши
        if (draggedFigure != null && event.getButton() == MouseButton.PRIMARY) { // Если захвачена фигура и зажата ЛКМ
            double mx = event.getX(); // Текущая координата X мыши
            double my = event.getY(); // Текущая координата Y мыши
            double dx = mx - lastMouseX; // Вычисляем смещение по оси X
            double dy = my - lastMouseY; // Вычисляем смещение по оси Y

            draggedFigure.moveBy(dx, dy); // Сдвигаем фигуру на вектор (dx, dy)
            lastMouseX = mx; // Обновляем последнюю координату X
            lastMouseY = my; // Обновляем последнюю координату Y
            redraw(); // Перерисовываем холст в реальном времени
        }
    }

    private void onMouseReleased(MouseEvent event) { // Обработка отпускания кнопки мыши
        if (event.getButton() == MouseButton.PRIMARY) { // Если отпустили левую кнопку мыши
            draggedFigure = null; // Завершаем перетаскивание фигуры
        }
    }

    private Figure findTopFigureAt(double x, double y) { // Поиск верхней фигуры в заданной точке
        for (int i = figures.size() - 1; i >= 0; i--) { // Обходим список от вершины стека (переднего плана) вниз
            Figure figure = figures.get(i); // Берём очередную фигуру
            if (figure.contains(x, y)) { // Если точка попадает внутрь фигуры
                return figure; // Возвращаем первую найденную (самую верхнюю) фигуру
            }
        }
        return null; // Если ни одна фигура не попала под курсор, возвращаем null
    }

    private void redraw() { // Полная перерисовка всех фигур на холсте
        GraphicsContext gc = drawingCanvas.getGraphicsContext2D(); // Получаем графический контекст 2D
        gc.clearRect(0, 0, drawingCanvas.getWidth(), drawingCanvas.getHeight()); // Очищаем всю область холста
        for (Figure figure : figures) { // Проходим по списку от заднего плана к переднему
            figure.draw(gc); // Отрисовываем каждую фигуру в порядке её z-индекса
        }
    }

    private Color randomColor() { // Генерация яркого случайного цвета
        return Color.color(random.nextDouble(), random.nextDouble(), random.nextDouble()); // Возвращаем случайный RGB-цвет
    }
}