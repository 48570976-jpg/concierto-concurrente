public class Main {

    public static void main(String[] args) {

        // 1. Iniciar con 6 entradas disponibles
        VentaEntradas venta = new VentaEntradas(6);

        // 2. Establecer cantidades de compra y devolución antes de iniciar
        // Parámetros: (nombre, venta, fase1_compra, fase2_devolucion, fase3_compra)
        Comprador c1 = new Comprador("Comprador 1", venta, 3, 2, 1);
        Comprador c2 = new Comprador("Comprador 2", venta, 2, 1, 1);
        Comprador c3 = new Comprador("Comprador 3", venta, 1, 0, 1);

        Comprador[] compradores = {c1, c2, c3};

        System.out.println("=== INICIO DE SIMULACIÓN DE VENTA DE ENTRADAS ===");
        System.out.println("Stock inicial: " + venta.getEntradasDisponibles() + "\n");

        // Ejecutar las 3 fases secuencialmente con concurrencia dentro de cada fase
        for (int fase = 1; fase <= 3; fase++) {
            System.out.println("--- FASE " + fase + " ---");

            Thread[] hilosFase = new Thread[compradores.length];
            for (int i = 0; i < compradores.length; i++) {
                compradores[i].setFaseActual(fase);
                hilosFase[i] = new Thread(compradores[i]);
                hilosFase[i].start();
            }

            // Esperar a que todos los compradores terminen la fase actual
            for (Thread hilo : hilosFase) {
                try {
                    hilo.join();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println("Simulación interrumpida");
                    return;
                }
            }

            // Mostrar stock disponible y ventas netas al finalizar cada fase
            System.out.println("Resumen Fase " + fase + " -> Stock disponible: "
                + venta.getEntradasDisponibles()
                + " | Ventas netas: " + venta.getEntradasVendidas() + "\n");
        }

        // Resultado final de la simulación
        System.out.println("=== RESULTADO FINAL DE LA SIMULACIÓN ===");
        System.out.println("Compras realizadas: " + venta.getEntradasCompradas() + " entradas.");
        System.out.println("Entradas canceladas: " + venta.getEntradasCanceladas() + " entradas.");
        System.out.println("Entradas vendidas netas: " + venta.getEntradasVendidas() + " entradas.");
        System.out.println("Entradas disponibles: " + venta.getEntradasDisponibles() + ".");

        System.out.println("\nDetalle por comprador:");
        for (Comprador c : compradores) {
            System.out.println("- " + c.getNombreComprador()
                + ": adquiridas = " + c.getComprasTotales()
                + " (máx " + Comprador.MAX_COMPRAS + ")"
                + ", devueltas = " + c.getDevolucionesTotales()
                + ", conservadas = " + c.getEntradasActuales());
        }
    }
}