package ec.edu.espoch.campusestructuras;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;

class Arista {
    String destino;
    int peso;

    Arista(String destino, int peso) {
        this.destino = destino;
        this.peso = peso;
    }
}

public class GrafoCampus {
    Map<String, List<Arista>> adyacencia = new LinkedHashMap<>();

    public void agregarArista(String origen, String destino, int peso) {
        adyacencia.putIfAbsent(origen, new ArrayList<>());
        adyacencia.putIfAbsent(destino, new ArrayList<>());
        adyacencia.get(origen).add(new Arista(destino, peso));
        adyacencia.get(destino).add(new Arista(origen, peso));
    }

    public List<String> bfs(String inicio) {
        List<String> orden = new ArrayList<>();
        if (!adyacencia.containsKey(inicio)) {
            return orden;
        }
        Set<String> visitados = new LinkedHashSet<>();
        Queue<String> cola = new LinkedList<>();
        visitados.add(inicio);
        cola.add(inicio);
        while (!cola.isEmpty()) {
            String actual = cola.poll();
            orden.add(actual);
            for (Arista arista : adyacencia.get(actual)) {
                if (!visitados.contains(arista.destino)) {
                    visitados.add(arista.destino);
                    cola.add(arista.destino);
                }
            }
        }
        return orden;
    }

    public List<String> dfs(String inicio) {
        List<String> orden = new ArrayList<>();
        if (!adyacencia.containsKey(inicio)) {
            return orden;
        }
        Set<String> visitados = new LinkedHashSet<>();
        dfs(inicio, visitados, orden);
        return orden;
    }

    private void dfs(String actual, Set<String> visitados, List<String> orden) {
        visitados.add(actual);
        orden.add(actual);
        for (Arista arista : adyacencia.get(actual)) {
            if (!visitados.contains(arista.destino)) {
                dfs(arista.destino, visitados, orden);
            }
        }
    }

    public List<String> rutaMenosTramos(String origen, String destino) {
        List<String> ruta = new ArrayList<>();
        if (!adyacencia.containsKey(origen) || !adyacencia.containsKey(destino)) {
            return ruta;
        }
        Map<String, String> padre = new HashMap<>();
        Set<String> visitados = new HashSet<>();
        Queue<String> cola = new LinkedList<>();
        visitados.add(origen);
        cola.add(origen);
        padre.put(origen, null);
        boolean encontrado = false;
        while (!cola.isEmpty() && !encontrado) {
            String actual = cola.poll();
            if (actual.equals(destino)) {
                encontrado = true;
                break;
            }
            for (Arista arista : adyacencia.get(actual)) {
                if (!visitados.contains(arista.destino)) {
                    visitados.add(arista.destino);
                    padre.put(arista.destino, actual);
                    cola.add(arista.destino);
                }
            }
        }
        if (encontrado || origen.equals(destino)) {
            String temp = destino;
            while (temp != null) {
                ruta.add(0, temp);
                temp = padre.get(temp);
            }
        }
        return ruta;
    }

    public int pesoCamino(List<String> ruta) {
        int total = 0;
        for (int i = 0; i + 1 < ruta.size(); i++) {
            String u = ruta.get(i);
            String v = ruta.get(i + 1);
            for (Arista arista : adyacencia.get(u)) {
                if (arista.destino.equals(v)) {
                    total += arista.peso;
                    break;
                }
            }
        }
        return total;
    }

    public static class DijkstraResultado {
        public List<String> ruta = new ArrayList<>();
        public int distancia = -1;
    }

    public DijkstraResultado dijkstra(String origen, String destino) {
        DijkstraResultado res = new DijkstraResultado();
        if (!adyacencia.containsKey(origen) || !adyacencia.containsKey(destino)) {
            return res;
        }
        Map<String, Integer> dist = new HashMap<>();
        Map<String, String> padre = new HashMap<>();
        PriorityQueue<NodoDistancia> cola = new PriorityQueue<>(Comparator.comparingInt(n -> n.distancia));
        for (String v : adyacencia.keySet()) {
            dist.put(v, Integer.MAX_VALUE);
        }
        dist.put(origen, 0);
        padre.put(origen, null);
        cola.add(new NodoDistancia(origen, 0));
        while (!cola.isEmpty()) {
            NodoDistancia nd = cola.poll();
            String actual = nd.nodo;
            if (nd.distancia > dist.get(actual)) {
                continue;
            }
            if (actual.equals(destino)) {
                break;
            }
            for (Arista arista : adyacencia.get(actual)) {
                int nuevaDist = dist.get(actual) + arista.peso;
                if (nuevaDist < dist.get(arista.destino)) {
                    dist.put(arista.destino, nuevaDist);
                    padre.put(arista.destino, actual);
                    cola.add(new NodoDistancia(arista.destino, nuevaDist));
                }
            }
        }
        if (dist.get(destino) != Integer.MAX_VALUE) {
            res.distancia = dist.get(destino);
            String temp = destino;
            while (temp != null) {
                res.ruta.add(0, temp);
                temp = padre.get(temp);
            }
        }
        return res;
    }

    public Set<String> vertices() {
        return adyacencia.keySet();
    }

    private static class NodoDistancia {
        String nodo;
        int distancia;

        NodoDistancia(String n, int d) {
            this.nodo = n;
            this.distancia = d;
        }
    }
}