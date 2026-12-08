package sample;

import java.text.Normalizer;
import java.math.BigInteger;

/**
 *
 * @author nb
 */
public class Utils {

    private Utils() { }


    public static String concatWords(String... words) {
      StringBuilder result = new StringBuilder();
      for (String word : words) {
          result.append(word);
      }
      return result.toString();
    }

    public static String computeFactorial(int number)
                                  throws IllegalArgumentException {
      requirePositive(number);

        BigInteger factorial = BigInteger.ONE;
        for (int i = 2; i <= number; i++) {
           factorial = factorial.multiply(BigInteger.valueOf(i));
        }
        return factorial.toString();
    }

    public static String normalizeWord(String word) {
        if (word == null) {
            return null;
        }
        return Normalizer.normalize(word, Normalizer.Form.NFC);
    }

    private static void requirePositive(int number) {
        if (number < 1) {
            throw new IllegalArgumentException("zero or negative parameter (" + number + ')');
        }
    }
}
