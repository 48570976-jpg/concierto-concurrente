// Clase que administra las entradas del concierto.
public class VentaEntradas {

    private int entradasDisponibles;
    private int entradasCompradas;   // Total bruto de compras realizadas
    private int entradasCanceladas;  // Total de devoluciones realizadas

    public VentaEntradas(int cantidad) {
        if (cantidad < 0) {
            throw new IllegalArgumentException(
                "La cantidad no puede ser negativa"
            );
        }
        this.entradasDisponibles = cantidad;
        this.entradasCompradas = 0;
        this.entradasCanceladas = 0;
    }

    // Método sincronizado para comprar una entrada.
    public synchronized boolean comprarEntrada() {
        if (entradasDisponibles == 0) {
            return false;
        }
        entradasDisponibles--;
        entradasCompradas++;
        return true;
    }

    // Método sincronizado para devolver/cancelar una entrada.
    public synchronized boolean cancelarCompra() {
        // Evita devolver si no hay entradas vendidas netas actualmente
        if (getEntradasVendidas() <= 0) {
            return false;
        }
        entradasDisponibles++;
        entradasCanceladas++;
        return true;
    }

    public synchronized int getEntradasDisponibles() {
        return entradasDisponibles;
    }

    public synchronized int getEntradasCompradas() {
        return entradasCompradas;
    }

    public synchronized int getEntradasCanceladas() {
        return entradasCanceladas;
    }

    // Ventas netas = compras realizadas menos cancelaciones
    public synchronized int getEntradasVendidas() {
        return entradasCompradas - entradasCanceladas;
    }
}