package finaldata.controllers;

import finaldata.services.ArbolService;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import net.datastructures.Position;

public class ArbolesController {

    private final ArbolService service = new ArbolService();
    private Integer nodoResaltado = null;

    @FXML private TextField txtValor;
    @FXML private Label lblEstado;
    @FXML private Label lblRecorrido;
    @FXML private Pane lienzoArbol;

    @FXML
    public void initialize() {
        // Redibujar automáticamente si cambia el ancho del panel
        lienzoArbol.widthProperty().addListener((obs, oldVal, newVal) -> redibujarArbol());
        redibujarArbol();
    }

    @FXML
    private void accionInsertar() {
        Integer valor = leerEntero();
        if (valor == null) return;

        nodoResaltado = null;
        boolean insertado = service.insertar(valor);
        txtValor.clear();

        if (insertado) {
            actualizarEstado("Nodo " + valor + " insertado correctamente.");
        } else {
            actualizarEstado("Aviso: El valor " + valor + " ya existe en el árbol.");
        }
        redibujarArbol();
    }

    @FXML
    private void accionBuscar() {
        Integer valor = leerEntero();
        if (valor == null) return;

        boolean encontrado = service.buscar(valor);
        txtValor.clear();

        if (encontrado) {
            nodoResaltado = valor;
            actualizarEstado("Búsqueda exitosa: El nodo " + valor + " se encuentra en el árbol (resaltado en verde).");
        } else {
            nodoResaltado = null;
            actualizarEstado("Búsqueda sin éxito: El valor " + valor + " no existe en el árbol.");
        }
        redibujarArbol();
    }

    @FXML
    private void accionCargarEjemplo() {
        service.reiniciar();
        nodoResaltado = null;
        int[] valoresEjemplo = {50, 30, 70, 20, 40, 60, 80};
        for (int v : valoresEjemplo) {
            service.insertar(v);
        }
        actualizarEstado("Árbol de ejemplo cargado (50, 30, 70, 20, 40, 60, 80).");
        lblRecorrido.setText("Salida de recorrido: Selecciona un botón de recorrido arriba.");
        redibujarArbol();
    }

    @FXML
    private void accionLimpiar() {
        service.reiniciar();
        nodoResaltado = null;
        actualizarEstado("Árbol limpiado.");
        lblRecorrido.setText("Salida de recorrido: [ ]");
        redibujarArbol();
    }

    @FXML
    private void accionPreorden() {
        mostrarRecorrido("Preorden (Raíz - Izq - Der)", service.recorridoPreorden());
    }

    @FXML
    private void accionInorden() {
        mostrarRecorrido("Inorden (Izq - Raíz - Der)", service.recorridoInorden());
    }

    @FXML
    private void accionPostorden() {
        mostrarRecorrido("Postorden (Izq - Der - Raíz)", service.recorridoPostorden());
    }

    @FXML
    private void accionNiveles() {
        mostrarRecorrido("Por Niveles (BFS)", service.recorridoNiveles());
    }

    private void mostrarRecorrido(String nombre, List<Integer> secuencia) {
        lblRecorrido.setText(nombre + ": " + secuencia.toString());
    }

    private Integer leerEntero() {
        String texto = txtValor.getText().trim();
        if (texto.isEmpty()) {
            lblEstado.setText("Aviso: Ingresa un número entero válido.");
            return null;
        }
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            lblEstado.setText("Error: '" + texto + "' no es un número entero.");
            return null;
        }
    }

    private void actualizarEstado(String mensaje) {
        lblEstado.setText(mensaje + "  |  Nodos: " + service.obtenerTamano() + "  |  Altura: " + service.obtenerAltura());
    }

    // ==================== DIBUJO RECURSIVO EN EL LIENZO ====================
    private void redibujarArbol() {
        lienzoArbol.getChildren().clear();
        if (service.getArbol().isEmpty()) {
            Label vacio = new Label("Árbol vacío — Inserta un número o presiona 'Cargar Ejemplo'.");
            vacio.getStyleClass().add("page-subtitle");
            vacio.setLayoutX(24);
            vacio.setLayoutY(24);
            lienzoArbol.getChildren().add(vacio);
            return;
        }

        double anchoDisponible = lienzoArbol.getWidth() > 100 ? lienzoArbol.getWidth() : 740;
        double xRaiz = anchoDisponible / 2.0;
        double yRaiz = 45.0;
        double separacionInicial = anchoDisponible / 4.2;

        dibujarSubarbolRecursivo(service.getArbol().root(), xRaiz, yRaiz, separacionInicial);
    }

    private void dibujarSubarbolRecursivo(Position<Integer> nodo, double x, double y, double sepHorizontal) {
        if (nodo == null) return;

        double saltoVertical = 68.0;
        Position<Integer> izq = service.getArbol().left(nodo);
        Position<Integer> der = service.getArbol().right(nodo);

        // 1. Dibujar ramas primero para que queden detrás de los círculos
        if (izq != null) {
            double xIzq = x - sepHorizontal;
            double yIzq = y + saltoVertical;
            Line lineaIzq = new Line(x, y, xIzq, yIzq);
            lineaIzq.setStroke(Color.web("#64748b"));
            lineaIzq.setStrokeWidth(2.0);
            lienzoArbol.getChildren().add(lineaIzq);
            dibujarSubarbolRecursivo(izq, xIzq, yIzq, sepHorizontal / 2.0);
        }

        if (der != null) {
            double xDer = x + sepHorizontal;
            double yDer = y + saltoVertical;
            Line lineaDer = new Line(x, y, xDer, yDer);
            lineaDer.setStroke(Color.web("#64748b"));
            lineaDer.setStrokeWidth(2.0);
            lienzoArbol.getChildren().add(lineaDer);
            dibujarSubarbolRecursivo(der, xDer, yDer, sepHorizontal / 2.0);
        }

        // 2. Dibujar el círculo del nodo y su valor centrado
        boolean esResaltado = nodoResaltado != null && nodoResaltado.equals(nodo.getElement());
        Circle circulo = new Circle(20);
        circulo.setFill(esResaltado ? Color.web("#16a34a") : Color.web("#2563eb"));
        circulo.setStroke(esResaltado ? Color.web("#86efac") : Color.web("#93c5fd"));
        circulo.setStrokeWidth(2.0);

        Label etiqueta = new Label(String.valueOf(nodo.getElement()));
        etiqueta.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13px;");

        StackPane nodoVisual = new StackPane(circulo, etiqueta);
        nodoVisual.setPrefSize(40, 40);
        nodoVisual.setLayoutX(x - 20);
        nodoVisual.setLayoutY(y - 20);

        lienzoArbol.getChildren().add(nodoVisual);
    }
}