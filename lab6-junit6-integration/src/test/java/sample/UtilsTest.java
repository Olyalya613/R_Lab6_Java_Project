package sample;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Utils: характеристичні тести початкової поведінки")
class UtilsTest {

    @Test
    void concatWordsWithoutArgumentsIsEmpty() {
       assertEquals("", Utils.concatWords());
    }

    @Test
    void concatWordsPreservesOrderAndWhitespace() {
       assertEquals("Hello, world!", Utils.concatWords("Hello", ", ", "world!"));
    }

    @Test
    void concatWordsNullElementBecomesLiteralNull() {
       assertEquals("null", Utils.concatWords((String) null));
    }

    @Test
    void nullVarargsArrayThrowsNullPointerException() {
       assertThrows(NullPointerException.class,
             () -> Utils.concatWords((String[]) null));
    }

    @ParameterizedTest(name = "{0}! = {1}")
    @CsvSource({"1, 1", "2, 2", "3, 6", "5, 120", "10, 3628800"})
    void factorialOfValidNumber(int n, String expected) {
       assertEquals(expected, Utils.computeFactorial(n));
    }

    @ParameterizedTest
    @ValueSource(ints = {-5, -1, 0})
    void factorialOfNonPositiveNumberThrows(int n) {
       IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
             () -> Utils.computeFactorial(n));
       assertTrue(ex.getMessage().contains(Integer.toString(n)));
    }

    @Test
    void nfcNormalizationJoinsCombiningAcuteAccent() {
       assertEquals("é", Utils.normalizeWord("e\u0301"));
    }

    @Test
    void alreadyNormalizedWordIsUnchanged() {
       assertEquals("été", Utils.normalizeWord("été"));
    }

    @Test
    void normalizeNullReturnsNull() {

        assertNull(Utils.normalizeWord(null));
    }

    // TODO: тести для порожнього рядка, незмінності вводу, Unicode та 20!.

    @Test
    void factorialTwentyHasExactBigIntegerResult() {
        assertEquals("2432902008176640000", Utils.computeFactorial(20));
    }

    @Test
    void factorialHundredHasKnownLengthAndTrailingZeros() {
        String result = Utils.computeFactorial(100);
        assertAll(
            () -> assertEquals(158, result.length()),
            () -> assertTrue(result.endsWith("0".repeat(24))),
            () -> assertNotEquals('0', result.charAt(result.length() - 25)));
    }

    @ParameterizedTest
    @ValueSource(ints = {Integer.MIN_VALUE, -1, 0})
    void invalidFactorialKeepsExactExceptionMessage(int number) {
        assertEquals("zero or negative parameter (" + number + ")",
                assertThrows(IllegalArgumentException.class,
                    () -> Utils.computeFactorial(number)).getMessage());
    }

    @Test
    void concatSingleWordAndMixedNullsPreserveInput() {
        String[] words = {"A", null, "", " B"};
        assertAll(
            () -> assertEquals("one", Utils.concatWords("one")),
            () -> assertEquals("Anull B", Utils.concatWords(words)),
            () -> assertArrayEquals(new String[]{"A", null, "", " B"}, words));
    }

    @Test
    void normalizationPreservesEmptyAsciiAndEmoji() {
        assertAll(
            () -> assertEquals("", Utils.normalizeWord("")),
            () -> assertEquals("Hello", Utils.normalizeWord("Hello")),
            () -> assertEquals("😀", Utils.normalizeWord("😀")));
    }

    @Test
    void normalizationComposesUkrainianYiAndIsIdempotent() {
        String decomposed = "ї";
        String normalized = Utils.normalizeWord(decomposed);
        assertAll(
            () -> assertEquals("ї", normalized),
            () -> assertEquals(normalized, Utils.normalizeWord(normalized)),
            () -> assertEquals("ї", decomposed));
    }
}
