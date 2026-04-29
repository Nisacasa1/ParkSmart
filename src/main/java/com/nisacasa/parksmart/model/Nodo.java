package com.nisacasa.parksmart.model;

/**
 * Nodo genérico para la Lista Doblemente Enlazada.
 * Cada nodo almacena un dato de tipo T y referencias al nodo anterior y siguiente.
 *
 * @param <T> Tipo de dato almacenado en el nodo
 */
public class Nodo<T> {

    private T dato;
    private Nodo<T> siguiente;
    private Nodo<T> anterior;

    public Nodo(T dato) {
        this.dato = dato;
        this.siguiente = null;
        this.anterior = null;
    }

    public T getDato() {
        return dato;
    }

    public void setDato(T dato) {
        this.dato = dato;
    }

    public Nodo<T> getSiguiente() {
        return siguiente;
    }

    public void setSiguiente(Nodo<T> siguiente) {
        this.siguiente = siguiente;
    }

    public Nodo<T> getAnterior() {
        return anterior;
    }

    public void setAnterior(Nodo<T> anterior) {
        this.anterior = anterior;
    }
}
