package finaldata.controllers;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class DashboardController {

    @FXML private StackPane contenedorCentral;
    @FXML private VBox vistaInicio;

    @FXML private Button btnInicio;
    @FXML private Button btnLineales;
    @FXML private Button btnArboles;
    @FXML private Button btnGrafos;
    @FXML private Button btnOrdenamiento;

    private void actualizarBotonActivo(Button activo) {
        Button[] botones = {btnInicio, btnLineales, btnArboles, btnGrafos, btnOrdenamiento};
        for (Button b : botones) {
            b.getStyleClass().remove("nav-button-active");
        }
        if (!activo.getStyleClass().contains("nav-button-active")) {
            activo.getStyleClass().add("nav-button-active");
        }
    }

    private void cargarVista(Node vista) {
        contenedorCentral.getChildren().setAll(vista);
    }

    protected void cargarVistaFXML(String rutaFxml) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(rutaFxml));
            Parent vista = loader.load();
            contenedorCentral.getChildren().setAll(vista);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void mostrarInicio() {
        actualizarBotonActivo(btnInicio);
        cargarVista(vistaInicio);
    }

    @FXML
    public void mostrarLineales() {
    actualizarBotonActivo(btnLineales);
    cargarVistaFXML("/finaldata/LinealesView.fxml");
}

    @FXML
    public void mostrarArboles() {
        actualizarBotonActivo(btnArboles);
        cargarVista(crearVistaEnConstruccion("Módulo: Árboles", "Sprint 4: Árbol Binario y recorridos Preorden, Inorden y Postorden."));
    }

    @FXML
    public void mostrarGrafos() {
        actualizarBotonActivo(btnGrafos);
        cargarVista(crearVistaEnConstruccion("Módulo: Grafos", "Sprint 5: Construcción visual de Grafos, BFS, DFS y rutas."));
    }

    @FXML
    public void mostrarOrdenamiento() {
        actualizarBotonActivo(btnOrdenamiento);
        cargarVista(crearVistaEnConstruccion("Módulo: Ordenamiento y Búsqueda", "Sprint 6: MergeSort, QuickSort y Búsqueda Binaria."));
    }

    private VBox crearVistaEnConstruccion(String titulo, String descripcion) {
        VBox box = new VBox(12);
        box.setAlignment(Pos.CENTER_LEFT);
        Label lblTitulo = new Label(titulo);
        lblTitulo.getStyleClass().add("page-title");
        Label lblDesc = new Label(descripcion);
        lblDesc.getStyleClass().add("page-subtitle");
        box.getChildren().addAll(lblTitulo, lblDesc);
        return box;
    }
}