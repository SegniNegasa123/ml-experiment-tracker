package mlet.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.font.TextAttribute;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import mlet.data.CsvLoader;
import mlet.data.Dataset;
import mlet.exception.DatasetException;
import mlet.exception.InvalidSettingException;
import mlet.model.KNNModel;
import mlet.model.Model;
import mlet.model.NaiveBayesModel;
import mlet.storage.FileExperimentStorage;
import mlet.tracker.Experiment;
import mlet.tracker.ExperimentTracker;

/**
 * The window version of MLET. It uses the same tracker, models and saved experiments
 * as the console menu in {@link mlet.Main}.
 */
public final class App extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final String EXPERIMENTS_FILE = "data/experiments.txt";
    private static final String RESULT = "Result";
    private static final String HISTORY = "History";

    private final transient ExperimentTracker tracker;

    private final KeyButton iris = new KeyButton("Iris", "150 flowers");
    private final KeyButton wine = new KeyButton("Wine", "178 wines");
    private final KeyButton knn = new KeyButton("k-NN", "nearest neighbors");
    private final KeyButton naiveBayes = new KeyButton("Naive Bayes", "probabilities");
    private final NumberBox k = new NumberBox("k", "5");
    private final NumberBox split = new NumberBox("Split", "0.8");
    private final NumberBox seed = new NumberBox("Seed", "42");
    private final HintField notes = new HintField("Notes (optional)",
            Theme.FIELD, Theme.LINE, Theme.INK, Theme.MUTED);
    private final JLabel summary = new JLabel(" ");
    private final PillButton run =
            new PillButton("Run experiment", Theme.ORANGE, Color.WHITE, 12);
    private final JLabel error = new JLabel(" ");

    private final PillButton resultTab =
            new PillButton(RESULT, Theme.PAPER, Theme.INK, 8);
    private final PillButton historyTab =
            new PillButton(HISTORY, Theme.STAGE_DARK, Theme.STAGE_MUTED, 8);
    private final CardLayout pages = new CardLayout();
    private final JPanel page = new JPanel(pages);
    private final ResultView result = new ResultView();
    private final HistoryView history = new HistoryView(this::open);

    /**
     * Builds the window.
     *
     * @param tracker keeps and saves the experiments
     */
    App(ExperimentTracker tracker) {
        super("MLET");
        this.tracker = tracker;

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Theme.PAPER);
        content.add(new Header(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(20, 0));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(12, 28, 14, 28));
        body.add(buildStage(), BorderLayout.CENTER);
        body.add(buildControls(), BorderLayout.EAST);
        content.add(body, BorderLayout.CENTER);
        setContentPane(content);

        run.addActionListener(e -> runExperiment());
        resultTab.addActionListener(e -> showPage(RESULT));
        historyTab.addActionListener(e -> showPage(HISTORY));
        knn.addItemListener(e -> k.setEnabled(knn.isSelected()));
        iris.addItemListener(e -> showSummary());
        showSummary();
        getRootPane().setDefaultButton(run);
        history.show(tracker.getAll());

        setIconImage(icon());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1040, 560));
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();
        setSize(Math.min(1200, screen.width), Math.min(760, screen.height));
        setLocationRelativeTo(null);
    }

    /**
     * Opens the window.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        Locale.setDefault(Locale.ROOT);
        SwingUtilities.invokeLater(() -> {
            try {
                new App(new ExperimentTracker(
                        new FileExperimentStorage(EXPERIMENTS_FILE))).setVisible(true);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null,
                        "Could not read the saved experiments: " + e.getMessage()
                                + "\nFix or delete " + EXPERIMENTS_FILE + ", then start again.",
                        "MLET", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    /** Runs one experiment with the chosen settings and shows the result. */
    private void runExperiment() {
        try {
            Model model = knn.isSelected()
                    ? new KNNModel(k.readInt()) : new NaiveBayesModel();
            double splitRatio = split.readDecimal(0.1, 0.9);
            long randomSeed = seed.readLong();

            Experiment experiment = tracker.runExperiment(
                    loadDataset(), model, splitRatio, randomSeed, notes.getText().trim());
            history.show(tracker.getAll());
            notes.setText("");
            error.setText(" ");
            open(experiment);
        } catch (IOException | DatasetException | InvalidSettingException
                | IllegalArgumentException e) {
            error.setText("<html>" + e.getMessage() + "</html>");
        }
    }

    private Dataset loadDataset() throws DatasetException {
        return CsvLoader.load(iris.isSelected() ? "data/iris.csv" : "data/wine.csv");
    }

    /** Shows the number of features and the size of each class of the chosen dataset. */
    private void showSummary() {
        try {
            Dataset dataset = loadDataset();
            Map<String, Integer> sizes = new TreeMap<>();
            for (String label : dataset.getLabels()) {
                sizes.merge(label, 1, Integer::sum);
            }
            StringBuilder text = new StringBuilder();
            for (int size : sizes.values()) {
                text.append(text.length() == 0 ? "" : ", ").append(size);
            }
            summary.setText(dataset.getFeatureCount() + " features, "
                    + sizes.size() + " classes (" + text + ")");
        } catch (DatasetException e) {
            summary.setText(" ");
            error.setText("<html>" + e.getMessage() + "</html>");
        }
    }

    /** Shows one experiment on the result page. */
    private void open(Experiment experiment) {
        result.show(experiment);
        showPage(RESULT);
    }

    private void showPage(String name) {
        boolean showResult = name.equals(RESULT);
        resultTab.setColors(showResult ? Theme.PAPER : Theme.STAGE_DARK,
                showResult ? Theme.INK : Theme.STAGE_MUTED);
        historyTab.setColors(showResult ? Theme.STAGE_DARK : Theme.PAPER,
                showResult ? Theme.STAGE_MUTED : Theme.INK);
        pages.show(page, name);
    }

    private JComponent buildStage() {
        JPanel tabs = new RoundPanel(new GridLayout(1, 2), Theme.STAGE_DARK,
                Theme.STAGE_DARK, 10);
        tabs.setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));
        tabs.add(resultTab);
        tabs.add(historyTab);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 14));
        top.setOpaque(false);
        top.add(tabs);

        page.setOpaque(false);
        page.add(result, RESULT);
        page.add(history, HISTORY);

        JPanel stage = new RoundPanel(new BorderLayout(), Theme.STAGE, Theme.STAGE, 18);
        stage.add(top, BorderLayout.NORTH);
        stage.add(page, BorderLayout.CENTER);
        return stage;
    }

    private JComponent buildControls() {
        choose(iris, wine);
        choose(knn, naiveBayes);

        JPanel numbers = new JPanel(new GridLayout(1, 3, 8, 0));
        numbers.add(k);
        numbers.add(split);
        numbers.add(seed);
        numbers.setOpaque(false);

        JPanel settings = new JPanel(new BorderLayout(0, 8));
        settings.add(numbers, BorderLayout.NORTH);
        settings.add(notes, BorderLayout.CENTER);

        summary.setFont(Theme.sans(Font.PLAIN, 12));
        summary.setForeground(Theme.MUTED);
        JPanel datasets = new JPanel(new BorderLayout(0, 7));
        JPanel datasetKeys = pair(iris, wine);
        datasetKeys.setOpaque(false);
        datasets.add(datasetKeys, BorderLayout.NORTH);
        datasets.add(summary, BorderLayout.CENTER);

        run.setFont(Theme.sans(Font.BOLD, 16));
        run.setPreferredSize(new Dimension(0, 46));
        error.setFont(Theme.sans(Font.BOLD, 13));
        error.setForeground(Theme.ORANGE.darker());
        error.setVerticalAlignment(JLabel.TOP);

        JPanel controls = new JPanel(new GridBagLayout());
        controls.setOpaque(false);
        controls.setPreferredSize(new Dimension(320, 0));
        GridBagConstraints place = new GridBagConstraints();
        place.gridx = 0;
        place.weightx = 1;
        place.fill = GridBagConstraints.BOTH;
        place.insets = new Insets(0, 0, 9, 0);
        controls.add(card("Dataset", datasets), place);
        controls.add(card("Model", pair(knn, naiveBayes)), place);
        controls.add(card("Settings", settings), place);
        controls.add(run, place);
        place.weighty = 1;
        controls.add(error, place);
        return controls;
    }

    /** Makes two keys work as a choice, with the first one chosen. */
    private static void choose(KeyButton first, KeyButton second) {
        ButtonGroup group = new ButtonGroup();
        group.add(first);
        group.add(second);
        first.setSelected(true);
    }

    private static JPanel pair(JComponent left, JComponent right) {
        JPanel pair = new JPanel(new GridLayout(1, 2, 8, 0));
        pair.add(left);
        pair.add(right);
        return pair;
    }

    private static JPanel card(String title, JPanel content) {
        JLabel heading = new JLabel(title.toUpperCase());
        heading.setFont(Theme.sans(Font.BOLD, 13)
                .deriveFont(Map.of(TextAttribute.TRACKING, 0.06)));
        heading.setForeground(Theme.TEAL);
        content.setOpaque(false);

        JPanel card = new RoundPanel(new BorderLayout(0, 7), Theme.CARD, Theme.LINE, 14);
        card.setBorder(BorderFactory.createEmptyBorder(10, 16, 12, 16));
        card.add(heading, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private static BufferedImage icon() {
        BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = Theme.smooth(image.getGraphics());
        Theme.logo(g2, 4, 4, 38);
        g2.dispose();
        return image;
    }

    /** The bar at the top with the logo and the name. */
    private static final class Header extends JPanel {
        private static final long serialVersionUID = 1L;

        Header() {
            setPreferredSize(new Dimension(0, 50));
            setBackground(Theme.PAPER);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = Theme.smooth(g);
            Theme.logo(g2, 28, 15, 15);
            g2.setFont(Theme.serif(27));
            g2.setColor(Theme.INK);
            g2.drawString("MLET", 60, 35);
            g2.setColor(Theme.LINE);
            g2.fillRect(0, getHeight() - 1, getWidth(), 1);
            g2.dispose();
        }
    }
}
