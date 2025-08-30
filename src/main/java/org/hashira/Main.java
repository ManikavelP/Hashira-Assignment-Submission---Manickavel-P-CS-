package org.hashira;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import org.hashira.logic.CombinationGenerator;
import org.hashira.logic.LagrangeInterpolator;
import org.hashira.logic.Polynomial;
import org.hashira.model.Keys;
import org.hashira.model.Share;
import org.hashira.model.ShareData;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.math.BigInteger;
import java.util.*;
import java.io.*;

public class Main {

    // A large 256-bit prime number for the finite field arithmetic.
    private static final BigInteger PRIME_MODULUS = new BigInteger("FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFEFFFFFC2F", 16);

    public static void main(String args) {
        if (args.isEmpty()) {
            System.err.println("Usage: java com.hashira.Main <filename>");
            System.err.println("Example: java com.hashira.Main testcase1.json");
            return;
        }

        String filename = args;
        try {
            // Load the JSON file from the resources folder
            InputStream inputStream = Main.class.getClassLoader().getResourceAsStream(filename);
            if (inputStream == null) {
                throw new FileNotFoundException("File not found in resources: " + filename);
            }
            Reader reader = new InputStreamReader(inputStream);

            // --- 1. PARSE AND PROCESS INPUT ---
            Gson gson = new Gson();
            JsonObject rootObject = JsonParser.parseReader(reader).getAsJsonObject();

            Keys keys = gson.fromJson(rootObject.get("keys"), Keys.class);
            Type shareMapType = new TypeToken<Map<String, ShareData>>() {}.getType();

            // Manually remove the 'keys' element to parse the rest as shares
            rootObject.remove("keys");
            Map<String, ShareData> rawShares = gson.fromJson(rootObject, shareMapType);

            List<Share> processedShares = new ArrayList<>();
            for (Map.Entry<String, ShareData> entry : rawShares.entrySet()) {
                BigInteger x = new BigInteger(entry.getKey());
                BigInteger y = new BigInteger(entry.getValue().value, Integer.parseInt(entry.getValue().base));
                processedShares.add(new Share(x, y));
            }

            System.out.println("Successfully parsed " + keys.n + " shares from " + filename);
            System.out.println("Threshold (k) is " + keys.k);
            System.out.println("----------------------------------------");

            // --- 2. ALGORITHMIC CORE: COMBINATORIAL VALIDATION ---
            List<List<Integer>> combinations = CombinationGenerator.getCombinations(keys.n, keys.k);
            Map<Polynomial, Integer> polynomialCounts = new HashMap<>();

            System.out.println("Generating and testing " + combinations.size() + " combinations of " + keys.k + " shares...");

            for (List<Integer> comboIndices : combinations) {
                List<Share> comboShares = new ArrayList<>();
                for (int index : comboIndices) {
                    comboShares.add(processedShares.get(index));
                }

                LagrangeInterpolator interpolator = new LagrangeInterpolator(comboShares, PRIME_MODULUS);
                Polynomial candidatePolynomial = interpolator.reconstructPolynomial();

                polynomialCounts.put(candidatePolynomial, polynomialCounts.getOrDefault(candidatePolynomial, 0) + 1);
            }

            // --- 3. IDENTIFY THE TRUE POLYNOMIAL ---
            Polynomial truePolynomial = null;
            int maxCount = 0;
            for (Map.Entry<Polynomial, Integer> entry : polynomialCounts.entrySet()) {
                if (entry.getValue() > maxCount) {
                    maxCount = entry.getValue();
                    truePolynomial = entry.getKey();
                }
            }

            if (truePolynomial == null) {
                System.out.println("Could not determine a consensus polynomial. There may be too many errors.");
                return;
            }

            System.out.println("Found a consensus polynomial supported by " + maxCount + " combinations.");

            // --- 4. FIND AND REPORT CORRUPTED SHARES ---
            List<String> corruptedShareKeys = new ArrayList<>();
            for (Share share : processedShares) {
                BigInteger evaluatedY = truePolynomial.evaluate(share.x);
                if (!evaluatedY.equals(share.y)) {
                    corruptedShareKeys.add(share.x.toString());
                }
            }

            System.out.println("----------------------------------------");
            if (corruptedShareKeys.isEmpty()) {
                System.out.println("✅ RESULT: No corrupted shares found. All shares are consistent.");
            } else {
                System.out.println("❌ RESULT: Found corrupted share(s) with the following key(s): " + String.join(", ", corruptedShareKeys));
            }

        } catch (FileNotFoundException e) {
            System.err.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("An unexpected error occurred:");
            e.printStackTrace();
        }
    }
}