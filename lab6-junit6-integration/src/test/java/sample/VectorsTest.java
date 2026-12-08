package sample;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Vectors: характеристичні тести початкової поведінки")
class VectorsTest {

  @Nested
  class EqualTests {
     @Test
     void sameValuesAreEqual() {
        assertTrue(Vectors.equal(new int[]{1, 2, 3}, new int[]{1, 2, 3}));
     }

      @Test
      void differentElementIsNotEqual() {
         assertFalse(Vectors.equal(new int[]{1, 2}, new int[]{1, 3}));
      }

      @Test
      void differentLengthsAreNotEqual() {
         assertFalse(Vectors.equal(new int[]{1}, new int[]{1, 2}));
      }

      @Test
      void emptyVectorsAreEqual() {
         assertTrue(Vectors.equal(new int[]{}, new int[]{}));
      }

      @Test
      void firstNullCausesIllegalArgument() {
         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
               () -> Vectors.equal(null, new int[]{}));
         assertEquals("null argument", ex.getMessage());
      }

      // TODO: протестуйте null у другому аргументі та обидва null.
  }

  @Nested
  class ScalarTests {
     @Test
     void dotProductOfOrdinaryVectors() {
        assertEquals(32, Vectors.scalarMultiplication(
             new int[]{1, 2, 3}, new int[]{4, 5, 6}));
     }

      @Test
      void dotProductOfEmptyVectorsIsZero() {
         assertEquals(0, Vectors.scalarMultiplication(new int[]{}, new int[]{}));
      }

      @Test
      void differentLengthsCauseIllegalArgument() {
         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
               () -> Vectors.scalarMultiplication(new int[]{1}, new int[]{1, 2}));
         assertEquals("different tuple of the vectors (1, 2)", ex.getMessage());
      }

      @ParameterizedTest

        @ValueSource(ints = {-2, -1, 0, 1, 2})
        void multiplicationByZeroProducesZero(int value) {
           assertEquals(0, Vectors.scalarMultiplication(new int[]{value}, new int[]{0}));
        }

        @Test
        void overflowHasJavaIntWrappingSemantics() {
           assertEquals(-2, Vectors.scalarMultiplication(
                new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE}, new int[]{1, 1}));
        }

        // TODO: null у першому/другому аргументі; знакові числа, порядок членів.
    }

    @ParameterizedTest(name = "additional equality case {index}")
    @MethodSource("additionalVectorPairs")
    void additionalEqualityCases(int[] left, int[] right, boolean expected) {
        assertEquals(expected, Vectors.equal(left, right));
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> additionalVectorPairs() {
        return Stream.of(
            org.junit.jupiter.params.provider.Arguments.of(new int[]{7}, new int[]{7}, true),
            org.junit.jupiter.params.provider.Arguments.of(new int[]{1, 2}, new int[]{2, 1}, false),
            org.junit.jupiter.params.provider.Arguments.of(new int[]{}, new int[]{0}, false),
            org.junit.jupiter.params.provider.Arguments.of(
                new int[]{Integer.MIN_VALUE, Integer.MAX_VALUE},
                new int[]{Integer.MIN_VALUE, Integer.MAX_VALUE}, true));
    }

    @Test
    void equalityRejectsSecondNullAndBothNull() {
        assertAll(
            () -> assertEquals("null argument", assertThrows(IllegalArgumentException.class,
                    () -> Vectors.equal(new int[]{}, null)).getMessage()),
            () -> assertEquals("null argument", assertThrows(IllegalArgumentException.class,
                    () -> Vectors.equal(null, null)).getMessage()));
    }

    @Test
    void scalarProductRejectsNullBeforeCheckingLength() {
        assertAll(
            () -> assertEquals("null argument", assertThrows(IllegalArgumentException.class,
                    () -> Vectors.scalarMultiplication(null, new int[]{1})).getMessage()),
            () -> assertEquals("null argument", assertThrows(IllegalArgumentException.class,
                    () -> Vectors.scalarMultiplication(new int[]{}, null)).getMessage()),
            () -> assertEquals("null argument", assertThrows(IllegalArgumentException.class,
                    () -> Vectors.scalarMultiplication(null, null)).getMessage()));
    }

    @Test
    void signedScalarProductPreservesInputs() {
        int[] left = {-2, 3, 0};
        int[] right = {4, -5, 9};
        assertAll(
            () -> assertEquals(-23, Vectors.scalarMultiplication(left, right)),
            () -> assertArrayEquals(new int[]{-2, 3, 0}, left),
            () -> assertArrayEquals(new int[]{4, -5, 9}, right));
    }

    @Test
    void multiplicationItselfWrapsOnIntOverflow() {
        assertEquals(-2, Vectors.scalarMultiplication(new int[]{Integer.MAX_VALUE}, new int[]{2}));
    }

    @Test
    void reverseLengthMismatchPreservesMessage() {
        assertEquals("different tuple of the vectors (2, 0)",
                assertThrows(IllegalArgumentException.class,
                    () -> Vectors.scalarMultiplication(new int[]{1, 2}, new int[]{})).getMessage());
    }
}
