package matrix;

/** Run as a Java Application in Eclipse to test the matrix operations. */
public final class MatrixOperationsTest {
    private static int passed = 0;

    private static void assertMatrix(String name, double[][] expected, Matrix actual) {
        if (actual.rows() != expected.length || actual.columns() != expected[0].length)
            throw new AssertionError(name + ": wrong dimensions");
        for (int r = 0; r < expected.length; r++)
            for (int c = 0; c < expected[r].length; c++)
                if (Math.abs(expected[r][c] - actual.get(r, c)) > 1e-9)
                    throw new AssertionError(name + ": wrong value at (" + r + "," + c + ")");
        System.out.println("PASS: " + name);
        passed++;
    }

    private static void expectInvalid(String name, Runnable action) {
        try { action.run(); }
        catch (IllegalArgumentException expected) {
            System.out.println("PASS: " + name);
            passed++;
            return;
        }
        throw new AssertionError(name + ": expected IllegalArgumentException");
    }

    public static void main(String[] args) {
        Matrix a = new Matrix(new double[][] {{1, 2}, {3, 4}});
        Matrix b = new Matrix(new double[][] {{5, 6}, {7, 8}});
        assertMatrix("Addition", new double[][] {{6, 8}, {10, 12}}, a.add(b));
        assertMatrix("Subtraction", new double[][] {{-4, -4}, {-4, -4}}, a.subtract(b));
        assertMatrix("Multiplication", new double[][] {{19, 22}, {43, 50}}, a.multiply(b));
        assertMatrix("Rectangular multiplication", new double[][] {{22, 28}, {49, 64}},
                new Matrix(new double[][] {{1, 2, 3}, {4, 5, 6}})
                    .multiply(new Matrix(new double[][] {{1, 2}, {3, 4}, {5, 6}})));
        assertMatrix("Decimal addition", new double[][] {{1.75}},
                new Matrix(new double[][] {{1.5}}).add(new Matrix(new double[][] {{0.25}})));
        expectInvalid("Addition dimension mismatch", () ->
                a.add(new Matrix(new double[][] {{1, 2, 3}})));
        expectInvalid("Multiplication dimension mismatch", () ->
                a.multiply(new Matrix(new double[][] {{1, 2, 3}})));
        expectInvalid("Ragged matrix rejected", () ->
                new Matrix(new double[][] {{1, 2}, {3}}));
        double[][] copy = a.toArray();
        copy[0][0] = 999;
        assertMatrix("Defensive copy", new double[][] {{1, 2}, {3, 4}}, a);
        System.out.println("All " + passed + " tests passed.");
    }
}
