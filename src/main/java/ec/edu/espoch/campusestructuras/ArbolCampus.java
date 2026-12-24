package ec.edu.espoch.campusestructuras;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

class Nodo {
    String nombre;
    List<Nodo> hijos = new ArrayList<>();

    Nodo(String nombre) {
        this.nombre = nombre;
    }
}

public class ArbolCampus {
    Nodo raiz;

    public ArbolCampus() {
        construir();
    }

    private void construir() {
        raiz = new Nodo("Campus");
        Nodo academico = new Nodo("Académico");
        Nodo servicios = new Nodo("Servicios");
        raiz.hijos.add(academico);
        raiz.hijos.add(servicios);

        academico.hijos.add(new Nodo("Laboratorio"));
        academico.hijos.add(new Nodo("Aulas"));

        servicios.hijos.add(new Nodo("Entrada"));
        servicios.hijos.add(new Nodo("Biblioteca"));
        servicios.hijos.add(new Nodo("Cafetería"));
    }

    public List<String> preorden() {
        List<String> resultado = new ArrayList<>();
        preorden(raiz, resultado);
        return resultado;
    }

    private void preorden(Nodo nodo, List<String> resultado) {
        if (nodo == null) {
            return;
        }
        resultado.add(nodo.nombre);
        for (Nodo hijo : nodo.hijos) {
            preorden(hijo, resultado);
        }
    }

    public List<String> porNiveles() {
        List<String> resultado = new ArrayList<>();
        if (raiz == null) {
            return resultado;
        }
        Queue<Nodo> cola = new LinkedList<>();
        cola.add(raiz);
        while (!cola.isEmpty()) {
            Nodo actual = cola.poll();
            resultado.add(actual.nombre);
            for (Nodo hijo : actual.hijos) {
                cola.add(hijo);
            }
        }
        return resultado;
    }

    public int altura() {
        return altura(raiz);
    }

    private int altura(Nodo nodo) {
        if (nodo == null || nodo.hijos.isEmpty()) {
            return 0;
        }
        int max = 0;
        for (Nodo hijo : nodo.hijos) {
            int a = altura(hijo);
            if (a > max) {
                max = a;
            }
        }
        return max + 1;
    }

    public int totalNodos() {
        return total(raiz);
    }

    private int total(Nodo nodo) {
        if (nodo == null) {
            return 0;
        }
        int t = 1;
        for (Nodo hijo : nodo.hijos) {
            t += total(hijo);
        }
        return t;
    }

    public List<String> hojas() {
        List<String> resultado = new ArrayList<>();
        hojas(raiz, resultado);
        return resultado;
    }

    private void hojas(Nodo nodo, List<String> resultado) {
        if (nodo == null) {
            return;
        }
        if (nodo.hijos.isEmpty()) {
            resultado.add(nodo.nombre);
        } else {
            for (Nodo hijo : nodo.hijos) {
                hojas(hijo, resultado);
            }
        }
    }
}