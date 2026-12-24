package org.kelseymountain.clacky;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigInteger;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests of class Rational, grouped by the feature being tested.
 */
@DisplayName("Rational")
class RationalTest {

    /**
     * Checks the numerator and denominator separately. This verifies the internal form of the
     * result (reduced, with the sign on the numerator) without relying on Rational.equals().
     */
    private static void assertRational(long numerator, long denominator, Rational actual) {
        assertEquals(BigInteger.valueOf(numerator), actual.getNumerator(), "numerator");
        assertEquals(BigInteger.valueOf(denominator), actual.getDenominator(), "denominator");
    }


    @Nested
    @DisplayName("construction")
    class Construction {

        @Test
        void constantsHaveExpectedValues() {
            assertRational(0, 1, Rational.ZERO);
            assertRational(1, 1, Rational.ONE);
        }

        @Test
        void longsAreReduced() {
            assertRational(3, 4, new Rational(3, 4));
            assertRational(3, 4, new Rational(6, 8));
        }

        @Test
        void signIsCarriedOnNumerator() {
            assertRational(-1, 2, new Rational(-1, 2));
            assertRational(-1, 2, new Rational(1, -2));
            assertRational(1, 2, new Rational(-1, -2));
        }

        @Test
        void zeroIsReducedToZeroOverOne() {
            assertRational(0, 1, new Rational(0, 5));
            assertRational(0, 1, new Rational(0, -5));
        }

        @Test
        void bigIntegersBeyondLongRangeAreReduced() {
            BigInteger big = BigInteger.TEN.pow(30);
            Rational r = new Rational(big.multiply(BigInteger.TWO), big.multiply(BigInteger.valueOf(-3)));
            assertRational(-2, 3, r);
        }

        @Test
        void zeroDenominatorIsRejected() {
            assertThrows(ArithmeticException.class, () -> new Rational(1, 0));
            assertThrows(ArithmeticException.class,
                    () -> new Rational(BigInteger.ONE, BigInteger.ZERO));
            assertThrows(ArithmeticException.class, () -> new Rational("1/0"));
        }
    }


    @Nested
    @DisplayName("construction from a string")
    class StringConstruction {

        @Test
        void fractionIsParsedAndReduced() {
            assertRational(3, 4, new Rational("6/8"));
            assertRational(-3, 4, new Rational("3/-4"));
        }

        @Test
        void integerHasDenominatorOne() {
            assertRational(42, 1, new Rational("42"));
            assertRational(-42, 1, new Rational("-42"));
        }

        @Test
        void surroundingWhitespaceIsIgnored() {
            assertRational(3, 4, new Rational("  3 / 4  "));
            assertRational(42, 1, new Rational(" 42 "));
        }

        @Test
        void malformedTextIsRejected() {
            assertThrows(NumberFormatException.class, () -> new Rational(""));
            assertThrows(NumberFormatException.class, () -> new Rational("abc"));
            assertThrows(NumberFormatException.class, () -> new Rational("1/"));
            assertThrows(NumberFormatException.class, () -> new Rational("1/2/3"));
        }
    }


    @Nested
    @DisplayName("arithmetic")
    class Arithmetic {

        @Test
        void add() {
            assertRational(5, 6, new Rational(1, 2).add(new Rational(1, 3)));
            assertRational(1, 2, new Rational(1, 6).add(new Rational(1, 3)));
            assertRational(0, 1, new Rational(1, 2).add(new Rational(-1, 2)));
        }

        @Test
        void subtract() {
            assertRational(1, 6, new Rational(1, 2).subtract(new Rational(1, 3)));
            assertRational(-1, 6, new Rational(1, 3).subtract(new Rational(1, 2)));
        }

        @Test
        void multiply() {
            assertRational(1, 2, new Rational(2, 3).multiply(new Rational(3, 4)));
            assertRational(-1, 6, new Rational(-1, 2).multiply(new Rational(1, 3)));
            assertRational(0, 1, new Rational(2, 3).multiply(Rational.ZERO));
        }

        @Test
        void divide() {
            assertRational(2, 3, new Rational(1, 2).divide(new Rational(3, 4)));
            assertRational(-3, 2, new Rational(1, 2).divide(new Rational(-1, 3)));
        }

        @Test
        void divideByZeroIsRejected() {
            assertThrows(ArithmeticException.class, () -> Rational.ONE.divide(Rational.ZERO));
        }

        @Test
        void operandsAreNotModified() {
            Rational a = new Rational(1, 2);
            Rational b = new Rational(1, 3);
            a.add(b);
            a.subtract(b);
            a.multiply(b);
            a.divide(b);
            assertRational(1, 2, a);
            assertRational(1, 3, b);
        }
    }


    @Nested
    @DisplayName("comparison")
    class Comparison {

        @Test
        void equalValuesAreEqualWithEqualHashCodes() {
            Rational a = new Rational(1, 2);
            Rational b = new Rational(-2, -4);
            assertEquals(a, b);
            assertEquals(a.hashCode(), b.hashCode());
        }

        @Test
        void differentValuesAreNotEqual() {
            Rational half = new Rational(1, 2);
            assertNotEquals(half, new Rational(1, 3));
            assertNotEquals(half, new Rational(-1, 2));
            assertNotEquals(half, null);
            assertNotEquals(half, "1/2");
        }

        @Test
        void compareToOrdersByValue() {
            Rational half = new Rational(1, 2);
            Rational third = new Rational(1, 3);
            assertTrue(third.compareTo(half) < 0);
            assertTrue(half.compareTo(third) > 0);
            assertEquals(0, half.compareTo(new Rational(2, 4)));
        }

        @Test
        void compareToHandlesNegativeValues() {
            Rational minusHalf = new Rational(-1, 2);
            Rational minusThird = new Rational(1, -3);
            assertTrue(minusHalf.compareTo(minusThird) < 0);
            assertTrue(minusThird.compareTo(Rational.ZERO) < 0);
        }
    }


    @Nested
    @DisplayName("toString")
    class ToString {

        @Test
        void fractionIsShownWithSlash() {
            assertEquals("3/4", new Rational(6, 8).toString());
            assertEquals("-3/4", new Rational(3, -4).toString());
        }

        @Test
        void integerIsShownWithoutDenominator() {
            assertEquals("5", new Rational(10, 2).toString());
            assertEquals("0", Rational.ZERO.toString());
        }
    }
}
