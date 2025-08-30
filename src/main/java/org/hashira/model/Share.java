package org.hashira.model;

import java.math.BigInteger;

/**
 * Represents a processed share with x and y coordinates as BigInteger values.
 */
public class Share {
    public final BigInteger x;
    public final BigInteger y;

    public Share(BigInteger x, BigInteger y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public String toString() {
        return "Share(" + x + ", " + y + ")";
    }
}