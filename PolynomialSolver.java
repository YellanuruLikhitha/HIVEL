import java.math.BigInteger;
import java.nio.file.*;
import java.io.IOException;
import java.util.*;

public class PolynomialSolver {

    public static void main(String[] args) {
        try {
            // Read JSON file from same folder
            String jsonInput = Files.readString(Paths.get("input.json"));

            // Very basic parsing tailored to this specific format
            jsonInput = jsonInput.replaceAll("\\s+", ""); // remove whitespace

            int n = extractInt(jsonInput, "\"n\":");
            int k = extractInt(jsonInput, "\"k\":");

            Map<Integer, Integer> baseMap = new HashMap<>();
            Map<Integer, String> valueMap = new HashMap<>();

            // Extract entries "1", "2", ..., up to n (if present)
            for (int i = 1; i <= n; i++) {
                String keyStr = "\"" + i + "\":{";
                int idx = jsonInput.indexOf(keyStr);
                if (idx == -1) {
                    continue; // in your example, "4" and "5" are missing, "6" exists
                }
                int start = idx + keyStr.length();
                int end = jsonInput.indexOf("}", start);
                if (end == -1) {
                    throw new RuntimeException("Malformed JSON block for index " + i);
                }
                String block = jsonInput.substring(start, end);

                // Extract base: "base":"10"
                String baseKey = "\"base\":\"";
                int bIdx = block.indexOf(baseKey);
                if (bIdx == -1) {
                    throw new RuntimeException("Missing base for index " + i);
                }
                int bStart = bIdx + baseKey.length();
                int bEnd = block.indexOf("\"", bStart);
                int base = Integer.parseInt(block.substring(bStart, bEnd));

                // Extract value: "value":"4"
                String valueKey = "\"value\":\"";
                int vIdx = block.indexOf(valueKey);
                if (vIdx == -1) {
                    throw new RuntimeException("Missing value for index " + i);
                }
                int vStart = vIdx + valueKey.length();
                int vEnd = block.indexOf("\"", vStart);
                String value = block.substring(vStart, vEnd);

                baseMap.put(i, base);
                valueMap.put(i, value);
            }

            // We use first k points: indices 1..k
            int degree = k - 1; // quadratic when k=3
            BigInteger[] x = new BigInteger[k];
            BigInteger[] y = new BigInteger[k];

            for (int i = 1; i <= k; i++) {
                if (!baseMap.containsKey(i) || !valueMap.containsKey(i)) {
                    throw new RuntimeException("Missing data for index " + i);
                }
                int base = baseMap.get(i);
                String val = valueMap.get(i);

                x[i - 1] = BigInteger.valueOf(i);          // x = index
                y[i - 1] = new BigInteger(val, base);      // y = value in that base
            }

            BigInteger[] coeff = lagrangeInterpolation(x, y, degree);

            System.out.println("Polynomial coefficients (a0 + a1*x + a2*x^2 + ...):");
            for (int i = 0; i < coeff.length; i++) {
                System.out.println("a[" + i + "] = " + coeff[i]);
            }

        } catch (IOException e) {
            System.err.println("Error reading input.json: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Helper to extract an integer right after some key like "n": or "k":
    private static int extractInt(String s, String key) {
        int idx = s.indexOf(key);
        if (idx == -1) {
            throw new RuntimeException("Key not found: " + key);
        }
        int start = idx + key.length();
        int end = start;
        while (end < s.length() && Character.isDigit(s.charAt(end))) {
            end++;
        }
        return Integer.parseInt(s.substring(start, end));
    }

    // Lagrange interpolation: returns coefficients a[0..degree]
    // such that P(xi) = yi for all i, with degree = k-1
    private static BigInteger[] lagrangeInterpolation(BigInteger[] x, BigInteger[] y, int degree) {
        BigInteger[] result = new BigInteger[degree + 1];
        Arrays.fill(result, BigInteger.ZERO);

        int k = x.length;

        for (int i = 0; i < k; i++) {
            // Build basis polynomial Li(x)
            BigInteger[] Li = new BigInteger[]{BigInteger.ONE}; // start with constant 1
            BigInteger denom = BigInteger.ONE;

            for (int j = 0; j < k; j++) {
                if (j == i) continue;

                // Multiply Li(x) by (x - xj)
                BigInteger[] factor = new BigInteger[]{
                        x[j].negate(),  // constant term (-xj)
                        BigInteger.ONE  // coefficient of x
                };
                Li = multiplyPoly(Li, factor);

                // denom *= (xi - xj)
                denom = denom.multiply(x[i].subtract(x[j]));
            }

            // scale Li(x) by yi / denom
            BigInteger scale = y[i].divide(denom); // division is exact in this puzzle
            for (int t = 0; t < Li.length; t++) {
                Li[t] = Li[t].multiply(scale);
            }

            // Add scaled Li(x) to result
            for (int t = 0; t < Li.length; t++) {
                result[t] = result[t].add(Li[t]);
            }
        }

        return result;
    }

    // Polynomial multiplication: (A * B)
    private static BigInteger[] multiplyPoly(BigInteger[] A, BigInteger[] B) {
        BigInteger[] R = new BigInteger[A.length + B.length - 1];
        Arrays.fill(R, BigInteger.ZERO);

        for (int i = 0; i < A.length; i++) {
            for (int j = 0; j < B.length; j++) {
                R[i + j] = R[i + j].add(A[i].multiply(B[j]));
            }
        }
        return R;
    }
}
