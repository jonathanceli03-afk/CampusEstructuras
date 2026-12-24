package ec.edu.espoch.campusestructuras;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Ventana extends JFrame {
    final ArbolCampus arbol = new ArbolCampus();
    final GrafoCampus grafo = new GrafoCampus();
    JTabbedPane pestañas;
    JLabel info;
    JComboBox<String> cbOrigen;
    JComboBox<String> cbDestino;
    JLabel lblBfs;
    JLabel lblDfs;
    JLabel lblRuta;
    List<String> resaltar = new ArrayList<>();
    Map<String, Point> posGrafo = new LinkedHashMap<>();

    public Ventana() {
        grafo.agregarArista("Entrada", "Biblioteca", 120);
        grafo.agregarArista("Entrada", "Cafetería", 80);
        grafo.agregarArista("Biblioteca", "Laboratorio", 100);
        grafo.agregarArista("Biblioteca", "Aulas", 200);
        grafo.agregarArista("Cafetería", "Biblioteca", 30);
        grafo.agregarArista("Cafetería", "Laboratorio", 170);
        grafo.agregarArista("Laboratorio", "Aulas", 60);

        setTitle("CampusEstructuras");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 700);
        setLocationRelativeTo(null);

        pestañas = new JTabbedPane();
        pestañas.addTab("Árbol", panelArbol());
        pestañas.addTab("Grafo", panelGrafo());
        add(pestañas);
    }

    JPanel panelArbol() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel dibujo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                dibujarArbol((Graphics2D) g, getWidth(), getHeight());
            }
        };
        dibujo.setPreferredSize(new Dimension(700, 420));
        dibujo.setBackground(Color.WHITE);
        panel.add(dibujo, BorderLayout.CENTER);

        JPanel sur = new JPanel(new BorderLayout(8, 8));
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        JButton btnPre = new JButton("Preorden");
        JButton btnNiv = new JButton("Por niveles");
        info = new JLabel();
        actualizarInfo();
        botones.add(btnPre);
        botones.add(btnNiv);
        sur.add(botones, BorderLayout.NORTH);
        sur.add(info, BorderLayout.SOUTH);
        panel.add(sur, BorderLayout.SOUTH);

        btnPre.addActionListener(e -> {
            List<String> orden = arbol.preorden();
            dibujo.repaint();
            info.setText("<html>Preorden: " + unir(orden, " → ") + "<br>" + infoTexto() + "</html>");
        });
        btnNiv.addActionListener(e -> {
            List<String> orden = arbol.porNiveles();
            dibujo.repaint();
            info.setText("<html>Por niveles: " + unir(orden, " → ") + "<br>" + infoTexto() + "</html>");
        });
        return panel;
    }

    private void actualizarInfo() {
        info.setText("<html>" + infoTexto() + "</html>");
    }

    private String infoTexto() {
        return "Raíz: " + arbol.raiz.nombre + " | Hojas: " + arbol.hojas().size()
                + " | Nodos: " + arbol.totalNodos() + " | Altura: " + arbol.altura();
    }

    private String unir(List<String> lista, String sep) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lista.size(); i++) {
            if (i > 0) {
                sb.append(sep);
            }
            sb.append(lista.get(i));
        }
        return sb.toString();
    }

    JPanel panelGrafo() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        posGrafo.put("Entrada", new Point(130, 120));
        posGrafo.put("Biblioteca", new Point(300, 50));
        posGrafo.put("Cafetería", new Point(300, 190));
        posGrafo.put("Laboratorio", new Point(470, 120));
        posGrafo.put("Aulas", new Point(640, 120));

        cbOrigen = new JComboBox<>();
        cbDestino = new JComboBox<>();
        for (String v : grafo.vertices()) {
            cbOrigen.addItem(v);
            cbDestino.addItem(v);
        }
        cbOrigen.setSelectedItem("Entrada");
        cbDestino.setSelectedItem("Aulas");

        lblBfs = new JLabel(" ");
        lblDfs = new JLabel(" ");
        lblRuta = new JLabel(" ");

        JPanel norte = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        norte.add(new JLabel("Origen:"));
        norte.add(cbOrigen);
        norte.add(new JLabel("Destino:"));
        norte.add(cbDestino);
        JButton btnBfs = new JButton("BFS");
        JButton btnDfs = new JButton("DFS");
        JButton btnRuta = new JButton("Ruta más corta");
        norte.add(btnBfs);
        norte.add(btnDfs);
        norte.add(btnRuta);
        panel.add(norte, BorderLayout.NORTH);

        JPanel dibujo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                dibujarGrafo((Graphics2D) g);
            }
        };
        dibujo.setPreferredSize(new Dimension(780, 400));
        dibujo.setBackground(Color.WHITE);
        panel.add(dibujo, BorderLayout.CENTER);

        JPanel sur = new JPanel(new GridLayout(3, 1, 4, 4));
        sur.setBorder(new EmptyBorder(4, 8, 8, 8));
        lblBfs.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblDfs.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblRuta.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblRuta.setForeground(new Color(0x1a, 0x5a, 0x1a));
        sur.add(lblBfs);
        sur.add(lblDfs);
        sur.add(lblRuta);
        panel.add(sur, BorderLayout.SOUTH);

        btnBfs.addActionListener(e -> {
            String ini = (String) cbOrigen.getSelectedItem();
            List<String> orden = grafo.bfs(ini);
            lblBfs.setText("BFS desde " + ini + ": " + unir(orden, " → "));
            lblDfs.setText(" ");
            lblRuta.setText(" ");
            resaltar = orden;
            dibujo.repaint();
        });
        btnDfs.addActionListener(e -> {
            String ini = (String) cbOrigen.getSelectedItem();
            List<String> orden = grafo.dfs(ini);
            lblDfs.setText("DFS desde " + ini + ": " + unir(orden, " → "));
            lblBfs.setText(" ");
            lblRuta.setText(" ");
            resaltar = orden;
            dibujo.repaint();
        });
        btnRuta.addActionListener(e -> {
            String ini = (String) cbOrigen.getSelectedItem();
            String fin = (String) cbDestino.getSelectedItem();
            GrafoCampus.DijkstraResultado dij = grafo.dijkstra(ini, fin);
            List<String> pocos = grafo.rutaMenosTramos(ini, fin);
            int distPocos = grafo.pesoCamino(pocos);
            lblBfs.setText(" ");
            lblDfs.setText(" ");
            if (dij.distancia < 0) {
                lblRuta.setText("No hay ruta de " + ini + " a " + fin);
                resaltar = new ArrayList<>();
            } else {
                lblRuta.setText("Dijkstra: " + unir(dij.ruta, " → ") + " = " + dij.distancia + " m"
                        + " | Menos tramos: " + unir(pocos, " → ") + " = " + distPocos + " m");
                resaltar = dij.ruta;
            }
            dibujo.repaint();
        });
        return panel;
    }

    private void dibujarArbol(Graphics2D g2, int ancho, int alto) {
        if (arbol.raiz == null) {
            return;
        }
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Map<Nodo, Point> pos = new HashMap<>();
        int[] indice = {0};
        calcularPosiciones(arbol.raiz, 0, ancho / 2, 50, alto - 80, pos, indice);
        dibujarAristasArbol(g2, arbol.raiz, pos);
        dibujarNodosArbol(g2, arbol.raiz, pos);
    }

    private void calcularPosiciones(Nodo nodo, int nivel, int x, int y, int alto, Map<Nodo, Point> pos, int[] indice) {
        if (nodo == null) {
            return;
        }
        if (nodo.hijos.isEmpty()) {
            pos.put(nodo, new Point(x + indice[0] * 140, y + nivel * 70));
            indice[0]++;
        } else {
            int cx = x;
            for (Nodo h : nodo.hijos) {
                calcularPosiciones(h, nivel + 1, cx, y, alto, pos, indice);
                cx += 140;
            }
            Point p1 = pos.get(nodo.hijos.get(0));
            Point p2 = pos.get(nodo.hijos.get(nodo.hijos.size() - 1));
            pos.put(nodo, new Point((p1.x + p2.x) / 2, y + nivel * 70));
        }
    }

    private void dibujarAristasArbol(Graphics2D g2, Nodo nodo, Map<Nodo, Point> pos) {
        if (nodo == null) {
            return;
        }
        Point p = pos.get(nodo);
        g2.setColor(new Color(140, 140, 140));
        g2.setStroke(new BasicStroke(2));
        for (Nodo h : nodo.hijos) {
            Point c = pos.get(h);
            if (p != null && c != null) {
                g2.drawLine(p.x, p.y, c.x, c.y);
            }
            dibujarAristasArbol(g2, h, pos);
        }
    }

    private void dibujarNodosArbol(Graphics2D g2, Nodo nodo, Map<Nodo, Point> pos) {
        if (nodo == null) {
            return;
        }
        Point p = pos.get(nodo);
        if (p == null) {
            return;
        }
        boolean raiz = nodo == arbol.raiz;
        g2.setColor(raiz ? new Color(255, 200, 120) : new Color(200, 220, 255));
        g2.fillOval(p.x - 22, p.y - 22, 44, 44);
        g2.setColor(Color.BLACK);
        g2.drawOval(p.x - 22, p.y - 22, 44, 44);
        g2.drawString(nodo.nombre, p.x - 7, p.y + 5);
        for (Nodo h : nodo.hijos) {
            dibujarNodosArbol(g2, h, pos);
        }
    }

    private void dibujarGrafo(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Set<String> dibujadas = new HashSet<>();
        g2.setColor(Color.GRAY);
        g2.setStroke(new BasicStroke(2));
        for (String u : grafo.vertices()) {
            for (Arista ar : obtenerAristas(u)) {
                String v = ar.destino;
                String clave = u.compareTo(v) < 0 ? u + "|" + v : v + "|" + u;
                if (dibujadas.contains(clave)) {
                    continue;
                }
                dibujadas.add(clave);
                Point pu = posGrafo.get(u);
                Point pv = posGrafo.get(v);
                if (pu == null || pv == null) {
                    continue;
                }
                g2.drawLine(pu.x, pu.y, pv.x, pv.y);
                int mx = (pu.x + pv.x) / 2;
                int my = (pu.y + pv.y) / 2;
                g2.setColor(new Color(60, 60, 60));
                g2.drawString(ar.peso + " m", mx + 4, my - 4);
            }
        }
        if (resaltar != null && resaltar.size() >= 2) {
            g2.setStroke(new BasicStroke(5));
            g2.setColor(new Color(220, 50, 50));
            for (int i = 0; i + 1 < resaltar.size(); i++) {
                String a = resaltar.get(i);
                String b = resaltar.get(i + 1);
                if (pesoEntre(a, b) >= 0) {
                    Point pa = posGrafo.get(a);
                    Point pb = posGrafo.get(b);
                    if (pa != null && pb != null) {
                        g2.drawLine(pa.x, pa.y, pb.x, pb.y);
                    }
                }
            }
        }
        for (String v : grafo.vertices()) {
            Point p = posGrafo.get(v);
            if (p == null) {
                continue;
            }
            boolean enCamino = resaltar != null && resaltar.contains(v);
            g2.setColor(enCamino ? new Color(220, 50, 50) : new Color(100, 150, 255));
            g2.fillOval(p.x - 22, p.y - 22, 44, 44);
            g2.setColor(Color.BLACK);
            g2.drawOval(p.x - 22, p.y - 22, 44, 44);
            g2.drawString(v, p.x - 7, p.y + 5);
        }
    }

    private List<Arista> obtenerAristas(String u) {
        return grafo.adyacencia.getOrDefault(u, new ArrayList<>());
    }

    private int pesoEntre(String a, String b) {
        for (Arista ar : obtenerAristas(a)) {
            if (ar.destino.equals(b)) {
                return ar.peso;
            }
        }
        return -1;
    }
}