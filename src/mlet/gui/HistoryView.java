package mlet.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FileDialog;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.SwingUtilities;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;

import mlet.exception.InvalidSettingException;
import mlet.storage.CsvExporter;
import mlet.tracker.Experiment;
import mlet.tracker.ExperimentText;
import mlet.tracker.Metrics;

/**
 * Lists all saved experiments. Clicking two of them compares them, and clicking a
 * column title sorts by it.
 */
final class HistoryView extends JPanel {
    private static final long serialVersionUID = 1L;

    private final ExperimentTable model = new ExperimentTable();
    private final JTable table = new CompareTable(model);
    private final JLabel message = new JLabel();
    private final PillButton export =
            new PillButton("Export", Theme.PAPER, Theme.INK, 12);

    HistoryView() {
        super(new BorderLayout(0, 14));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(20, 30, 24, 30));

        styleTable();
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setBackground(Theme.STAGE);
        scroll.setColumnHeaderView(table.getTableHeader());
        scroll.getVerticalScrollBar().setUI(new ThinScrollBar());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        scroll.getVerticalScrollBar().setUnitIncrement(20);

        message.setFont(Theme.serif(22));
        message.setForeground(Theme.PAPER);
        export.addActionListener(e -> export());

        JPanel bottom = new JPanel(new BorderLayout(16, 0));
        bottom.setOpaque(false);
        bottom.add(message, BorderLayout.CENTER);
        bottom.add(export, BorderLayout.EAST);

        add(scroll, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        table.getSelectionModel().addListSelectionListener(e -> updateMessage());
        updateMessage();
    }

    /** Shows this list of experiments, oldest first. */
    void show(List<Experiment> experiments) {
        model.setExperiments(experiments);
        updateMessage();
    }

    private void updateMessage() {
        int[] rows = table.getSelectedRows();
        export.setEnabled(model.getRowCount() > 0);
        if (model.getRowCount() == 0) {
            message.setText("No experiments yet.");
        } else if (rows.length == 2) {
            Experiment first = model.get(table.convertRowIndexToModel(rows[0]));
            Experiment second = model.get(table.convertRowIndexToModel(rows[1]));
            message.setText(ExperimentText.better(first, second));
        } else {
            message.setText(model.getRowCount() == 1 ? "" : "Click two experiments to compare.");
        }
    }

    private void export() {
        Frame window = (Frame) SwingUtilities.getWindowAncestor(this);
        FileDialog dialog = new FileDialog(window, "Export experiments", FileDialog.SAVE);
        dialog.setFile("experiments.csv");
        dialog.setVisible(true);
        if (dialog.getFile() == null) {
            return;
        }
        exportTo(new File(dialog.getDirectory(), dialog.getFile()).getPath());
    }

    /** Exports to the chosen file and shows the result in the message line. */
    void exportTo(String fileName) {
        try {
            message.setText("Exported " + CsvExporter.export(
                    fileName, model.experiments).getFileName());
        } catch (IOException | InvalidSettingException | IllegalArgumentException e) {
            message.setText("<html>" + e.getMessage() + "</html>");
        }
    }

    private void styleTable() {
        table.setRowHeight(40);
        table.setFont(Theme.sans(Font.PLAIN, 14));
        table.setBackground(Theme.STAGE);
        table.setForeground(Theme.PAPER);
        table.setSelectionBackground(Theme.PAPER);
        table.setSelectionForeground(Theme.INK);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(0x2F5B5F));
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setDefaultRenderer(Object.class, new Cell());
        table.setRowSorter(new BestFirstSorter(model));

        int[] widths = {44, 66, 112, 52, 56, 80, 84, 84};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setBackground(Theme.STAGE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 34));
        table.getTableHeader().setDefaultRenderer(new Title());
    }

    /** The table content: one row for each experiment. */
    private static final class ExperimentTable extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        private static final String[] TITLES = {"No.", "Dataset", "Model", "Split", "Seed",
            "Correct", "Accuracy", "F1-score"};
        private static final int ACCURACY = 6;
        private static final int F1 = 7;

        private transient List<Experiment> experiments = new ArrayList<>();

        void setExperiments(List<Experiment> newExperiments) {
            experiments = new ArrayList<>(newExperiments);
            fireTableDataChanged();
        }

        Experiment get(int row) {
            return experiments.get(row);
        }

        @Override
        public int getRowCount() {
            return experiments.size();
        }

        @Override
        public int getColumnCount() {
            return TITLES.length;
        }

        @Override
        public String getColumnName(int column) {
            return TITLES[column];
        }

        @Override
        public Object getValueAt(int row, int column) {
            Experiment experiment = experiments.get(row);
            Metrics metrics = experiment.getMetrics();
            switch (column) {
                case 0:
                    return experiment.getId();
                case 1:
                    return experiment.getDatasetName();
                case 2:
                    String parameters = ExperimentText.parameters(experiment);
                    return experiment.getModelName()
                            + (parameters.isEmpty() ? "" : ", " + parameters);
                case 3:
                    return experiment.getSplitRatio();
                case 4:
                    return experiment.getSeed();
                case 5:
                    return metrics.hasConfusionMatrix()
                            ? metrics.getCorrectCount() + " of " + metrics.getTotalCount() : "n/a";
                case ACCURACY:
                    return metrics.getAccuracy();
                default:
                    return metrics.getF1();
            }
        }
    }

    /** A table where a click selects or unselects a row, with at most two selected rows. */
    private static final class CompareTable extends JTable {
        private static final long serialVersionUID = 1L;

        CompareTable(ExperimentTable model) {
            super(model);
        }

        @Override
        public void changeSelection(int row, int column, boolean toggle, boolean extend) {
            if (extend) {
                return;
            }
            if (!isRowSelected(row) && getSelectedRowCount() == 2) {
                clearSelection();
            }
            super.changeSelection(row, column, true, false);
        }
    }

    /** Sorts numbers as numbers, and shows the best score first. */
    private static final class BestFirstSorter extends TableRowSorter<ExperimentTable> {

        BestFirstSorter(ExperimentTable model) {
            super(model);
            for (int column : new int[] {0, 3, 4, ExperimentTable.ACCURACY, ExperimentTable.F1}) {
                setComparator(column, (Object a, Object b) ->
                        Double.compare(sortValue(a), sortValue(b)));
            }
            setSortable(5, false);
        }

        /** Missing scores count as lowest, so they never appear as the best. */
        private static double sortValue(Object value) {
            double number = ((Number) value).doubleValue();
            return Double.isNaN(number) ? Double.NEGATIVE_INFINITY : number;
        }

        @Override
        public void toggleSortOrder(int column) {
            boolean score = column == ExperimentTable.ACCURACY || column == ExperimentTable.F1;
            boolean alreadySorted = !getSortKeys().isEmpty()
                    && getSortKeys().get(0).getColumn() == column;
            if (score && !alreadySorted) {
                setSortKeys(List.of(new RowSorter.SortKey(column, SortOrder.DESCENDING)));
            } else {
                super.toggleSortOrder(column);
            }
        }
    }

    /** Draws one table cell. */
    private static final class Cell extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focused, int row, int column) {
            int modelColumn = table.convertColumnIndexToModel(column);
            boolean score = modelColumn == ExperimentTable.ACCURACY
                    || modelColumn == ExperimentTable.F1;
            super.getTableCellRendererComponent(table,
                    score ? ExperimentText.metric((Double) value) : value,
                    selected, false, row, column);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 6));
            return this;
        }
    }

    /** Draws a column title. The sorted column is shown in brass. */
    private static final class Title extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            List<? extends RowSorter.SortKey> keys = table.getRowSorter().getSortKeys();
            boolean sorted = !keys.isEmpty()
                    && keys.get(0).getSortOrder() != SortOrder.UNSORTED
                    && keys.get(0).getColumn() == table.convertColumnIndexToModel(column);
            setBackground(Theme.STAGE);
            setForeground(sorted ? Theme.BRASS : Theme.STAGE_MUTED);
            setFont(Theme.sans(Font.BOLD, 13));
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 6));
            return this;
        }
    }

    /** A thin scroll bar without arrow buttons. */
    private static final class ThinScrollBar extends BasicScrollBarUI {

        @Override
        protected void paintTrack(Graphics g, JComponent bar, Rectangle track) {
            g.setColor(Theme.STAGE);
            g.fillRect(track.x, track.y, track.width, track.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent bar, Rectangle thumb) {
            Graphics2D g2 = Theme.smooth(g);
            Theme.fill(g2, Theme.STAGE_MUTED, thumb.x, thumb.y, thumb.width, thumb.height, 4);
            g2.dispose();
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return hiddenButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return hiddenButton();
        }

        private static JButton hiddenButton() {
            JButton button = new JButton();
            button.setPreferredSize(new Dimension(0, 0));
            return button;
        }
    }
}
