package modelo;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

public class VentanaVentaController implements Initializable {

    @FXML
    private TableView<Producto> tbvProductos;
    @FXML
    private TableColumn<Producto, String> colNombre;
    @FXML
    private TableColumn<Producto, Double> colPrecio;
    @FXML
    private TableColumn<Producto, Integer> colStock;

    private ObservableList<Producto> listaProductos;
    private List<ItemCarrito> carrito;
    private GestorArchivos gestorArchivos;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        carrito = new ArrayList<>();
        gestorArchivos = new GestorArchivos();
        
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        
        cargarProductos();
    }

    private void cargarProductos() {
        try {
            List<Producto> productos = gestorArchivos.deserializarProductos();
            listaProductos = FXCollections.observableArrayList(productos);
            tbvProductos.setItems(listaProductos);
        } catch (IOException | ClassNotFoundException e) {
            mostrarError("Error al cargar productos", "No se pudo leer el archivo de productos: " + e.getMessage());
        }
    }

    @FXML
    private void agregar(ActionEvent event) {
        Producto productoSeleccionado = tbvProductos.getSelectionModel().getSelectedItem();
        
        if (productoSeleccionado == null) {
            mostrarAdvertencia("Sin selección", "Debe seleccionar un producto de la tabla");
            return;
        }
        
        TextInputDialog dialog = new TextInputDialog("1");
        dialog.setTitle("Cantidad");
        dialog.setHeaderText("Ingrese la cantidad");
        dialog.setContentText("Cantidad:");
        
        Optional<String> resultado = dialog.showAndWait();
        
        if (resultado.isPresent()) {
            try {
                int cantidad = Integer.parseInt(resultado.get());
                
                if (cantidad <= 0) {
                    mostrarAdvertencia("Cantidad inválida", "La cantidad debe ser mayor a 0");
                    return;
                }
                
                if (cantidad > productoSeleccionado.getStock()) {
                    mostrarAdvertencia("Stock insuficiente", 
                        "No hay suficiente stock. Stock disponible: " + productoSeleccionado.getStock());
                    return;
                }
                
                ItemCarrito nuevoItem = new ItemCarrito(productoSeleccionado, cantidad);
                
                boolean encontrado = false;
                for (ItemCarrito item : carrito) {
                    if (item.equals(nuevoItem)) {
                        int cantidadTotal = item.getCantidad() + cantidad;
                        if (cantidadTotal > productoSeleccionado.getStock()) {
                            mostrarAdvertencia("Stock insuficiente", 
                                "No puede agregar esa cantidad. Ya tiene " + item.getCantidad() + 
                                " unidades en el carrito. Stock disponible: " + productoSeleccionado.getStock());
                            return;
                        }
                        item.setCantidad(cantidadTotal);
                        encontrado = true;
                        break;
                    }
                }
                
                if (!encontrado) {
                    carrito.add(nuevoItem);
                }
                
                mostrarInformacion("Producto agregado", 
                    "Se agregó " + cantidad + " unidad(es) de " + productoSeleccionado.getNombre() + " al carrito");
                
            } catch (NumberFormatException e) {
                mostrarError("Error", "Debe ingresar un número válido");
            }
        }
    }

    @FXML
    private void verCarrito(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("CarritoView.fxml"));
            Parent root = loader.load();
            
            CarritoViewController controller = loader.getController();
            controller.setDatos(carrito, listaProductos, gestorArchivos);
            
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Carrito de Compras");
            stage.show();
            
        } catch (IOException e) {
            mostrarError("Error", "No se pudo abrir el carrito: " + e.getMessage());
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