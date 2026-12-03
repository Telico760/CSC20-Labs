package matrix;

public final class MatrixOperations {
    private MatrixOperations() {}

    public static double[][] add(double[][] a, double[][] b) {
        validateRectangular(a, "Matrix A");
        validateRectangular(b, "Matrix B");
        if (a.length != b.length || a[0].length != b[0].length) {
            throw new IllegalArgumentException("Addition requires matrices with the same dimensions.");
        }
        double[][] result = new double[a.length][a[0].length];
        for (int i = 0; i < a.length; i++) {
            for (int j = 0; j < a[0].length; j++) result[i][j] = a[i][j] + b[i][j];
        }
        return result;
    }

    public static double[][] subtract(double[][] a, double[][] b) {
        validateRectangular(a, "Matrix A");
        validateRectangular(b, "Matrix B");
        if (a.length != b.length || a[0].length != b[0].length) {
            throw new IllegalArgumentException("Subtraction requires matrices with the same dimensions.");
        }
        double[][] result = new double[a.length][a[0].length];
        for (int i = 0; i < a.length; i++) {
            for (int j = 0; j < a[0].length; j++) result[i][j] = a[i][j] - b[i][j];
        }
        return result;
    }

    public static double[][] multiply(double[][] a, double[][] b) {
        validateRectangular(a, "Matrix A");
        validateRectangular(b, "Matrix B");
        if (a[0].length != b.length) {
            throw new IllegalArgumentException("Multiplication requires columns of A to equal rows of B.");
        }
        double[][] result = new double[a.length][b[0].length];
        for (int i = 0; i < a.length; i++) {
            for (int j = 0; j < b[0].length; j++) {
                for (int k = 0; k < a[0].length; k++) result[i][j] += a[i][k] * b[k][j];
            }
        }
        return result;
    }

    private static void validateRectangular(double[][] matrix, String name) {
        if (matrix == null || matrix.length == 0 || matrix[0] == null || matrix[0].length == 0) {
            throw new IllegalArgumentException(name + " cannot be empty.");
        }
        int columns = matrix[0].length;
        for (double[] row : matrix) {
            if (row == null || row.length != columns) throw new IllegalArgumentException(name + " must be rectangular.");
        }
    }
}
