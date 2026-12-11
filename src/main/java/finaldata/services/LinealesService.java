package finaldata.services;

import java.util.ArrayList;
import java.util.List;
import net.datastructures.LinkedPositionalList;
import net.datastructures.LinkedQueue;
import net.datastructures.LinkedStack;
import net.datastructures.Position;
import net.datastructures.PositionalList;
import net.datastructures.Queue;
import net.datastructures.Stack;

public class LinealesService {

    private final Stack<String> pila;
    private final Queue<String> cola;
    private final PositionalList<String> lista;

    public LinealesService() {
        this.pila = new LinkedStack<>();
        this.cola = new LinkedQueue<>();
        this.lista = new LinkedPositionalList<>();
    }

    // ==================== OPERACIONES DE PILA (LIFO) ====================
    public void pushPila(String dato) {
        pila.push(dato);
    }

    public String popPila() {
        return pila.pop();
    }

    public String topPila() {
        return pila.top();
    }

    public int sizePila() {
        return pila.size();
    }

    public void limpiarPila() {
        while (!pila.isEmpty()) {
            pila.pop();
        }
    }

    public List<String> obtenerElementosPila() {
        List<String> elementos = new ArrayList<>();
        Stack<String> auxiliar = new LinkedStack<>();

        while (!pila.isEmpty()) {
            String val = pila.pop();
            elementos.add(val);
            auxiliar.push(val);
        }
        while (!auxiliar.isEmpty()) {
            pila.push(auxiliar.pop());
        }
        return elementos;
    }

    // ==================== OPERACIONES DE COLA (FIFO) ====================
    public void enqueueCola(String dato) {
        cola.enqueue(dato);
    }

    public String dequeueCola() {
        return cola.dequeue();
    }

    public String firstCola() {
        return cola.first();
    }

    public int sizeCola() {
        return cola.size();
    }

    public void limpiarCola() {
        while (!cola.isEmpty()) {
            cola.dequeue();
        }
    }

    public List<String> obtenerElementosCola() {
        List<String> elementos = new ArrayList<>();
        int n = cola.size();
        for (int i = 0; i < n; i++) {
            String val = cola.dequeue();
            elementos.add(val);
            cola.enqueue(val);
        }
        return elementos;
    }

    // ==================== OPERACIONES DE LISTA POSICIONAL ====================
    public void addFirstLista(String dato) {
        lista.addFirst(dato);
    }

    public void addLastLista(String dato) {
        lista.addLast(dato);
    }

    public String removeFirstLista() {
        Position<String> primera = lista.first();
        if (primera == null) return null;
        return lista.remove(primera);
    }

    public String removeLastLista() {
        Position<String> ultima = lista.last();
        if (ultima == null) return null;
        return lista.remove(ultima);
    }

    public int sizeLista() {
        return lista.size();
    }

    public void limpiarLista() {
        while (!lista.isEmpty()) {
            lista.remove(lista.first());
        }
    }

    public List<String> obtenerElementosLista() {
        List<String> elementos = new ArrayList<>();
        for (String item : lista) {
            elementos.add(item);
        }
        return elementos;
    }
}