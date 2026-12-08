package stockmanager;

/**
 * Representa un producto registrado en el catalogo del inventario.
 *
 * @author Erick
 */
public class Product {

    // Atributos encapsulados del producto
    private String id; // Codigo unico del producto
    private String name; // Nombre o descripcion corta del producto
    private String marca; // Marca del producto
    private double costPrice; // Precio de costo al que se compro el producto
    private double salePrice; // Precio de venta al publico por unidad
    private int stock; // Cantidad disponible en existencia

    /*
    Product

    PRE: Ninguna.
    POST: Inicializa un objeto de producto con valores por defecto.
     */
    public Product() {
        this.id = "";
        this.name = "";
        this.marca = "";
        this.costPrice = 0.0;
        this.salePrice = 0.0;
        this.stock = 0;
    }

    /*
    Product

    PRE: id != null, name != null, costPrice >= 0, salePrice >= 0, stock >= 0.
    POST: Crea una instancia de producto con los atributos recibidos.
     */
    public Product(String id, String name, String marca, double costPrice, double salePrice, int stock) {
        this.id = id;
        this.name = name;
        this.marca = marca;
        this.costPrice = costPrice;
        this.salePrice = salePrice;
        this.stock = stock;
    }

    // --- METODOS GETTERS Y SETTERS ---

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getCostPrice() {
        return costPrice;
    }

    public void setCostPrice(double costPrice) {
        this.costPrice = costPrice;
    }

    public double getSalePrice() {
        return salePrice;
    }

    public void setSalePrice(double salePrice) {
        this.salePrice = salePrice;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    @Override
    public String toString() {
        return "ID: " + id + " | Nombre: " + name + " | Marca: " + marca + " | Costo: $" + costPrice + " | Venta: $" + salePrice + " | Stock: " + stock + " unidades";
    }
}