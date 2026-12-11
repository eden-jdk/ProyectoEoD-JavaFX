package finaldata.controllers;

import finaldata.services.GrafoService;
import finaldata.services.GrafoService.ResultadoRuta;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javafx.fxml.FXML;
import javafx.geometry.Point2D;
import javafx.scene.Cursor;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import net.datastructures.Edge;
import net.datastructures.Vertex;

public class GrafosController {

    private final GrafoService service = new GrafoService();
    private final Map<String, Point2D> posiciones = new HashMap<>();

    private Set<String> verticesResaltados = new HashSet<>();
    private Set<String> aristasResaltadas = new HashSet<>();

    @FXML private TextField txtVertice;
    @FXML private ComboBox<String> cmbOrigen;
    @FXML private ComboBox<String> cmbDestino;
    @FXML private TextField txtPeso;

    @FXML private ComboBox<String> cmbAlgInicio;
    @FXML private ComboBox<String> cmbAlgFin;

    @FXML private Label lblEstado;
    @FXML private Label lblResultado;
    @FXML private Pane lienzoGrafo;

    @FXML
    public void initialize() {
        redibujarGrafo();
    }

    @FXML
    private void accionAgregarVertice() {
        String nombre = txtVertice.getText().trim().toUpperCase();
        if (nombre.isEmpty()) {
            lblEstado.setText("Aviso: Escribe un identificador para el vértice (ej. A, B, C).");
            return;
        }
        if (service.agregarVertice(nombre)) {
            limpiarResaltados();
            txtVertice.clear();
            recalcularLayoutCircular();
            actualizarCombos();
            actualizarEstado("Vértice '" + nombre + "' agregado.");
            redibujarGrafo();
        } else {
            lblEstado.setText("Aviso: El vértice '" + nombre + "' ya existe.");
        }
    }

    @FXML
    private void accionAgregarArista() {
        String origen = cmbOrigen.getValue();
        String destino = cmbDestino.getValue();
        String pesoStr = txtPeso.getText().trim();

        int peso;
        try {
            peso = Integer.parseInt(pesoStr);
        } catch (NumberFormatException e) {
            lblEstado.setText("Error: Ingresa un peso numérico entero válido.");
            return;
        }

        String res = service.agregarArista(origen, destino, peso);
        if ("OK".equals(res)) {
            limpiarResaltados();
            txtPeso.clear();
            actualizarEstado("Arista (" + origen + " — " + destino + ") con peso " + peso + " agregada.");
            redibujarGrafo();
        } else {
            lblEstado.setText("Aviso: " + res);
        }
    }

    @FXML
    private void accionCargarEjemplo() {
        service.reiniciar();
        posiciones.clear();
        limpiarResaltados();

        String[] nodos = {"A", "B", "C", "D", "E", "F"};
        for (String n : nodos) {
            service.agregarVertice(n);
        }

        service.agregarArista("A", "B", 4);
        service.agregarArista("A", "C", 2);
        service.agregarArista("B", "C", 1);
        service.agregarArista("B", "D", 5);
        service.agregarArista("C", "D", 8);
        service.agregarArista("C", "E", 10);
        service.agregarArista("D", "E", 2);
        service.agregarArista("D", "F", 6);
        service.agregarArista("E", "F", 3);

        recalcularLayoutCircular();
        actualizarCombos();
        cmbAlgInicio.setValue("A");
        cmbAlgFin.setValue("F");

        actualizarEstado("Grafo ponderado de ejemplo cargado (6 vértices, 9 aristas).");
        lblResultado.setText("Resultado de algoritmo: Selecciona BFS, DFS o Ruta Más Corta.");
        redibujarGrafo();
    }

    @FXML
    private void accionLimpiar() {
        service.reiniciar();
        posiciones.clear();
        limpiarResaltados();
        actualizarCombos();
        actualizarEstado("Grafo limpiado.");
        lblResultado.setText("Resultado de algoritmo: [ ]");
        redibujarGrafo();
    }

    @FXML
    private void accionBFS() {
        String inicio = cmbAlgInicio.getValue();
        if (inicio == null) {
            lblResultado.setText("Aviso: Selecciona un vértice de inicio para BFS.");
            return;
        }
        List<String> recorrido = service.recorridoBFS(inicio);
        limpiarResaltados();
        verticesResaltados.addAll(recorrido);
        lblResultado.setText("Recorrido BFS desde " + inicio + ": " + String.join(" → ", recorrido));
        redibujarGrafo();
    }

    @FXML
    private void accionDFS() {
        String inicio = cmbAlgInicio.getValue();
        if (inicio == null) {
            lblResultado.setText("Aviso: Selecciona un vértice de inicio para DFS.");
            return;
        }
        List<String> recorrido = service.recorridoDFS(inicio);
        limpiarResaltados();
        verticesResaltados.addAll(recorrido);
        lblResultado.setText("Recorrido DFS desde " + inicio + ": " + String.join(" → ", recorrido));
        redibujarGrafo();
    }

    @FXML
    private void accionDijkstra() {
        String inicio = cmbAlgInicio.getValue();
        String fin = cmbAlgFin.getValue();
        if (inicio == null || fin == null) {
            lblResultado.setText("Aviso: Selecciona vértice de Inicio y Destino para calcular la ruta.");
            return;
        }

        ResultadoRuta ruta = service.rutaMasCortaDijkstra(inicio, fin);
        limpiarResaltados();

        if (ruta == null) {
            lblResultado.setText("Dijkstra: No existe un camino conectado entre " + inicio + " y " + fin + ".");
        } else {
            verticesResaltados.addAll(ruta.camino);
            for (int i = 0; i < ruta.camino.size() - 1; i++) {
                aristasResaltadas.add(claveArista(ruta.camino.get(i), ruta.camino.get(i + 1)));
            }
            lblResultado.setText("Ruta óptima (" + inicio + " → " + fin + "): "
                    + String.join(" → ", ruta.camino) + "  |  Costo total: " + ruta.costoTotal);
        }
        redibujarGrafo();
    }

    // ==================== UTILIDADES Y RENDERIZADO ====================
    private void limpiarResaltados() {
        verticesResaltados.clear();
        aristasResaltadas.clear();
    }

    private String claveArista(String u, String v) {
        return (u.compareTo(v) < 0) ? u + "-" + v : v + "-" + u;
    }

    private void actualizarCombos() {
        List<String> nombres = service.getNombresVertices();
        cmbOrigen.getItems().setAll(nombres);
        cmbDestino.getItems().setAll(nombres);
        cmbAlgInicio.getItems().setAll(nombres);
        cmbAlgFin.getItems().setAll(nombres);
    }

    private void actualizarEstado(String msg) {
        lblEstado.setText(msg + "  |  Vértices (V): " + service.getNumVertices() + "  |  Aristas (E): " + service.getNumAristas());
    }

    private void recalcularLayoutCircular() {
        List<String> nombres = service.getNombresVertices();
        int n = nombres.size();
        if (n == 0) return;

        double ancho = lienzoGrafo.getWidth() > 100 ? lienzoGrafo.getWidth() : 740;
        double alto = lienzoGrafo.getHeight() > 100 ? lienzoGrafo.getHeight() : 350;
        double cx = ancho / 2.0;
        double cy = alto / 2.0;
        double radio = Math.min(cx, cy) - 55.0;

        for (int i = 0; i < n; i++) {
            double angulo = 2 * Math.PI * i / n - Math.PI / 2;
            double x = cx + radio * Math.cos(angulo);
            double y = cy + radio * Math.sin(angulo);
            posiciones.put(nombres.get(i), new Point2D(x, y));
        }
    }

    private void redibujarGrafo() {
        lienzoGrafo.getChildren().clear();
        List<String> nombres = service.getNombresVertices();

        if (nombres.isEmpty()) {
            Label vacio = new Label("Grafo vacío — Agrega vértices o presiona 'Cargar Ejemplo'.");
            vacio.getStyleClass().add("page-subtitle");
            vacio.setLayoutX(24);
            vacio.setLayoutY(24);
            lienzoGrafo.getChildren().add(vacio);
            return;
        }

        // 1. Dibujar Aristas y Pesos
        for (Edge<Integer> arista : service.getGrafo().edges()) {
            Vertex<String>[] extremos = service.getGrafo().endVertices(arista);
            String u = extremos[0].getElement();
            String v = extremos[1].getElement();

            Point2D p1 = posiciones.get(u);
            Point2D p2 = posiciones.get(v);
            if (p1 == null || p2 == null) continue;

            boolean resaltada = aristasResaltadas.contains(claveArista(u, v));

            Line linea = new Line(p1.getX(), p1.getY(), p2.getX(), p2.getY());
            linea.setStroke(resaltada ? Color.web("#22c55e") : Color.web("#64748b"));
            linea.setStrokeWidth(resaltada ? 3.5 : 2.0);
            lienzoGrafo.getChildren().add(linea);

            // Etiqueta del peso en el punto medio
            double midX = (p1.getX() + p2.getX()) / 2.0;
            double midY = (p1.getY() + p2.getY()) / 2.0;
            Label lblPeso = new Label(String.valueOf(arista.getElement()));
            lblPeso.setStyle("-fx-background-color: #0f172a; -fx-text-fill: "
                    + (resaltada ? "#4ade80;" : "#f8fafc;")
                    + " -fx-padding: 2 6 2 6; -fx-background-radius: 6; -fx-border-color: #334155; -fx-border-radius: 6; -fx-font-weight: bold; -fx-font-size: 11px;");
            lblPeso.setLayoutX(midX - 12);
            lblPeso.setLayoutY(midY - 11);
            lienzoGrafo.getChildren().add(lblPeso);
        }

        // 2. Dibujar Vértices (arrastrables con el mouse)
        for (String nombre : nombres) {
            Point2D p = posiciones.get(nombre);
            if (p == null) continue;

            boolean resaltado = verticesResaltados.contains(nombre);

            Circle circulo = new Circle(22);
            circulo.setFill(resaltado ? Color.web("#16a34a") : Color.web("#2563eb"));
            circulo.setStroke(resaltado ? Color.web("#86efac") : Color.web("#93c5fd"));
            circulo.setStrokeWidth(2.5);

            Label lblNombre = new Label(nombre);
            lblNombre.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;");

            StackPane nodo = new StackPane(circulo, lblNombre);
            nodo.setPrefSize(44, 44);
            nodo.setLayoutX(p.getX() - 22);
            nodo.setLayoutY(p.getY() - 22);
            nodo.setCursor(Cursor.HAND);

            // Permitir arrastrar el vértice libremente
            nodo.setOnMouseDragged(e -> {
                double nuevoX = Math.max(25, Math.min(lienzoGrafo.getWidth() - 25, e.getSceneX() - lienzoGrafo.localToScene(0, 0).getX()));
                double nuevoY = Math.max(25, Math.min(lienzoGrafo.getHeight() - 25, e.getSceneY() - lienzoGrafo.localToScene(0, 0).getY()));
                posiciones.put(nombre, new Point2D(nuevoX, nuevoY));
                redibujarGrafo();
            });

            lienzoGrafo.getChildren().add(nodo);
        }
    }
}