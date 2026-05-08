import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class PageReplacementSimulator extends JFrame {
    private final JTextField sequenceField = new JTextField("7 0 1 2 0 3 0 4 2 3 0 3 2", 30);
    private final JSpinner framesSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 10, 1));
    private final JTextArea outputArea = new JTextArea(10, 55);
    private final ChartPanel chartPanel = new ChartPanel();

    public PageReplacementSimulator() {
        super("Simulador de Substituicao de Paginas");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel inputPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        inputPanel.add(new JLabel("Cadeia de paginas (separe por espaco, virgula ou ponto e virgula):"));
        inputPanel.add(sequenceField);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(new JLabel("Quantidade de quadros/molduras:"));
        controls.add(framesSpinner);
        JButton runButton = new JButton("Executar simulacao");
        controls.add(runButton);
        inputPanel.add(controls);

        outputArea.setEditable(false);
        outputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(outputArea);
        scroll.setBorder(BorderFactory.createTitledBorder("Resultados"));

        add(inputPanel, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(chartPanel, BorderLayout.SOUTH);

        runButton.addActionListener(e -> runSimulation());
        runSimulation();
        pack();
        setLocationRelativeTo(null);
    }

    private void runSimulation() {
        try {
            List<Integer> pages = parseSequence(sequenceField.getText());
            int frames = (Integer) framesSpinner.getValue();

            int fifo = fifo(pages, frames);
            int lru = lru(pages, frames);
            int clock = clock(pages, frames);
            int optimal = optimal(pages, frames);

            LinkedHashMap<String, Integer> results = new LinkedHashMap<>();
            results.put("FIFO", fifo);
            results.put("LRU", lru);
            results.put("Relogio", clock);
            results.put("Otimo", optimal);

            StringBuilder sb = new StringBuilder();
            sb.append("Sequencia: ").append(pages).append("\n");
            sb.append("Quadros de memoria: ").append(frames).append("\n\n");
            sb.append("Metodo 1 - FIFO: ").append(fifo).append(" faltas de pagina\n");
            sb.append("Metodo 2 - LRU: ").append(lru).append(" faltas de pagina\n");
            sb.append("Metodo 3 - Relogio: ").append(clock).append(" faltas de pagina\n");
            sb.append("Metodo 4 - Otimo: ").append(optimal).append(" faltas de pagina\n\n");
            sb.append("Analise rapida: quanto menor o numero de faltas, melhor foi o desempenho.\n");
            sb.append("O algoritmo Otimo tende a ter o menor resultado, pois conhece o futuro, mas nao e pratico em sistemas reais.");

            outputArea.setText(sb.toString());
            chartPanel.setResults(results);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static List<Integer> parseSequence(String text) {
        String[] parts = text.trim().split("[\\s,;]+");
        List<Integer> pages = new ArrayList<>();
        for (String part : parts) {
            if (!part.isBlank()) pages.add(Integer.parseInt(part));
        }
        if (pages.isEmpty()) throw new IllegalArgumentException("Informe pelo menos uma pagina.");
        return pages;
    }

    public static int fifo(List<Integer> pages, int frames) {
        Set<Integer> memory = new HashSet<>();
        Queue<Integer> queue = new LinkedList<>();
        int faults = 0;
        for (int page : pages) {
            if (!memory.contains(page)) {
                faults++;
                if (memory.size() == frames) {
                    int removed = queue.poll();
                    memory.remove(removed);
                }
                memory.add(page);
                queue.add(page);
            }
        }
        return faults;
    }

    public static int lru(List<Integer> pages, int frames) {
        LinkedHashMap<Integer, Integer> memory = new LinkedHashMap<>(frames, 0.75f, true);
        int faults = 0;
        for (int page : pages) {
            if (!memory.containsKey(page)) {
                faults++;
                if (memory.size() == frames) {
                    Integer leastRecentlyUsed = memory.keySet().iterator().next();
                    memory.remove(leastRecentlyUsed);
                }
            }
            memory.put(page, page);
        }
        return faults;
    }

    public static int clock(List<Integer> pages, int frames) {
        int[] memory = new int[frames];
        boolean[] referenceBits = new boolean[frames];
        Arrays.fill(memory, -1);
        int pointer = 0;
        int faults = 0;

        for (int page : pages) {
            int index = indexOf(memory, page);
            if (index != -1) {
                referenceBits[index] = true;
                continue;
            }

            faults++;
            while (referenceBits[pointer]) {
                referenceBits[pointer] = false;
                pointer = (pointer + 1) % frames;
            }
            memory[pointer] = page;
            referenceBits[pointer] = true;
            pointer = (pointer + 1) % frames;
        }
        return faults;
    }

    private static int indexOf(int[] array, int value) {
        for (int i = 0; i < array.length; i++) {
            if (array[i] == value) return i;
        }
        return -1;
    }

    public static int optimal(List<Integer> pages, int frames) {
        List<Integer> memory = new ArrayList<>();
        int faults = 0;
        for (int i = 0; i < pages.size(); i++) {
            int page = pages.get(i);
            if (memory.contains(page)) continue;

            faults++;
            if (memory.size() < frames) {
                memory.add(page);
            } else {
                int indexToReplace = 0;
                int farthestUse = -1;
                for (int j = 0; j < memory.size(); j++) {
                    int currentPage = memory.get(j);
                    int nextUse = nextUseIndex(pages, currentPage, i + 1);
                    if (nextUse == -1) {
                        indexToReplace = j;
                        break;
                    }
                    if (nextUse > farthestUse) {
                        farthestUse = nextUse;
                        indexToReplace = j;
                    }
                }
                memory.set(indexToReplace, page);
            }
        }
        return faults;
    }

    private static int nextUseIndex(List<Integer> pages, int page, int start) {
        for (int i = start; i < pages.size(); i++) {
            if (pages.get(i) == page) return i;
        }
        return -1;
    }

    static class ChartPanel extends JPanel {
        private LinkedHashMap<String, Integer> results = new LinkedHashMap<>();

        public ChartPanel() {
            setPreferredSize(new Dimension(650, 260));
            setBorder(BorderFactory.createTitledBorder("Grafico comparativo"));
        }

        public void setResults(LinkedHashMap<String, Integer> results) {
            this.results = results;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (results == null || results.isEmpty()) return;
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int max = Collections.max(results.values());
            int x = 60;
            int baseY = getHeight() - 45;
            int barWidth = 90;
            int gap = 45;
            int maxBarHeight = getHeight() - 100;

            g2.drawLine(40, baseY, getWidth() - 30, baseY);
            g2.drawString("Faltas de pagina", 40, 25);

            for (Map.Entry<String, Integer> entry : results.entrySet()) {
                int value = entry.getValue();
                int height = max == 0 ? 0 : (int) ((value / (double) max) * maxBarHeight);
                int y = baseY - height;

                g2.fillRect(x, y, barWidth, height);
                g2.drawRect(x, y, barWidth, height);
                g2.drawString(String.valueOf(value), x + barWidth / 2 - 5, y - 5);
                g2.drawString(entry.getKey(), x + 10, baseY + 20);
                x += barWidth + gap;
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PageReplacementSimulator().setVisible(true));
    }
}
