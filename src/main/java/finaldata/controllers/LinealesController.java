package finaldata.controllers;

import finaldata.services.LinealesService;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class LinealesController {

    private final LinealesService service = new LinealesService();

    // Controles Pila
    @FXML private TextField txtPila;
    @FXML private Label lblEstadoPila;
    @FXML private VBox contenedorVisualPila;

    // Controles Cola
    @FXML private TextField txtCola;
    @FXML private Label lblEstadoCola;
    @FXML private HBox contenedorVisualCola;

    // Controles Lista
    @FXML private TextField txtLista;
    @FXML private Label lblEstadoLista;
    @FXML private HBox contenedorVisualLista;

    @FXML
    public void initialize() {
        renderizarPila();
        renderizarCola();
        renderizarLista();
    }

    // ==================== ACCIONES PILA ====================
    @FXML
    private void accionPush() {
        String valor = txtPila.getText().trim();
        if (valor.isEmpty()) {
            lblEstadoPila.setText("Aviso: Escribe un valor antes de hacer Push.");
            return;
        }
        service.pushPila(valor);
        txtPila.clear();
        lblEstadoPila.setText("Push(\"" + valor + "\") ejecutado • Tamaño: " + service.sizePila());
        renderizarPila();
    }

    @FXML
    private void accionPop() {
        String eliminado = service.popPila();
        if (eliminado == null) {
            lblEstadoPila.setText("Aviso: La pila está vacía, no hay elementos para extraer.");
        } else {
            lblEstadoPila.setText("Pop() extrajo: \"" + eliminado + "\" • Tamaño: " + service.sizePila());
        }
        renderizarPila();
    }

    @FXML
    private void accionTop() {
        String tope = service.topPila();
        if (tope == null) {
            lblEstadoPila.setText("Top(): La pila está vacía (null).");
        } else {
            lblEstadoPila.setText("Top(): El elemento en la cima es \"" + tope + "\"");
        }
    }

    @FXML
    private void accionLimpiarPila() {
        service.limpiarPila();
        lblEstadoPila.setText("Pila vaciada correctamente (Tamaño: 0).");
        renderizarPila();
    }

    private void renderizarPila() {
        contenedorVisualPila.getChildren().clear();
        List<String> items = service.obtenerElementosPila();
        if (items.isEmpty()) {
            Label vacio = new Label("Pila vacía — Usa Push para apilar elementos arriba.");
            vacio.getStyleClass().add("page-subtitle");
            contenedorVisualPila.getChildren().add(vacio);
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            String etiqueta = (i == 0) ? "⬆ TOPE: " + items.get(i) : items.get(i);
            Label nodo = new Label(etiqueta);
            nodo.getStyleClass().add(i == 0 ? "node-block-highlight" : "node-block");
            nodo.setMinWidth(260);
            contenedorVisualPila.getChildren().add(nodo);
        }
    }

    // ==================== ACCIONES COLA ====================
    @FXML
    private void accionEnqueue() {
        String valor = txtCola.getText().trim();
        if (valor.isEmpty()) {
            lblEstadoCola.setText("Aviso: Escribe un valor antes de encolar.");
            return;
        }
        service.enqueueCola(valor);
        txtCola.clear();
        lblEstadoCola.setText("Enqueue(\"" + valor + "\") ejecutado • Tamaño: " + service.sizeCola());
        renderizarCola();
    }

    @FXML
    private void accionDequeue() {
        String atendido = service.dequeueCola();
        if (atendido == null) {
            lblEstadoCola.setText("Aviso: La cola está vacía.");
        } else {
            lblEstadoCola.setText("Dequeue() atendió: \"" + atendido + "\" • Tamaño: " + service.sizeCola());
        }
        renderizarCola();
    }

    @FXML
    private void accionFirst() {
        String primero = service.firstCola();
        if (primero == null) {
            lblEstadoCola.setText("First(): La cola está vacía (null).");
        } else {
            lblEstadoCola.setText("First(): El primer elemento en fila es \"" + primero + "\"");
        }
    }

    @FXML
    private void accionLimpiarCola() {
        service.limpiarCola();
        lblEstadoCola.setText("Cola vaciada correctamente (Tamaño: 0).");
        renderizarCola();
    }

    private void renderizarCola() {
        contenedorVisualCola.getChildren().clear();
        List<String> items = service.obtenerElementosCola();
        if (items.isEmpty()) {
            Label vacio = new Label("Cola vacía — Usa Enqueue para agregar elementos al final.");
            vacio.getStyleClass().add("page-subtitle");
            contenedorVisualCola.getChildren().add(vacio);
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            String texto = (i == 0) ? "FRENTE: " + items.get(i) : items.get(i);
            Label nodo = new Label(texto);
            nodo.getStyleClass().add(i == 0 ? "node-block-highlight" : "node-block");
            contenedorVisualCola.getChildren().add(nodo);

            if (i < items.size() - 1) {
                Label flecha = new Label("→");
                flecha.getStyleClass().add("page-title");
                contenedorVisualCola.getChildren().add(flecha);
            }
        }
    }

    // ==================== ACCIONES LISTA POSICIONAL ====================
    @FXML
    private void accionAddFirst() {
        String valor = txtLista.getText().trim();
        if (valor.isEmpty()) {
            lblEstadoLista.setText("Aviso: Escribe un valor antes de insertar.");
            return;
        }
        service.addFirstLista(valor);
        txtLista.clear();
        lblEstadoLista.setText("AddFirst(\"" + valor + "\") ejecutado • Tamaño: " + service.sizeLista());
        renderizarLista();
    }

    @FXML
    private void accionAddLast() {
        String valor = txtLista.getText().trim();
        if (valor.isEmpty()) {
            lblEstadoLista.setText("Aviso: Escribe un valor antes de insertar.");
            return;
        }
        service.addLastLista(valor);
        txtLista.clear();
        lblEstadoLista.setText("AddLast(\"" + valor + "\") ejecutado • Tamaño: " + service.sizeLista());
        renderizarLista();
    }

    @FXML
    private void accionRemoveFirst() {
        String eliminado = service.removeFirstLista();
        lblEstadoLista.setText(eliminado == null
                ? "Aviso: La lista está vacía."
                : "RemoveFirst() eliminó: \"" + eliminado + "\" • Tamaño: " + service.sizeLista());
        renderizarLista();
    }

    @FXML
    private void accionRemoveLast() {
        String eliminado = service.removeLastLista();
        lblEstadoLista.setText(eliminado == null
                ? "Aviso: La lista está vacía."
                : "RemoveLast() eliminó: \"" + eliminado + "\" • Tamaño: " + service.sizeLista());
        renderizarLista();
    }

    @FXML
    private void accionLimpiarLista() {
        service.limpiarLista();
        lblEstadoLista.setText("Lista vaciada correctamente (Tamaño: 0).");
        renderizarLista();
    }

    private void renderizarLista() {
        contenedorVisualLista.getChildren().clear();
        List<String> items = service.obtenerElementosLista();
        if (items.isEmpty()) {
            Label vacio = new Label("Lista vacía — Inserta nodos al inicio (AddFirst) o al final (AddLast).");
            vacio.getStyleClass().add("page-subtitle");
            contenedorVisualLista.getChildren().add(vacio);
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            Label nodo = new Label("[" + i + "] " + items.get(i));
            nodo.getStyleClass().add("node-block");
            contenedorVisualLista.getChildren().add(nodo);

            if (i < items.size() - 1) {
                Label enlace = new Label("⇄");
                enlace.getStyleClass().add("page-title");
                contenedorVisualLista.getChildren().add(enlace);
            }
        }
    }
}