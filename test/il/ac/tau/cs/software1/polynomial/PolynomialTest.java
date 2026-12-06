package il.ac.tau.cs.software1.polynomial;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

/*
 * Sanity checks for Part A (Questions 1 - 6).
 * These are the examples from the assignment document, and not much more: passing them does
 * not guarantee a full grade. You are welcome to add tests of your own.
 */
@TestMethodOrder(MethodOrderer.MethodName.class)
class PolynomialTest {

    // Numbers of type double are compared up to a tiny difference
    private static final double EPSILON = 1e-9;

    // Checks that the coefficients of p are exactly the given ones, starting from x^0
    private static void assertCoefficients(Polynomial p, double... expected) {
        assertNotNull(p, "the method returned null instead of a polynomial");
        for (int n = 0; n < expected.length; n++) {
            assertEquals(expected[n], p.getCoefficient(n), EPSILON, "the coefficient of x^" + n);
        }
        assertEquals(0.0, p.getCoefficient(expected.length), EPSILON,
                "the coefficient of x^" + expected.length);
    }

    // ------------------------------------------------------------ Question 1

    @Test
    void q1_coefficientsAndDegree() {
        Polynomial p = new Polynomial(new double[]{1.0, 2.0, 3.0}); // 1 + 2x + 3x^2

        assertEquals(2, p.getDegree());
        assertCoefficients(p, 1.0, 2.0, 3.0);
        assertEquals(0.0, p.getCoefficient(7), EPSILON);

        Polynomial zero = new Polynomial();
        assertEquals(0, zero.getDegree());
        assertEquals(0.0, zero.getCoefficient(0), EPSILON);
    }

    @Test
    void q1_degreeIgnoresZeroCoefficients() {
        // 4 + 5x + 0x^2 + 0x^3 is a polynomial of degree 1
        assertEquals(1, new Polynomial(new double[]{4.0, 5.0, 0.0, 0.0}).getDegree());
        // A constant is a polynomial of degree 0
        assertEquals(0, new Polynomial(new double[]{7.0}).getDegree());
    }

    @Test
    void q1_constructorKeepsItsOwnCopyOfTheArray() {
        double[] coefficients = {1.0, 2.0, 3.0};
        Polynomial p = new Polynomial(coefficients);

        coefficients[1] = 100.0;

        assertEquals(2.0, p.getCoefficient(1), EPSILON);
    }

    // ------------------------------------------------------------ Question 2

    @Test
    void q2_setCoefficient() {
        Polynomial p = new Polynomial(new double[]{1.0, 2.0, 3.0});

        p.setCoefficient(1, 5.0); // 1 + 5x + 3x^2

        assertCoefficients(p, 1.0, 5.0, 3.0);
        assertEquals(2, p.getDegree());
    }

    @Test
    void q2_setCoefficientBeyondTheDegree() {
        Polynomial p = new Polynomial(new double[]{1.0, 2.0, 3.0});

        p.setCoefficient(5, 2.5); // 1 + 2x + 3x^2 + 2.5x^5
        assertCoefficients(p, 1.0, 2.0, 3.0, 0.0, 0.0, 2.5);
        assertEquals(5, p.getDegree());

        p.setCoefficient(5, 0.0); // 1 + 2x + 3x^2 again
        assertEquals(2, p.getDegree());
    }

    // ------------------------------------------------------------ Question 3

    @Test
    void q3_multiply() {
        Polynomial p2 = new Polynomial(new double[]{1.0, 2.0, 3.0});

        Polynomial p3 = p2.multiply(2.0); // 2 + 4x + 6x^2

        assertCoefficients(p3, 2.0, 4.0, 6.0);
        assertCoefficients(p2, 1.0, 2.0, 3.0); // p2 itself is not changed
        assertEquals(0, p2.multiply(0.0).getDegree()); // the zero polynomial
    }

    @Test
    void q3_adds() {
        Polynomial p2 = new Polynomial(new double[]{1.0, 2.0, 3.0});
        Polynomial p3 = new Polynomial(new double[]{2.0, 4.0, 6.0});

        Polynomial p4 = p2.adds(p3); // 3 + 6x + 9x^2

        assertCoefficients(p4, 3.0, 6.0, 9.0);
        assertEquals(2, p4.getDegree());
        assertCoefficients(p2, 1.0, 2.0, 3.0); // p2 and p3 are not changed
        assertCoefficients(p3, 2.0, 4.0, 6.0);
    }

    @Test
    void q3_addsPolynomialsOfDifferentDegrees() {
        Polynomial p = new Polynomial(new double[]{1.0, 2.0, 3.0});

        // (1 + 2x + 3x^2) + (1 + x) = 2 + 3x + 3x^2
        assertCoefficients(p.adds(new Polynomial(new double[]{1.0, 1.0})), 2.0, 3.0, 3.0);
        assertCoefficients(new Polynomial(new double[]{1.0, 1.0}).adds(p), 2.0, 3.0, 3.0);

        // The highest powers may cancel out: (1 + 2x + 3x^2) + (-3x^2) = 1 + 2x
        assertEquals(1, p.adds(new Polynomial(new double[]{0.0, 0.0, -3.0})).getDegree());
    }

    // ------------------------------------------------------------ Question 4

    @Test
    void q4_computePolynomial() {
        Polynomial p = new Polynomial(new double[]{1.0, 2.0, 3.0}); // 1 + 2x + 3x^2

        assertEquals(34.0, p.computePolynomial(3.0), EPSILON);
        assertEquals(1.0, p.computePolynomial(0.0), EPSILON);
        assertEquals(2.0, p.computePolynomial(-1.0), EPSILON);
        assertEquals(2.75, p.computePolynomial(0.5), EPSILON);
        assertEquals(0.0, new Polynomial().computePolynomial(3.0), EPSILON);
    }

    // ------------------------------------------------------------ Question 5

    @Test
    void q5_getFirstDerivation() {
        Polynomial p4 = new Polynomial(new double[]{3.0, 6.0, 9.0}); // 3 + 6x + 9x^2

        Polynomial p5 = p4.getFirstDerivation(); // 6 + 18x

        assertCoefficients(p5, 6.0, 18.0);
        assertEquals(1, p5.getDegree());
        assertCoefficients(p4, 3.0, 6.0, 9.0); // p4 itself is not changed
    }

    @Test
    void q5_derivativeOfAConstantIsTheZeroPolynomial() {
        Polynomial derivative = new Polynomial(new double[]{7.0}).getFirstDerivation();

        assertEquals(0, derivative.getDegree());
        assertEquals(0.0, derivative.getCoefficient(0), EPSILON);
    }

    // ------------------------------------------------------------ Question 6

    @Test
    void q6_isExtrema() {
        // x^2 - 2x has a minimum at x = 1: its first derivative is 2x - 2, and its second is 2
        Polynomial parabola = new Polynomial(new double[]{0.0, -2.0, 1.0});
        assertTrue(parabola.isExtrema(1.0));
        assertFalse(parabola.isExtrema(0.0));

        // x^3: both derivatives are 0 at x = 0, so according to our test it is not an extremum
        Polynomial cubic = new Polynomial(new double[]{0.0, 0.0, 0.0, 1.0});
        assertFalse(cubic.isExtrema(0.0));
    }
}
