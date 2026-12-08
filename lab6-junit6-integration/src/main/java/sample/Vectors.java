package sample;

import java.util.Arrays;

/**
 * Sample utility class for vector algebra.
 *
 * @author nb
 */
public final class Vectors {

    private Vectors() {}

    /**
     * Checks whether the given vectors are equal.
     */
    public static boolean equal(int[] a, int[] b) {
       requireNonNullVectors(a, b);

        return Arrays.equals(a, b);
    }

    /**
     * Scalar multiplication of given vectors.
     */
    public static int scalarMultiplication(int[] a, int[] b) {
       requireNonNullVectors(a, b);

        if (a.length != b.length) {
            throw new IllegalArgumentException(
                  "different tuple of the vectors ("
                  + a.length + ", " + b.length + ')');
        }

        int sum = 0;
        for (int i = 0; i < a.length; i++) {
           sum += a[i] * b[i];
        }
        return sum;
    }


    private static void requireNonNullVectors(int[] a, int[] b) {
        if (a == null || b == null) {
            throw new IllegalArgumentException("null argument");
        }
    }
}
