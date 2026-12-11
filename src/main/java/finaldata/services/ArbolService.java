package finaldata.services;

import java.util.ArrayList;
import java.util.List;
import net.datastructures.LinkedBinaryTree;
import net.datastructures.Position;

public class ArbolService {

    private LinkedBinaryTree<Integer> arbol;

    public ArbolService() {
        this.arbol = new LinkedBinaryTree<>();
    }

    public LinkedBinaryTree<Integer> getArbol() {
        return arbol;
    }

    public void reiniciar() {
        this.arbol = new LinkedBinaryTree<>();
    }

    // ==================== INSERCIÓN RECURSIVA (ESTILO BST) ====================
    public boolean insertar(int valor) {
        if (arbol.isEmpty()) {
            arbol.addRoot(valor);
            return true;
        }
        return insertarRecursivo(arbol.root(), valor);
    }

    private boolean insertarRecursivo(Position<Integer> actual, int valor) {
        int datoActual = actual.getElement();
        if (valor == datoActual) {
            return false; // Evitar duplicados
        } else if (valor < datoActual) {
            if (arbol.left(actual) == null) {
                arbol.addLeft(actual, valor);
                return true;
            }
            return insertarRecursivo(arbol.left(actual), valor);
        } else {
            if (arbol.right(actual) == null) {
                arbol.addRight(actual, valor);
                return true;
            }
            return insertarRecursivo(arbol.right(actual), valor);
        }
    }

    // ==================== BÚSQUEDA RECURSIVA ====================
    public boolean buscar(int valor) {
        if (arbol.isEmpty()) return false;
        return buscarRecursivo(arbol.root(), valor);
    }

    private boolean buscarRecursivo(Position<Integer> actual, int valor) {
        if (actual == null) return false;
        if (valor == actual.getElement()) return true;
        return (valor < actual.getElement())
                ? buscarRecursivo(arbol.left(actual), valor)
                : buscarRecursivo(arbol.right(actual), valor);
    }

    // ==================== MÉTRICAS RECURSIVAS ====================
    public int obtenerTamano() {
        return arbol.size();
    }

    public int obtenerAltura() {
        if (arbol.isEmpty()) return 0;
        return calcularAlturaRecursiva(arbol.root());
    }

    private int calcularAlturaRecursiva(Position<Integer> p) {
        if (p == null) return -1;
        int altIzq = calcularAlturaRecursiva(arbol.left(p));
        int altDer = calcularAlturaRecursiva(arbol.right(p));
        return 1 + Math.max(altIzq, altDer);
    }

    // ==================== RECORRIDOS DE net.datastructures ====================
    public List<Integer> recorridoPreorden() {
        List<Integer> lista = new ArrayList<>();
        for (Position<Integer> p : arbol.preorder()) {
            lista.add(p.getElement());
        }
        return lista;
    }

    public List<Integer> recorridoInorden() {
        List<Integer> lista = new ArrayList<>();
        for (Position<Integer> p : arbol.inorder()) {
            lista.add(p.getElement());
        }
        return lista;
    }

    public List<Integer> recorridoPostorden() {
        List<Integer> lista = new ArrayList<>();
        for (Position<Integer> p : arbol.postorder()) {
            lista.add(p.getElement());
        }
        return lista;
    }

    public List<Integer> recorridoNiveles() {
        List<Integer> lista = new ArrayList<>();
        for (Position<Integer> p : arbol.breadthfirst()) {
            lista.add(p.getElement());
        }
        return lista;
    }
}