package modelo;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

public class CarritoViewController implements Initializable {

    @FXML
    private TableView<ItemCarrito> tbvCarrito;
    @FXML
    private TableColumn<ItemCarrito, String> colNombre;
    @FXML
    private TableColumn<ItemCarrito, Integer> colCantidad;
    @FXML
    private TableColumn<ItemCarrito, Double> colPrecio;
    @FXML
    private Label lblPrecioTotal;

    private List<ItemCarrito> carrito;
    private ObservableList<Producto> listaProductos;
    private GestorArchivos gestorArchivos;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
    }

    public void setDatos(List<ItemCarrito> carrito, ObservableList<Producto> listaProductos, GestorArchivos gestorArchivos) {
        this.carrito = carrito;
        this.listaProductos = listaProductos;
        this.gestorArchivos = gestorArchivos;
        
        ObservableList<ItemCarrito> itemsObservable = FXCollections.observableArrayList(carrito);
        tbvCarrito.setItems(itemsObservable);
        
        calcularTotal();
    }

    private void calcularTotal() {
        double total = 0.0;
        for (ItemCarrito item : carrito) {
            total += item.getSubtotal();
        }
        lblPrecioTotal.setText("Total: $" + String.format("%.2f", total));
    }

@FXML
    private void confirmar(ActionEvent event) {
        if (carrito == null || carrito.isEmpty()) {
            mostrarAdvertencia("Carrito vacío", "No hay productos en el carrito para confirmar la compra");
         return;
     }

        double total = 0.0;
        for (ItemCarrito item : carrito) {
            total += item.getSubtotal();
     }

        try {
            GestorArchivoTicket gestorTicket = new GestorArchivoTicket();
            gestorTicket.escribirTicket(carrito, total);

            // Actualizar stock
         for (ItemCarrito item : carrito) {
                Producto producto = item.getProducto();
                producto.setStock(producto.getStock() - item.getCantidad());
         }

        // ⚠️ CONVERSIÓN A LISTA NORMAL (solución del error)
            gestorArchivos.serializarProductos(new ArrayList<>(listaProductos));

            mostrarInformacion("Compra confirmada",
                "La compra se realizó con éxito.\nTotal: $" + String.format("%.2f", total) +
                "\nSe generó el ticket de compra.");

            carrito.clear();
            tbvCarrito.setItems(FXCollections.observableArrayList(carrito));
             lblPrecioTotal.setText("Total: $0.00");

            Stage stage = (Stage) tbvCarrito.getScene().getWindow();
            stage.close();

        } catch (IOException e) {
            mostrarError("Error", "Error al procesar la compra: " + e.getMessage());
        }
    }


    private void mostrarError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarAdvertencia(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarInformacion(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}