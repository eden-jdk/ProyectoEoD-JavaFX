package finaldata.services;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;
import net.datastructures.LinkedQueue;
import net.datastructures.Queue;
import dsaj.sorting.MergeSort;
import dsaj.sorting.QuickSort;

public class OrdenamientoService {

    private Integer[] arregloActual = new Integer[0];
    private boolean estaOrdenado = false;

    public static class ResultadoOrdenamiento {
        public final String algoritmo;
        public final Integer[] arregloOrdenado;
        public final long tiempoNano;

        public ResultadoOrdenamiento(String algoritmo, Integer[] arregloOrdenado, long tiempoNano) {
            this.algoritmo = algoritmo;        
            this.arregloOrdenado = arregloOrdenado;
            this.tiempoNano = tiempoNano;
        }
    }

    public static class ResultadoBusqueda {
        public final String algoritmo;
        public final int indiceEncontrado;
        public final int comparaciones;
        public final long tiempoNano;

        public ResultadoBusqueda(String algoritmo, int indiceEncontrado, int comparaciones, long tiempoNano) {
            this.algoritmo = algoritmo;
            this.indiceEncontrado = indiceEncontrado;
            this.comparaciones = comparaciones;
            this.tiempoNano = tiempoNano;
        }
    }

    public Integer[] getArregloActual() {
        return arregloActual;
    }

    public boolean isEstaOrdenado() {
        return estaOrdenado;
    }

    public void establecerDatos(Integer[] nuevosDatos) {
        this.arregloActual = Arrays.copyOf(nuevosDatos, nuevosDatos.length);
        this.estaOrdenado = verificarSiEstaOrdenado(this.arregloActual);
    }

    public void generarAleatorios(int cantidad, int maxValor) {
        Random rand = new Random();
        Integer[] generados = new Integer[cantidad];
        for (int i = 0; i < cantidad; i++) {
            generados[i] = rand.nextInt(maxValor) + 1;
        }
        establecerDatos(generados);
    }

    private boolean verificarSiEstaOrdenado(Integer[] arr) {
        for (int i = 0; i < arr.length - 1; i++) {
            if (arr[i] > arr[i + 1]) return false;
        }
        return true;
    }

    // ==================== ALGORITMOS DE ORDENAMIENTO (net.datastructures.Sort) ====================
    public ResultadoOrdenamiento ejecutarMergeSort() {
        Integer[] copia = Arrays.copyOf(arregloActual, arregloActual.length);
        long inicio = System.nanoTime();
        if (copia.length > 1) {
            MergeSort.mergeSort(copia, Comparator.naturalOrder());
        }
        long duracion = System.nanoTime() - inicio;

        this.arregloActual = copia;
        this.estaOrdenado = true;
        return new ResultadoOrdenamiento("MergeSort — O(n log n)", copia, duracion);
    }

    public ResultadoOrdenamiento ejecutarQuickSortInPlace() {
        Integer[] copia = Arrays.copyOf(arregloActual, arregloActual.length);
        long inicio = System.nanoTime();
        if (copia.length > 1) {
            QuickSort.quickSortInPlace(copia, Comparator.naturalOrder(), 0, copia.length - 1);
        }
        long duracion = System.nanoTime() - inicio;

        this.arregloActual = copia;
        this.estaOrdenado = true;
        return new ResultadoOrdenamiento("QuickSort In-Place — O(n log n)", copia, duracion);
    }

    public ResultadoOrdenamiento ejecutarQuickSortQueue() {
        Queue<Integer> cola = new LinkedQueue<>();
        for (Integer num : arregloActual) {
            cola.enqueue(num);
        }

        long inicio = System.nanoTime();
        if (cola.size() > 1) {
            QuickSort.quickSort(cola, Comparator.naturalOrder());
        }
        long duracion = System.nanoTime() - inicio;

        Integer[] ordenado = new Integer[cola.size()];
        int idx = 0;
        while (!cola.isEmpty()) {
            ordenado[idx++] = cola.dequeue();
        }

        this.arregloActual = ordenado;
        this.estaOrdenado = true;
        return new ResultadoOrdenamiento("QuickSort con LinkedQueue — O(n log n)", ordenado, duracion);
    }

    // ==================== ALGORITMOS DE BÚSQUEDA ====================
    public ResultadoBusqueda busquedaSecuencial(int objetivo) {
        int comparaciones = 0;
        long inicio = System.nanoTime();

        for (int i = 0; i < arregloActual.length; i++) {
            comparaciones++;
            if (arregloActual[i] == objetivo) {
                long duracion = System.nanoTime() - inicio;
                return new ResultadoBusqueda("Búsqueda Secuencial — O(n)", i, comparaciones, duracion);
            }
        }

        long duracion = System.nanoTime() - inicio;
        return new ResultadoBusqueda("Búsqueda Secuencial — O(n)", -1, comparaciones, duracion);
    }

    public ResultadoBusqueda busquedaBinariaRecursiva(int objetivo) {
        int[] contadorComparaciones = {0};
        long inicio = System.nanoTime();
        int indice = binarySearchRec(arregloActual, objetivo, 0, arregloActual.length - 1, contadorComparaciones);
        long duracion = System.nanoTime() - inicio;

        return new ResultadoBusqueda("Búsqueda Binaria Recursiva — O(log n)", indice, contadorComparaciones[0], duracion);
    }

    private int binarySearchRec(Integer[] arr, int objetivo, int bajo, int alto, int[] comps) {
        if (bajo > alto) {
            return -1;
        }
        int medio = bajo + (alto - bajo) / 2;
        comps[0]++;

        if (arr[medio] == objetivo) {
            return medio;
        } else if (objetivo < arr[medio]) {
            return binarySearchRec(arr, objetivo, bajo, medio - 1, comps);
        } else {
            return binarySearchRec(arr, objetivo, medio + 1, alto, comps);
        }
    }
}