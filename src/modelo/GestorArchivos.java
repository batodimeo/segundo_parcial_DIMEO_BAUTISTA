package modelo;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class GestorArchivos {
    
    private static final String ARCHIVO_PRODUCTOS = "productos.dat";
    
    public List<Producto> deserializarProductos() throws IOException, ClassNotFoundException {
        List<Producto> productos = new ArrayList<>();
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(ARCHIVO_PRODUCTOS))) {
            productos = (List<Producto>) ois.readObject();
        }
        
        return productos;
    }
    
    public void serializarProductos(List<Producto> productos) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARCHIVO_PRODUCTOS))) {
            oos.writeObject(productos);
        }
    }
}