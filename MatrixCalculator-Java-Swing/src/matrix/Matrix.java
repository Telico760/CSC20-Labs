package matrix;

/** An immutable-in-practice matrix value with instance operations. */
public final class Matrix {
    private final double[][] values;

    public Matrix(double[][] values) {
        if (values == null || values.length == 0 || values[0] == null || values[0].length == 0)
            throw new IllegalArgumentException("Matrix cannot be empty.");
        int columns = values[0].length;
        this.values = new double[values.length][columns];
        for (int r = 0; r < values.length; r++) {
            if (values[r] == null || values[r].length != columns)
                throw new IllegalArgumentException("Matrix must be rectangular.");
            for (int c = 0; c < columns; c++) {
                if (Double.isNaN(values[r][c]) || Double.isInfinite(values[r][c]))
                    throw new IllegalArgumentException("Matrix values must be finite numbers.");
                this.values[r][c] = values[r][c];
            }
        }
    }

    public int rows() { return values.length; }
    public int columns() { return values[0].length; }
    public double get(int row, int column) { return values[row][column]; }

    public double[][] toArray() {
        double[][] copy = new double[rows()][columns()];
        for (int r = 0; r < rows(); r++)
            System.arraycopy(values[r], 0, copy[r], 0, columns());
        return copy;
    }

    public Matrix add(Matrix other) {
        return new Matrix(MatrixOperations.add(values, other.values));
    }

    public Matrix subtract(Matrix other) {
        return new Matrix(MatrixOperations.subtract(values, other.values));
    }

    public Matrix multiply(Matrix other) {
        return new Matrix(MatrixOperations.multiply(values, other.values));
    }
}
