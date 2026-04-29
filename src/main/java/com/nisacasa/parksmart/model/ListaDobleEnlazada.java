package com.nisacasa.parksmart.model;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Lista Doblemente Enlazada genérica.
 *
 * Implementa las 6 operaciones obligatorias del proyecto:
 *   1. insertarAlInicio  - vehículo prioritario (RF2)
 *   2. insertarAlFinal   - ingreso normal       (RF1)
 *   3. listarAdelante    - cabeza → cola        (RF5)
 *   4. listarAtras       - cola → cabeza        (RF6)
 *   5. eliminarInicio    - salida primer turno  (RF3)
 *   6. eliminarFinal     - salida último turno  (RF4)
 *
 * @param <T> Tipo de dato almacenado
 */
public class ListaDobleEnlazada<T> {

    private Nodo<T> cabeza;
    private Nodo<T> cola;
    private int tamanio;

    public ListaDobleEnlazada() {
        this.cabeza = null;
        this.cola = null;
        this.tamanio = 0;
    }

    // ─── Operación 1: Insertar al inicio ────────────────────────────────────
    /** Inserta un nuevo nodo al inicio de la lista. Complejidad O(1). */
    public void insertarAlInicio(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        if (isEmpty()) {
            cabeza = nuevo;
            cola = nuevo;
        } else {
            nuevo.setSiguiente(cabeza);
            cabeza.setAnterior(nuevo);
            cabeza = nuevo;
        }
        tamanio++;
    }

    // ─── Operación 2: Insertar al final ─────────────────────────────────────
    /** Inserta un nuevo nodo al final de la lista. Complejidad O(1). */
    public void insertarAlFinal(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        if (isEmpty()) {
            cabeza = nuevo;
            cola = nuevo;
        } else {
            nuevo.setAnterior(cola);
            cola.setSiguiente(nuevo);
            cola = nuevo;
        }
        tamanio++;
    }

    // ─── Operación 3: Listar adelante (cabeza → cola) ───────────────────────
    /** Recorre la lista de cabeza a cola. Complejidad O(n). */
    public List<T> listarAdelante() {
        List<T> resultado = new ArrayList<>();
        Nodo<T> actual = cabeza;
        while (actual != null) {
            resultado.add(actual.getDato());
            actual = actual.getSiguiente();
        }
        return resultado;
    }

    // ─── Operación 4: Listar atrás (cola → cabeza) ──────────────────────────
    /** Recorre la lista de cola a cabeza (más recientes primero). Complejidad O(n). */
    public List<T> listarAtras() {
        List<T> resultado = new ArrayList<>();
        Nodo<T> actual = cola;
        while (actual != null) {
            resultado.add(actual.getDato());
            actual = actual.getAnterior();
        }
        return resultado;
    }

    // ─── Operación 5: Eliminar inicio ───────────────────────────────────────
    /** Elimina y retorna el nodo de la cabeza. Complejidad O(1). */
    public T eliminarInicio() {
        if (isEmpty()) {
            return null;
        }
        T dato = cabeza.getDato();
        if (tamanio == 1) {
            cabeza = null;
            cola = null;
        } else {
            cabeza = cabeza.getSiguiente();
            cabeza.setAnterior(null);
        }
        tamanio--;
        return dato;
    }

    // ─── Operación 6: Eliminar final ────────────────────────────────────────
    /** Elimina y retorna el nodo de la cola. Complejidad O(1). */
    public T eliminarFinal() {
        if (isEmpty()) {
            return null;
        }
        T dato = cola.getDato();
        if (tamanio == 1) {
            cabeza = null;
            cola = null;
        } else {
            cola = cola.getAnterior();
            cola.setSiguiente(null);
        }
        tamanio--;
        return dato;
    }

    // ─── Métodos auxiliares ──────────────────────────────────────────────────

    /** Busca el primer elemento que cumpla el predicado. Complejidad O(n). */
    public T buscar(Predicate<T> predicado) {
        Nodo<T> actual = cabeza;
        while (actual != null) {
            if (predicado.test(actual.getDato())) {
                return actual.getDato();
            }
            actual = actual.getSiguiente();
        }
        return null;
    }

    /** Retorna el primer elemento sin eliminarlo. */
    public T verPrimero() {
        return cabeza != null ? cabeza.getDato() : null;
    }

    /** Retorna el último elemento sin eliminarlo. */
    public T verUltimo() {
        return cola != null ? cola.getDato() : null;
    }

    public boolean isEmpty() {
        return tamanio == 0;
    }

    public int getTamanio() {
        return tamanio;
    }
}
