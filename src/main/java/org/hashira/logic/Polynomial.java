package org.hashira.logic;

import java.math.BigInteger;
import java.util.Arrays;

/**
 * Represents a polynomial with BigInteger coefficients for finite field arithmetic.
 */
public class Polynomial {
    private final BigInteger[] coefficients; // coefficients[i] is the coefficient of x^i
    private final BigInteger prime;

    public Polynomial(BigInteger[] coefficients, BigInteger prime) {
        if (coefficients == null || prime == null) {
            throw new IllegalArgumentException("coefficients and prime must not be null");
        }
        // defensive copy
        this.coefficients = Arrays.copyOf(coefficients, coefficients.length);
        this.prime = prime;
    }

    /**
     * Evaluates the polynomial at a given x using Horner's method for efficiency.
     * All calculations are done modulo the prime.
     */
    public BigInteger evaluate(BigInteger x) {
        BigInteger result = BigInteger.ZERO;
        for (int i = coefficients.length - 1; i >= 0; i--) {
            result = result.multiply(x).add(coefficients[i]).mod(prime);
        }
        return result;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Polynomial that = (Polynomial) o;
        return Arrays.equals(coefficients, that.coefficients) &&
                prime.equals(that.prime);
    }

    @Override
    public int hashCode() {
        int result = Arrays.hashCode(coefficients);
        result = 31 * result + prime.hashCode();
        return result;
    }
}
