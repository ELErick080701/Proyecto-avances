package stockmanager;

/**
 * Representa un lote o caja de mercancia que entra al inventario.
 *
 * @author Erick
 */
public class Caja {

    private String idProducto; // ID del producto que contiene la caja
    private int cantidadPiezas; // Numero de unidades incluidas en el lote

    public Caja(String idProducto, int cantidadPiezas) {
        this.idProducto = idProducto;
        this.cantidadPiezas = cantidadPiezas;
    }

    public String getIdProducto() {
        return idProducto;
    }

    public int getCantidadPiezas() {
        return cantidadPiezas;
    }
}