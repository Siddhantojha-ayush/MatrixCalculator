
import javax.swing.*;
import java.awt.*;

public class MatrixCalculator extends JFrame {

    // Theme Colors
    private final Color BG = new Color(15, 23, 42);
    private final Color CARD = new Color(30, 41, 59);
    private final Color BTN = new Color(56, 189, 248);
    private final Color BTN_HOVER = new Color(14, 165, 233);
    private final Color TXT = new Color(229, 231, 235);
    private final Color ACCENT = new Color(34, 197, 94);

    private JTextArea entryA, entryB, resultBox;

    public MatrixCalculator() {

        setTitle("Matrix Calculator v2026");
        setSize(600, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        // Title
        JLabel title = new JLabel("Matrix Calculator", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(BTN);
        title.setBorder(BorderFactory.createEmptyBorder(15, 0, 10, 0));
        add(title, BorderLayout.NORTH);

        // Input Panel
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(CARD);
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        entryA = createTextArea(6);
        entryB = createTextArea(6);
        resultBox = createTextArea(8);
        resultBox.setForeground(ACCENT);
        resultBox.setEditable(false);

        addSection(mainPanel,
                "Matrix A (rows separated by new line, values by space)",
                entryA);

        addSection(mainPanel,
                "Matrix B (rows separated by new line, values by space)",
                entryB);

        addSection(mainPanel, "Result", resultBox);

        add(mainPanel, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(new GridLayout(3, 2, 10, 8));
        buttonPanel.setBackground(BG);
        buttonPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        );

        addButton(buttonPanel, "A + B", this::add);
        addButton(buttonPanel, "A × B", this::multiply);
        addButton(buttonPanel, "Transpose A", this::transpose);
        addButton(buttonPanel, "Determinant A", this::determinant);
        addButton(buttonPanel, "Inverse A", this::inverse);

        add(buttonPanel, BorderLayout.SOUTH);

        // Footer
        JLabel footer = new JLabel(
                "© Shivjot Choudhary | v2026",
                SwingConstants.CENTER
        );
        footer.setForeground(new Color(148, 163, 184));
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        add(footer, BorderLayout.PAGE_END);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    // Create Text Area
    private JTextArea createTextArea(int rows) {
        JTextArea area = new JTextArea(rows, 30);
        area.setBackground(BG);
        area.setForeground(TXT);
        area.setCaretColor(Color.WHITE);
        area.setFont(new Font("Consolas", Font.PLAIN, 14));
        area.setLineWrap(true);
        return area;
    }

    // Add Section
    private void addSection(JPanel panel, String label,
                            JTextArea area) {

        JLabel lbl = new JLabel(label);
        lbl.setForeground(TXT);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        panel.add(lbl);
        panel.add(Box.createVerticalStrut(5));
        panel.add(new JScrollPane(area));
        panel.add(Box.createVerticalStrut(10));
    }

    // Create Buttons
    private void addButton(JPanel panel, String text, Runnable action) {

        JButton button = new JButton(text);
        button.setBackground(BTN);
        button.setForeground(Color.BLACK);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(BTN_HOVER);
            }

            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(BTN);
            }
        });

        button.addActionListener(e -> action.run());

        panel.add(button);
    }

    // Matrix Parser
    private double[][] getMatrix(JTextArea area) {

        try {
            String input = area.getText().trim();

            if (input.isEmpty()) {
                throw new IllegalArgumentException();
            }

            String[] lines = input.split("\\R");
            int rows = lines.length;

            String[][] values = new String[rows][];
            int cols = -1;

            for (int i = 0; i < rows; i++) {
                values[i] = lines[i].trim().split("\\s+");

                if (cols == -1) {
                    cols = values[i].length;
                }

                if (values[i].length != cols) {
                    throw new IllegalArgumentException();
                }
            }

            double[][] matrix = new double[rows][cols];

            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    matrix[i][j] = Double.parseDouble(values[i][j]);
                }
            }

            return matrix;

        } catch (Exception e) {
            throw new IllegalArgumentException(
                    "Invalid matrix format. Check your input."
            );
        }
    }

    // Display Result
    private void display(double[][] matrix) {

        StringBuilder sb = new StringBuilder();

        for (double[] row : matrix) {
            for (double value : row) {
                sb.append(String.format("%10.3f", value));
            }
            sb.append("\n");
        }

        resultBox.setText(sb.toString());
    }

    private void display(double value) {
        resultBox.setText(String.format("%.6f", value));
    }

    // Matrix Addition
    private void add() {
        try {
            double[][] A = getMatrix(entryA);
            double[][] B = getMatrix(entryB);

            if (A.length != B.length ||
                A[0].length != B[0].length) {
                throw new IllegalArgumentException(
                        "Matrices must have the same dimensions."
                );
            }

            double[][] C = new double[A.length][A[0].length];

            for (int i = 0; i < A.length; i++) {
                for (int j = 0; j < A[0].length; j++) {
                    C[i][j] = A[i][j] + B[i][j];
                }
            }

            display(C);

        } catch (Exception e) {
            showError(e);
        }
    }

    // Matrix Multiplication
    private void multiply() {
        try {
            double[][] A = getMatrix(entryA);
            double[][] B = getMatrix(entryB);

            if (A[0].length != B.length) {
                throw new IllegalArgumentException(
                        "Columns of A must equal rows of B."
                );
            }

            double[][] C = new double[A.length][B[0].length];

            for (int i = 0; i < A.length; i++) {
                for (int j = 0; j < B[0].length; j++) {
                    for (int k = 0; k < B.length; k++) {
                        C[i][j] += A[i][k] * B[k][j];
                    }
                }
            }

            display(C);

        } catch (Exception e) {
            showError(e);
        }
    }

    // Transpose
    private void transpose() {
        try {
            double[][] A = getMatrix(entryA);
            double[][] T = new double[A[0].length][A.length];

            for (int i = 0; i < A.length; i++) {
                for (int j = 0; j < A[0].length; j++) {
                    T[j][i] = A[i][j];
                }
            }

            display(T);

        } catch (Exception e) {
            showError(e);
        }
    }

    // Determinant
    private void determinant() {
        try {
            double[][] A = getMatrix(entryA);

            if (A.length != A[0].length) {
                throw new IllegalArgumentException(
                        "Determinant requires a square matrix."
                );
            }

            display(det(A));

        } catch (Exception e) {
            showError(e);
        }
    }

    private double det(double[][] A) {

        int n = A.length;

        if (n == 1) return A[0][0];

        if (n == 2) {
            return A[0][0] * A[1][1]
                 - A[0][1] * A[1][0];
        }

        double result = 0;

        for (int j = 0; j < n; j++) {
            double[][] minor = new double[n - 1][n - 1];

            for (int r = 1; r < n; r++) {
                int colIndex = 0;

                for (int c = 0; c < n; c++) {
                    if (c == j) continue;

                    minor[r - 1][colIndex++] = A[r][c];
                }
            }

            result += Math.pow(-1, j) * A[0][j] * det(minor);
        }

        return result;
    }

    // Inverse
    private void inverse() {
        try {
            double[][] A = getMatrix(entryA);

            if (A.length != A[0].length) {
                throw new IllegalArgumentException(
                        "Inverse requires a square matrix."
                );
            }

            int n = A.length;
            double determinant = det(A);

            if (Math.abs(determinant) < 1e-10) {
                throw new IllegalArgumentException(
                        "Matrix is singular. Inverse does not exist."
                );
            }

            double[][] augmented = new double[n][2 * n];

            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    augmented[i][j] = A[i][j];
                }
                augmented[i][i + n] = 1;
            }

            // Gauss-Jordan Elimination
            for (int i = 0; i < n; i++) {

                int pivot = i;

                for (int r = i + 1; r < n; r++) {
                    if (Math.abs(augmented[r][i]) >
                        Math.abs(augmented[pivot][i])) {
                        pivot = r;
                    }
                }

                double[] temp = augmented[i];
                augmented[i] = augmented[pivot];
                augmented[pivot] = temp;

                double divisor = augmented[i][i];

                if (Math.abs(divisor) < 1e-10) {
                    throw new IllegalArgumentException(
                            "Inverse does not exist."
                    );
                }

                for (int j = 0; j < 2 * n; j++) {
                    augmented[i][j] /= divisor;
                }

                for (int r = 0; r < n; r++) {
                    if (r != i) {
                        double factor = augmented[r][i];

                        for (int j = 0; j < 2 * n; j++) {
                            augmented[r][j] -=
                                    factor * augmented[i][j];
                        }
                    }
                }
            }

            double[][] inverse = new double[n][n];

            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    inverse[i][j] = augmented[i][j + n];
                }
            }

            display(inverse);

        } catch (Exception e) {
            showError(e);
        }
    }

    // Error Handler
    private void showError(Exception e) {
        JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // Main Method
    public static void main(String[] args) {
        SwingUtilities.invokeLater(MatrixCalculator::new);
    }
}
