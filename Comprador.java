// Cada comprador se ejecutará como un hilo por fases.
public class Comprador extends Thread {

    public static final int MAX_COMPRAS = 4;

    private String nombre;
    private VentaEntradas venta;

    // Cantidades configurables desde Main
    private int metaFase1;
    private int metaFase2;
    private int metaFase3;

    // Estado de la fase actual asignada por Main (1, 2 o 3)
    private int faseActual;

    // Contadores individuales
    private int comprasTotales;    // Incluye entradas luego devueltas (máx 4)
    private int devolucionesTotales;
    private int entradasActuales;  // Entradas que conserva en este momento

    public Comprador(String nombre, VentaEntradas venta,
                     int metaFase1, int metaFase2, int metaFase3) {
        super();
        this.nombre = nombre;
        this.venta = venta;
        this.metaFase1 = metaFase1;
        this.metaFase2 = metaFase2;
        this.metaFase3 = metaFase3;
        this.faseActual = 1;
        this.comprasTotales = 0;
        this.devolucionesTotales = 0;
        this.entradasActuales = 0;
    }

    public void setFaseActual(int faseActual) {
        this.faseActual = faseActual;
    }

    @Override
    public void run() {
        if (faseActual == 1) {
            ejecutarCompras(metaFase1);
        } else if (faseActual == 2) {
            ejecutarCancelaciones(metaFase2);
        } else if (faseActual == 3) {
            ejecutarCompras(metaFase3);
        }
    }

    private void ejecutarCompras(int cantidadSolicitada) {
        for (int i = 0; i < cantidadSolicitada; i++) {
            // Verifica el límite histórico de 4 entradas por comprador
            if (comprasTotales >= MAX_COMPRAS) {
                System.out.println(nombre + " alcanzó el límite máximo de " + MAX_COMPRAS + " compras.");
                break;
            }

            if (venta.comprarEntrada()) {
                comprasTotales++;
                entradasActuales++;
                System.out.println(nombre + " compró una entrada (Adquiridas: " + comprasTotales + "/" + MAX_COMPRAS + ")");
            } else {
                System.out.println(nombre + " no pudo comprar: stock agotado.");
                break;
            }

            pausaSimulacion();
        }
    }

    private void ejecutarCancelaciones(int cantidadADevolver) {
        for (int i = 0; i < cantidadADevolver; i++) {
            // Impide devolver más entradas de las que conserva o devolver dos veces la misma
            if (entradasActuales <= 0) {
                System.out.println(nombre + " no tiene entradas disponibles para devolver.");
                break;
            }

            if (venta.cancelarCompra()) {
                entradasActuales--;
                devolucionesTotales++;
                System.out.println(nombre + " devolvió una entrada (Conserva: " + entradasActuales + ")");
            }

            pausaSimulacion();
        }
    }

    private void pausaSimulacion() {
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public String getNombreComprador() {
        return nombre;
    }

    public int getComprasTotales() {
        return comprasTotales;
    }

    public int getDevolucionesTotales() {
        return devolucionesTotales;
    }

    public int getEntradasActuales() {
        return entradasActuales;
    }
}