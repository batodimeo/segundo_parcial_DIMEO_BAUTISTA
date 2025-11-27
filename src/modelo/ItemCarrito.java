package modelo;

import java.util.Objects;

public class ItemCarrito {
    private Producto producto;
    private Integer cantidad;

    public ItemCarrito(Producto producto, Integer cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
    
    public String getNombreProducto(){
        return this.producto.getNombre();
    }
    
    public Double getPrecioProducto(){
        return this.producto.getPrecio();
    }
    
    public Double getSubtotal(){
        return this.producto.getPrecio() * this.cantidad;
    }

    @Override
    public int hashCode() {
        int hash = 3;
        hash = 59 * hash + Objects.hashCode(this.producto);
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final ItemCarrito other = (ItemCarrito) obj;
        return Objects.equals(this.producto.getNombre(), other.producto.getNombre());
    }
}