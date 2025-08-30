package org.hashira.logic;

import org.hashira.model.Share;
import java.math.BigInteger;
import java.util.List;

/**
 * Handles the mathematical reconstruction of the polynomial using Lagrange Interpolation.
 */
public class LagrangeInterpolator {

    private final List<Share> shares;
    private final BigInteger prime;
    private final int k;

    public LagrangeInterpolator(List<Share> shares, BigInteger prime) {
        if (shares == null || shares.isEmpty() || prime == null) {
            throw new IllegalArgumentException("shares must not be null/empty and prime must not be null");
        }
        this.shares = shares;
        this.prime = prime;
        this.k = shares.size();
    }

    /**
     * Reconstructs the full polynomial from the given shares.
     * @return A Polynomial object representing the reconstructed polynomial.
     */
    public Polynomial reconstructPolynomial() {
        // start with zero polynomial
        Polynomial totalPolynomial = new Polynomial(new BigInteger[]{BigInteger.ZERO}, prime);

        for (int i = 0; i < k; i++) {
            Share currentShare = shares.get(i);
            Polynomial basisPolynomial = calculateBasisPolynomial(i); // L_i(x)
            // Multiply the basis polynomial by the y value of the share
            Polynomial term = multiplyPolynomialByScalar(basisPolynomial, currentShare.y);
            totalPolynomial = addPolynomials(totalPolynomial, term);
        }
        return totalPolynomial;
    }

    /**
     * Calculates the i-th Lagrange basis polynomial L_i(x).
     */
    private Polynomial calculateBasisPolynomial(int i) {
        BigInteger xi = shares.get(i).x;
        Polynomial numeratorPoly = new Polynomial(new BigInteger[]{BigInteger.ONE}, prime); // 1
        BigInteger denominator = BigInteger.ONE;

        for (int j = 0; j < k; j++) {
            if (i == j) continue;
            BigInteger xj = shares.get(j).x;

            // (x - xj) represented as [ -xj (constant), 1 (x coeff) ]
            BigInteger constCoeff = xj.negate().mod(prime);
            Polynomial factor = new Polynomial(new BigInteger[]{constCoeff, BigInteger.ONE}, prime);
            numeratorPoly = multiplyPolynomials(numeratorPoly, factor);

            // accumulate denominator (xi - xj)
            denominator = denominator.multiply(xi.subtract(xj)).mod(prime);
        }

        denominator = denominator.mod(prime);
        if (denominator.equals(BigInteger.ZERO)) {
            throw new ArithmeticException("Denominator zero mod prime; shares may be invalid or duplicate x values.");
        }
        BigInteger invDenominator = denominator.modInverse(prime);
        // Multiply numerator polynomial by invDenominator to scale it
        return multiplyPolynomialByScalar(numeratorPoly, invDenominator);
    }

    // Helper methods for polynomial arithmetic

    private Polynomial addPolynomials(Polynomial p1, Polynomial p2) {
        BigInteger[] c1 = getCoefficients(p1);
        BigInteger[] c2 = getCoefficients(p2);
        int newDegree = Math.max(c1.length, c2.length);
        BigInteger[] resultCoeffs = new BigInteger[newDegree];

        for (int i = 0; i < newDegree; i++) {
            BigInteger term1 = (i < c1.length) ? c1[i] : BigInteger.ZERO;
            BigInteger term2 = (i < c2.length) ? c2[i] : BigInteger.ZERO;
            resultCoeffs[i] = term1.add(term2).mod(prime);
        }
        return new Polynomial(resultCoeffs, prime);
    }

    private Polynomial multiplyPolynomials(Polynomial p1, Polynomial p2) {
        BigInteger[] c1 = getCoefficients(p1);
        BigInteger[] c2 = getCoefficients(p2);
        BigInteger[] resultCoeffs = new BigInteger[c1.length + c2.length - 1];
        for (int i = 0; i < resultCoeffs.length; i++) {
            resultCoeffs[i] = BigInteger.ZERO;
        }

        for (int i = 0; i < c1.length; i++) {
            for (int j = 0; j < c2.length; j++) {
                BigInteger prod = c1[i].multiply(c2[j]).mod(prime);
                resultCoeffs[i + j] = resultCoeffs[i + j].add(prod).mod(prime);
            }
        }
        return new Polynomial(resultCoeffs, prime);
    }

    private Polynomial multiplyPolynomialByScalar(Polynomial p, BigInteger scalar) {
        BigInteger[] oldCoeffs = getCoefficients(p);
        BigInteger s = scalar.mod(prime);
        BigInteger[] newCoeffs = new BigInteger[oldCoeffs.length];
        for (int i = 0; i < oldCoeffs.length; i++) {
            newCoeffs[i] = oldCoeffs[i].multiply(s).mod(prime);
        }
        return new Polynomial(newCoeffs, prime);
    }

    // A helper to get coefficients from the Polynomial class (using reflection)
    private BigInteger[] getCoefficients(Polynomial p) {
        try {
            java.lang.reflect.Field field = Polynomial.class.getDeclaredField("coefficients");
            field.setAccessible(true);
            return (BigInteger[]) field.get(p);
        } catch (Exception e) {
            throw new RuntimeException("Could not access coefficients field", e);
        }
    }
}
