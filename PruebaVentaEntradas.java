// Clase para ejecutar pruebas automatizadas de la Fase II.
public class PruebaVentaEntradas {

    public static void main(String[] args) throws InterruptedException {

        // PRUEBA 1: Stock cero y negativo
        VentaEntradas ventaVacia = new VentaEntradas(0);
        if (ventaVacia.comprarEntrada()) {
            throw new AssertionError("ERROR: se vendió una entrada sin stock");
        }
        if (ventaVacia.cancelarCompra()) {
            throw new AssertionError("ERROR: se canceló una entrada sin ventas previas");
        }

        boolean errorNegativo = false;
        try {
            new VentaEntradas(-1);
        } catch (IllegalArgumentException e) {
            errorNegativo = true;
        }
        if (!errorNegativo) {
            throw new AssertionError("ERROR: se permitió stock negativo");
        }
        System.out.println("PRUEBA 1 (Validaciones de stock): OK");

        // PRUEBA 2: Impedir devolver más entradas de las que conserva y respetar límite de 4
        VentaEntradas ventaLimite = new VentaEntradas(10);
        Comprador compradorPrueba = new Comprador("Test", ventaLimite, 2, 5, 4);

        // Fase 1: compra 2
        compradorPrueba.setFaseActual(1);
        Thread t1 = new Thread(compradorPrueba);
        t1.start();
        t1.join();

        // Fase 2: intenta devolver 5, pero solo tiene 2
        compradorPrueba.setFaseActual(2);
        Thread t2 = new Thread(compradorPrueba);
        t2.start();
        t2.join();

        if (compradorPrueba.getDevolucionesTotales() != 2 || compradorPrueba.getEntradasActuales() != 0) {
            throw new AssertionError("ERROR: el comprador devolvió más entradas de las que tenía");
        }

        // Fase 3: intenta comprar 4, pero ya compró 2 antes (máximo permitido: 4 en total)
        compradorPrueba.setFaseActual(3);
        Thread t3 = new Thread(compradorPrueba);
        t3.start();
        t3.join();

        if (compradorPrueba.getComprasTotales() != 4) {
            throw new AssertionError("ERROR: se superó el límite de 4 entradas adquiridas");
        }
        System.out.println("PRUEBA 2 (Límite de 4 compras y devoluciones seguras): OK");

        // PRUEBA 3: Simulación completa de 3 fases repetida 15 veces en concurrencia
        for (int intento = 1; intento <= 15; intento++) {
            VentaEntradas venta = new VentaEntradas(6);
            Comprador c1 = new Comprador("C1", venta, 3, 2, 1);
            Comprador c2 = new Comprador("C2", venta, 2, 1, 1);
            Comprador c3 = new Comprador("C3", venta, 1, 0, 1);
            Comprador[] lista = {c1, c2, c3};

            for (int fase = 1; fase <= 3; fase++) {
                Thread[] hilos = new Thread[3];
                for (int i = 0; i < 3; i++) {
                    lista[i].setFaseActual(fase);
                    hilos[i] = new Thread(lista[i]);
                    hilos[i].start();
                }
                for (Thread h : hilos) {
                    h.join();
                }
            }

            if (venta.getEntradasCompradas() != 9
                || venta.getEntradasCanceladas() != 3
                || venta.getEntradasVendidas() != 6
                || venta.getEntradasDisponibles() != 0
                || c1.getComprasTotales() > 4
                || c2.getComprasTotales() > 4
                || c3.getComprasTotales() > 4) {
                throw new AssertionError("ERROR en simulación concurrente #" + intento);
            }
        }
        System.out.println("PRUEBA 3 (Concurrencia en 3 fases): OK");
        System.out.println("\nTODAS LAS PRUEBAS FUERON SUPERADAS");
    }
}