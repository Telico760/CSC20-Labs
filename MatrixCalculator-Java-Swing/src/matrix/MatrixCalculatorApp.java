package matrix;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.text.DecimalFormat;

public class MatrixCalculatorApp extends JFrame {
    private static final int MAX_SIZE = 10;
    private final JTable tableA = new JTable();
    private final JTable tableB = new JTable();
    private final JTable resultTable = new JTable();
    private final JSpinner rowsA = spinner();
    private final JSpinner colsA = spinner();
    private final JSpinner rowsB = spinner();
    private final JSpinner colsB = spinner();
    private final JLabel status = new JLabel("Ready");

    public MatrixCalculatorApp() {
        super("Matrix Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 650));
        setLocationByPlatform(true);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(16, 16, 16, 16));
        setContentPane(root);

        JLabel title = new JLabel("Matrix Calculator");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        JLabel help = new JLabel("Enter values, then add, subtract, or multiply the matrices.");
        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(title); heading.add(Box.createVerticalStrut(4)); heading.add(help);
        root.add(heading, BorderLayout.NORTH);

        JSplitPane inputs = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                matrixPanel("Matrix A", tableA, rowsA, colsA), matrixPanel("Matrix B", tableB, rowsB, colsB));
        inputs.setResizeWeight(.5);

        resultTable.setEnabled(false);
        resultTable.setRowHeight(30);
        resultTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        JScrollPane resultScroll = new JScrollPane(resultTable);
        resultScroll.setBorder(BorderFactory.createTitledBorder("Result"));

        JSplitPane center = new JSplitPane(JSplitPane.VERTICAL_SPLIT, inputs, resultScroll);
        center.setResizeWeight(.58);
        root.add(center, BorderLayout.CENTER);

        JButton add = new JButton("Add (A + B)");
        JButton subtract = new JButton("Subtract (A - B)");
        JButton multiply = new JButton("Multiply (A × B)");
        JButton clear = new JButton("Clear");
        JButton copy = new JButton("Copy Result");
        add.addActionListener(e -> calculate('+'));
        subtract.addActionListener(e -> calculate('-'));
        multiply.addActionListener(e -> calculate('*'));
        clear.addActionListener(e -> clearAll());
        copy.addActionListener(e -> copyResult());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(add); buttons.add(subtract); buttons.add(multiply); buttons.add(clear); buttons.add(copy);
        JPanel south = new JPanel(new BorderLayout());
        south.add(buttons, BorderLayout.NORTH);
        status.setBorder(new EmptyBorder(5, 5, 0, 0));
        south.add(status, BorderLayout.SOUTH);
        root.add(south, BorderLayout.SOUTH);

        rowsA.setValue(2); colsA.setValue(2); rowsB.setValue(2); colsB.setValue(2);
        resize(tableA, 2, 2); resize(tableB, 2, 2);
        fillExample();
        pack();
        setSize(1000, 720);
    }

    private static JSpinner spinner() { return new JSpinner(new SpinnerNumberModel(2, 1, MAX_SIZE, 1)); }

    private JPanel matrixPanel(String name, JTable table, JSpinner rows, JSpinner cols) {
        table.setRowHeight(30);
        table.setCellSelectionEnabled(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        rows.addChangeListener(e -> resize(table, (int) rows.getValue(), (int) cols.getValue()));
        cols.addChangeListener(e -> resize(table, (int) rows.getValue(), (int) cols.getValue()));
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(new JLabel("Rows:")); controls.add(rows);
        controls.add(new JLabel("Columns:")); controls.add(cols);
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder(name));
        panel.add(controls, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void resize(JTable table, int rows, int cols) {
        Object[][] old = new Object[table.getRowCount()][table.getColumnCount()];
        for (int r = 0; r < table.getRowCount(); r++) for (int c = 0; c < table.getColumnCount(); c++) old[r][c] = table.getValueAt(r, c);
        DefaultTableModel model = new DefaultTableModel(rows, cols);
        table.setModel(model);
        for (int r = 0; r < Math.min(rows, old.length); r++) for (int c = 0; c < Math.min(cols, old[r].length); c++) model.setValueAt(old[r][c], r, c);
        setColumnWidths(table);
    }

    private void calculate(char operation) {
        try {
            stopEditing();
            double[][] a = read(tableA, "Matrix A");
            double[][] b = read(tableB, "Matrix B");
            Matrix matrixA = new Matrix(a);
            Matrix matrixB = new Matrix(b);
            Matrix resultMatrix;
            switch (operation) {
                case '+':
                    resultMatrix = matrixA.add(matrixB);
                    break;
                case '-':
                    resultMatrix = matrixA.subtract(matrixB);
                    break;
                default:
                    resultMatrix = matrixA.multiply(matrixB);
                    break;
            }
            double[][] result = resultMatrix.toArray();
            showResult(result);
            status.setText("Calculation complete: " + result.length + " × " + result[0].length + " result matrix.");
        } catch (IllegalArgumentException ex) {
            status.setText("Error: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Calculate", JOptionPane.ERROR_MESSAGE);
        }
    }

    private double[][] read(JTable table, String name) {
        double[][] data = new double[table.getRowCount()][table.getColumnCount()];
        for (int r = 0; r < table.getRowCount(); r++) {
            for (int c = 0; c < table.getColumnCount(); c++) {
                Object value = table.getValueAt(r, c);
                String text = value == null ? "" : value.toString().trim();
                if (text.isEmpty()) throw new IllegalArgumentException(name + " has an empty cell at row " + (r + 1) + ", column " + (c + 1) + ".");
                try { data[r][c] = Double.parseDouble(text); }
                catch (NumberFormatException ex) { throw new IllegalArgumentException(name + " contains a non-number at row " + (r + 1) + ", column " + (c + 1) + "."); }
            }
        }
        return data;
    }

    private void showResult(double[][] result) {
        DecimalFormat format = new DecimalFormat("0.##########");
        DefaultTableModel model = new DefaultTableModel(result.length, result[0].length);
        for (int r = 0; r < result.length; r++) for (int c = 0; c < result[0].length; c++) model.setValueAt(format.format(result[r][c]), r, c);
        resultTable.setModel(model); setColumnWidths(resultTable);
    }

    private void setColumnWidths(JTable table) {
        for (int c = 0; c < table.getColumnCount(); c++) table.getColumnModel().getColumn(c).setPreferredWidth(80);
    }

    private void clearAll() {
        resize(tableA, (int) rowsA.getValue(), (int) colsA.getValue());
        resize(tableB, (int) rowsB.getValue(), (int) colsB.getValue());
        resultTable.setModel(new DefaultTableModel());
        status.setText("Cleared.");
    }

    private void copyResult() {
        if (resultTable.getRowCount() == 0 || resultTable.getColumnCount() == 0) { status.setText("Nothing to copy yet."); return; }
        StringBuilder out = new StringBuilder();
        for (int r = 0; r < resultTable.getRowCount(); r++) {
            for (int c = 0; c < resultTable.getColumnCount(); c++) {
                if (c > 0) out.append('\t');
                out.append(resultTable.getValueAt(r, c));
            }
            if (r + 1 < resultTable.getRowCount()) out.append('\n');
        }
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(out.toString()), null);
        status.setText("Result copied to clipboard.");
    }

    private void stopEditing() {
        if (tableA.isEditing()) tableA.getCellEditor().stopCellEditing();
        if (tableB.isEditing()) tableB.getCellEditor().stopCellEditing();
    }

    private void fillExample() {
        int[][] a = {{1,2},{3,4}}, b = {{5,6},{7,8}};
        for (int r=0;r<2;r++) for(int c=0;c<2;c++){ tableA.setValueAt(a[r][c],r,c); tableB.setValueAt(b[r][c],r,c); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
            new MatrixCalculatorApp().setVisible(true);
        });
    }
}
