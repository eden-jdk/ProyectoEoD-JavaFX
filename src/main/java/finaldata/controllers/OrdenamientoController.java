package finaldata.controllers;

import finaldata.services.OrdenamientoService;
import finaldata.services.OrdenamientoService.ResultadoBusqueda;
import finaldata.services.OrdenamientoService.ResultadoOrdenamiento;
import java.util.ArrayList;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;

public class OrdenamientoController {

    private final OrdenamientoService service = new OrdenamientoService();
    private int indiceResaltado = -1;

    @FXML private TextField txtDatos;
    @FXML private TextField txtCantidadAleatoria;
    @FXML private TextField txtBuscar;

    @FXML private Label lblEstadoOrden;
    @FXML private Label lblEstadoBusqueda;
    @FXML private FlowPane contenedorArreglo;

    @FXML
    public void initialize() {
        // Precargar un conjunto inicial de demostración
        service.establecerDatos(new Integer[]{42, 15, 88, 7, 63, 29, 91, 12, 54, 30});
        lblEstadoOrden.setText("Lista inicial cargada (10 elementos) • Ordenado: " + (service.isEstaOrdenado() ? "Sí" : "No"));
        renderizarArreglo();
    }

    @FXML
    private void accionCargarManual() {
        String texto = txtDatos.getText().trim();
        if (texto.isEmpty()) {
            lblEstadoOrden.setText("Aviso: Escribe números separados por comas (ej. 10, 4, 25, 8).");
            return;
        }

        String[] partes = texto.split("[,\\s]+");
        List<Integer> lista = new ArrayList<>();
        try {
            for (String p : partes) {
                if (!p.isEmpty()) {
                    lista.add(Integer.parseInt(p.trim()));
                }
            }
        } catch (NumberFormatException e) {
            lblEstadoOrden.setText("Error: Asegúrate de ingresar únicamente números enteros separados por comas.");
            return;
        }

        if (lista.isEmpty()) return;

        indiceResaltado = -1;
        service.establecerDatos(lista.toArray(new Integer[0]));
        lblEstadoOrden.setText("Lista cargada (" + lista.size() + " elementos) • Ordenado: " + (service.isEstaOrdenado() ? "Sí" : "No"));
        lblEstadoBusqueda.setText("Búsqueda: Lista actualizada.");
        renderizarArreglo();
    }

    @FXML
    private void accionGenerarAleatorios() {
        int cantidad = 15;
        String cantStr = txtCantidadAleatoria.getText().trim();
        if (!cantStr.isEmpty()) {
            try {
                cantidad = Integer.parseInt(cantStr);
                if (cantidad < 2 || cantidad > 500) {
                    lblEstadoOrden.setText("Aviso: Elige una cantidad entre 2 y 500 elementos.");
                    return;
                }
            } catch (NumberFormatException e) {
                lblEstadoOrden.setText("Error: Cantidad inválida.");
                return;
            }
        }

        indiceResaltado = -1;
        service.generarAleatorios(cantidad, 999);
        lblEstadoOrden.setText("Generados " + cantidad + " números aleatorios • Ordenado: " + (service.isEstaOrdenado() ? "Sí" : "No"));
        lblEstadoBusqueda.setText("Búsqueda: Lista aleatoria lista.");
        renderizarArreglo();
    }

    @FXML
    private void accionLimpiar() {
        indiceResaltado = -1;
        service.establecerDatos(new Integer[0]);
        txtDatos.clear();
        txtBuscar.clear();
        lblEstadoOrden.setText("Estado: Colección vacía.");
        lblEstadoBusqueda.setText("Búsqueda: Sin elementos.");
        renderizarArreglo();
    }

    // ==================== ACCIONES DE ORDENAMIENTO ====================
    @FXML
    private void accionMergeSort() {
        if (!validarNoVacio()) return;
        indiceResaltado = -1;
        ResultadoOrdenamiento res = service.ejecutarMergeSort();
        mostrarResultadoOrdenamiento(res);
        renderizarArreglo();
    }

    @FXML
    private void accionQuickSortInPlace() {
        if (!validarNoVacio()) return;
        indiceResaltado = -1;
        ResultadoOrdenamiento res = service.ejecutarQuickSortInPlace();
        mostrarResultadoOrdenamiento(res);
        renderizarArreglo();
    }

    @FXML
    private void accionQuickSortQueue() {
        if (!validarNoVacio()) return;
        indiceResaltado = -1;
        ResultadoOrdenamiento res = service.ejecutarQuickSortQueue();
        mostrarResultadoOrdenamiento(res);
        renderizarArreglo();
    }

    private void mostrarResultadoOrdenamiento(ResultadoOrdenamiento res) {
        double microsegundos = res.tiempoNano / 1000.0;
        lblEstadoOrden.setText(String.format("Ordenado con %s  |  Elementos: %d  |  Tiempo: %.2f µs (%d ns)",
                res.algoritmo, res.arregloOrdenado.length, microsegundos, res.tiempoNano));
    }

    // ==================== ACCIONES DE BÚSQUEDA ====================
    @FXML
    private void accionBusquedaSecuencial() {
        if (!validarNoVacio()) return;
        Integer objetivo = leerObjetivo();
        if (objetivo == null) return;

        ResultadoBusqueda res = service.busquedaSecuencial(objetivo);
        procesarResultadoBusqueda(objetivo, res);
    }

    @FXML
    private void accionBusquedaBinaria() {
        if (!validarNoVacio()) return;
        if (!service.isEstaOrdenado()) {
            lblEstadoBusqueda.setText("Requisito: La Búsqueda Binaria exige que el arreglo esté ordenado primero (usa MergeSort o QuickSort).");
            return;
        }
        Integer objetivo = leerObjetivo();
        if (objetivo == null) return;

        ResultadoBusqueda res = service.busquedaBinariaRecursiva(objetivo);
        procesarResultadoBusqueda(objetivo, res);
    }

    private void procesarResultadoBusqueda(int objetivo, ResultadoBusqueda res) {
        indiceResaltado = res.indiceEncontrado;
        if (res.indiceEncontrado != -1) {
            lblEstadoBusqueda.setText(String.format("%s → Valor %d ENCONTRADO en índice [%d]  |  Comparaciones: %d  |  Tiempo: %d ns",
                    res.algoritmo, objetivo, res.indiceEncontrado, res.comparaciones, res.tiempoNano));
        } else {
            lblEstadoBusqueda.setText(String.format("%s → Valor %d NO encontrado  |  Comparaciones realizadas: %d  |  Tiempo: %d ns",
                    res.algoritmo, objetivo, res.comparaciones, res.tiempoNano));
        }
        renderizarArreglo();
    }

    private boolean validarNoVacio() {
        if (service.getArregloActual().length == 0) {
            lblEstadoOrden.setText("Aviso: Primero carga o genera una lista de números.");
            return false;
        }
        return true;
    }

    private Integer leerObjetivo() {
        String texto = txtBuscar.getText().trim();
        if (texto.isEmpty()) {
            lblEstadoBusqueda.setText("Aviso: Escribe el número entero que deseas buscar.");
            return null;
        }
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            lblEstadoBusqueda.setText("Error: '" + texto + "' no es un número entero válido.");
            return null;
        }
    }

    private void renderizarArreglo() {
        contenedorArreglo.getChildren().clear();
        Integer[] datos = service.getArregloActual();

        if (datos.length == 0) {
            Label vacio = new Label("Sin elementos — Ingresa números arriba o presiona 'Generar Aleatorios'.");
            vacio.getStyleClass().add("page-subtitle");
            contenedorArreglo.getChildren().add(vacio);
            return;
        }

        int limiteVisual = Math.min(datos.length, 120); // Evitar saturar UI si generan 500
        for (int i = 0; i < limiteVisual; i++) {
            Label caja = new Label("[" + i + "]\n" + datos[i]);
            caja.setMinWidth(68);
            if (i == indiceResaltado) {
                caja.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-border-color: #86efac; -fx-border-width: 2; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10 12; -fx-font-weight: bold; -fx-alignment: CENTER;");
            } else {
                caja.getStyleClass().add("node-block");
            }
            contenedorArreglo.getChildren().add(caja);
        }

        if (datos.length > limiteVisual) {
            Label extra = new Label("... +" + (datos.length - limiteVisual) + " elementos más en memoria");
            extra.getStyleClass().add("page-subtitle");
            contenedorArreglo.getChildren().add(extra);
        }
    }
}