package modelo;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class GestorArchivoTicket {
    
    public void escribirTicket(List<ItemCarrito> itemsCarrito, double totalFinal) throws IOException {
        
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("ticket.txt"))) {
            
            bw.write("========================================");
            bw.newLine();
            bw.write("           TICKET DE COMPRA");
            bw.newLine();
            bw.write("========================================");
            bw.newLine();
            
            LocalDateTime ahora = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
            bw.write("Fecha: " + ahora.format(formatter));
            bw.newLine();
            bw.newLine();
            
            bw.write("Detalle de la compra:");
            bw.newLine();
            bw.write("----------------------------------------");
            bw.newLine();
            
            if (itemsCarrito != null) {
                for (ItemCarrito item : itemsCarrito) {
                    bw.write("Producto: " + item.getNombreProducto());
                    bw.newLine();
                    bw.write("Cantidad: " + item.getCantidad());
                    bw.newLine();
                    bw.write("Precio unitario: $" + String.format("%.2f", item.getPrecioProducto()));
                    bw.newLine();
                    bw.write("Subtotal: $" + String.format("%.2f", item.getSubtotal()));
                    bw.newLine();
                    bw.write("----------------------------------------");
                    bw.newLine();
                }
            }
            
            bw.newLine();
            bw.write("TOTAL: $" + String.format("%.2f", totalFinal));
            bw.newLine();
            bw.write("========================================");
            bw.newLine();
            bw.write("       ¡Gracias por su compra!");
            bw.newLine();
            bw.write("========================================");
        }
    }
}