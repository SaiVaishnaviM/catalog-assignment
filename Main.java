import com.google.gson.*;
import java.io.*;
import java.math.BigInteger;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        // Step 1: Read JSON from file
        JsonObject json = JsonParser.parseReader(new FileReader("input2.json")).getAsJsonObject();

        // Step 2: Extract n and k
        JsonObject keys = json.getAsJsonObject("keys");
        int n = keys.get("n").getAsInt();
        int k = keys.get("k").getAsInt();

        List<Integer> xList = new ArrayList<>();
        List<BigInteger> yList = new ArrayList<>();

        // Step 3: Extract first k pairs (x, y)
        int count = 0;
        for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
            if (entry.getKey().equals("keys")) continue;
            if (count == k) break;

            int x = Integer.parseInt(entry.getKey());
            JsonObject valueObj = entry.getValue().getAsJsonObject();
            int base = Integer.parseInt(valueObj.get("base").getAsString());
            String encodedValue = valueObj.get("value").getAsString();

            BigInteger y = new BigInteger(encodedValue, base); // Convert to decimal

            xList.add(x);
            yList.add(y);
            count++;
        }

        // Step 4: Solve polynomial (Lagrange interpolation or Gaussian Elimination)
        // We’ll use Lagrange Interpolation here
        BigInteger secret = lagrangeInterpolation(xList, yList, BigInteger.ZERO);
        System.out.println("Secret (f(0)) = " + secret);
    }

    // Lagrange interpolation to find f(0)
    static BigInteger lagrangeInterpolation(List<Integer> x, List<BigInteger> y, BigInteger atX) {
        BigInteger result = BigInteger.ZERO;
        int k = x.size();

        for (int i = 0; i < k; i++) {
            BigInteger term = y.get(i);
            for (int j = 0; j < k; j++) {
                if (i != j) {
                    BigInteger numerator = atX.subtract(BigInteger.valueOf(x.get(j)));
                    BigInteger denominator = BigInteger.valueOf(x.get(i) - x.get(j));
                    term = term.multiply(numerator).divide(denominator);
                }
            }
            result = result.add(term);
        }

        return result;
    }
}
