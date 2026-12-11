package finaldata.services;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.datastructures.AdjacencyMapGraph;
import net.datastructures.Edge;
import net.datastructures.Graph;
import net.datastructures.LinkedQueue;
import net.datastructures.Queue;
import net.datastructures.Vertex;

public class GrafoService {

    private Graph<String, Integer> grafo;
    private final Map<String, Vertex<String>> verticesPorNombre;

    public static class ResultadoRuta {
        public final List<String> camino;
        public final int costoTotal;

        public ResultadoRuta(List<String> camino, int costoTotal) {
            this.camino = camino;
            this.costoTotal = costoTotal;
        }
    }

    public GrafoService() {
        this.grafo = new AdjacencyMapGraph<>(false); // Grafo no dirigido
        this.verticesPorNombre = new LinkedHashMap<>();
    }

    public void reiniciar() {
        this.grafo = new AdjacencyMapGraph<>(false);
        this.verticesPorNombre.clear();
    }

    public Graph<String, Integer> getGrafo() {
        return grafo;
    }

    public List<String> getNombresVertices() {
        return new ArrayList<>(verticesPorNombre.keySet());
    }

    public int getNumVertices() {
        return grafo.numVertices();
    }

    public int getNumAristas() {
        return grafo.numEdges();
    }

    // ==================== INSERCIÓN DE VÉRTICES Y ARISTAS ====================
    public boolean agregarVertice(String nombre) {
        String clave = nombre.trim().toUpperCase();
        if (clave.isEmpty() || verticesPorNombre.containsKey(clave)) {
            return false;
        }
        Vertex<String> v = grafo.insertVertex(clave);
        verticesPorNombre.put(clave, v);
        return true;
    }

    public String agregarArista(String origen, String destino, int peso) {
        Vertex<String> u = verticesPorNombre.get(origen);
        Vertex<String> v = verticesPorNombre.get(destino);

        if (u == null || v == null) {
            return "Selecciona vértices de origen y destino válidos.";
        }
        if (u.equals(v)) {
            return "No se permiten lazos sobre el mismo vértice.";
        }
        if (peso <= 0) {
            return "El peso de la arista debe ser mayor a 0.";
        }
        if (grafo.getEdge(u, v) != null) {
            return "Ya existe una arista conectando " + origen + " y " + destino + ".";
        }

        grafo.insertEdge(u, v, peso);
        return "OK";
    }

    // ==================== RECORRIDO EN ANCHURA (BFS) ====================
    public List<String> recorridoBFS(String inicio) {
        List<String> orden = new ArrayList<>();
        Vertex<String> vInicio = verticesPorNombre.get(inicio);
        if (vInicio == null) return orden;

        Set<Vertex<String>> visitados = new HashSet<>();
        Queue<Vertex<String>> cola = new LinkedQueue<>();

        visitados.add(vInicio);
        cola.enqueue(vInicio);

        while (!cola.isEmpty()) {
            Vertex<String> actual = cola.dequeue();
            orden.add(actual.getElement());

            for (Edge<Integer> arista : grafo.outgoingEdges(actual)) {
                Vertex<String> vecino = grafo.opposite(actual, arista);
                if (!visitados.contains(vecino)) {
                    visitados.add(vecino);
                    cola.enqueue(vecino);
                }
            }
        }
        return orden;
    }

    // ==================== RECORRIDO EN PROFUNDIDAD (DFS) ====================
    public List<String> recorridoDFS(String inicio) {
        List<String> orden = new ArrayList<>();
        Vertex<String> vInicio = verticesPorNombre.get(inicio);
        if (vInicio == null) return orden;

        Set<Vertex<String>> visitados = new HashSet<>();
        dfsRecursivo(vInicio, visitados, orden);
        return orden;
    }

    private void dfsRecursivo(Vertex<String> actual, Set<Vertex<String>> visitados, List<String> orden) {
        visitados.add(actual);
        orden.add(actual.getElement());

        for (Edge<Integer> arista : grafo.outgoingEdges(actual)) {
            Vertex<String> vecino = grafo.opposite(actual, arista);
            if (!visitados.contains(vecino)) {
                dfsRecursivo(vecino, visitados, orden);
            }
        }
    }

    // ==================== RUTA MÁS CORTA (DIJKSTRA) ====================
    public ResultadoRuta rutaMasCortaDijkstra(String inicio, String fin) {
        Vertex<String> vInicio = verticesPorNombre.get(inicio);
        Vertex<String> vFin = verticesPorNombre.get(fin);
        if (vInicio == null || vFin == null) return null;

        Map<Vertex<String>, Integer> distancias = new HashMap<>();
        Map<Vertex<String>, Vertex<String>> predecesores = new HashMap<>();
        Set<Vertex<String>> procesados = new HashSet<>();

        for (Vertex<String> v : grafo.vertices()) {
            distancias.put(v, Integer.MAX_VALUE);
        }
        distancias.put(vInicio, 0);

        while (procesados.size() < grafo.numVertices()) {
            Vertex<String> u = null;
            int minDist = Integer.MAX_VALUE;

            for (Vertex<String> v : grafo.vertices()) {
                if (!procesados.contains(v) && distancias.get(v) < minDist) {
                    minDist = distancias.get(v);
                    u = v;
                }
            }

            if (u == null) break; // Resto de vértices son inalcanzables
            procesados.add(u);

            if (u.equals(vFin)) break;

            for (Edge<Integer> arista : grafo.outgoingEdges(u)) {
                Vertex<String> v = grafo.opposite(u, arista);
                if (!procesados.contains(v)) {
                    int nuevaDist = distancias.get(u) + arista.getElement();
                    if (nuevaDist < distancias.get(v)) {
                        distancias.put(v, nuevaDist);
                        predecesores.put(v, u);
                    }
                }
            }
        }

        if (distancias.get(vFin) == Integer.MAX_VALUE) {
            return null; // No existe camino entre origen y destino
        }

        List<String> camino = new ArrayList<>();
        Vertex<String> paso = vFin;
        while (paso != null) {
            camino.add(paso.getElement());
            paso = predecesores.get(paso);
        }
        Collections.reverse(camino);

        return new ResultadoRuta(camino, distancias.get(vFin));
    }
}