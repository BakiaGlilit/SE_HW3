package il.ac.tau.cs.software1.polynomial;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

/*
 * Edge cases for Part A (Questions 1 - 6), derived from the specification in the assignment
 * document and the @pre/@post comments of Polynomial (not from the implementation).
 */
@TestMethodOrder(MethodOrderer.MethodName.class)
class PolynomialEdgeCasesTest {

    private static final double EPSILON = 1e-9;

    // Checks that the coefficients of p are exactly the given ones, and that all higher ones are 0
    private static void assertCoefficients(Polynomial p, double... expected) {
        assertNotNull(p, "the method returned null instead of a polynomial");
        for (int n = 0; n < expected.length; n++) {
            assertEquals(expected[n], p.getCoefficient(n), EPSILON, "the coefficient of x^" + n);
        }
        for (int n = expected.length; n < expected.length + 5; n++) {
            assertEquals(0.0, p.getCoefficient(n), EPSILON, "the coefficient of x^" + n);
        }
    }

    // ------------------------------------------------------------ Question 1

    @Test
    void q1_arrayOfOnlyZerosIsTheZeroPolynomial() {
        Polynomial p = new Polynomial(new double[]{0.0, 0.0, 0.0, 0.0});

        assertEquals(0, p.getDegree());
        assertCoefficients(p, 0.0);
        assertEquals(0.0, p.computePolynomial(5.0), EPSILON);
    }

    @Test
    void q1_singleCellArrays() {
        assertEquals(0, new Polynomial(new double[]{0.0}).getDegree());
        assertCoefficients(new Polynomial(new double[]{0.0}), 0.0);
        assertEquals(0, new Polynomial(new double[]{-3.5}).getDegree());
        assertCoefficients(new Polynomial(new double[]{-3.5}), -3.5);
    }

    @Test
    void q1_zeroPolynomialHasZeroCoefficientsEverywhere() {
        Polynomial zero = new Polynomial();

        assertCoefficients(zero, 0.0);
        assertEquals(0.0, zero.getCoefficient(1000), EPSILON);
    }

    @Test
    void q1_internalZerosDoNotLowerTheDegree() {
        // 1 + 0x + 0x^2 + 4x^3 has degree 3 even though most of its coefficients are 0
        Polynomial p = new Polynomial(new double[]{1.0, 0.0, 0.0, 4.0, 0.0});

        assertEquals(3, p.getDegree());
        assertCoefficients(p, 1.0, 0.0, 0.0, 4.0);
    }

    @Test
    void q1_zeroFreeTermWithHigherPowers() {
        // 0 + 0x + 2x^2: the constant term is 0 but the polynomial is not the zero polynomial
        Polynomial p = new Polynomial(new double[]{0.0, 0.0, 2.0});

        assertEquals(2, p.getDegree());
        assertCoefficients(p, 0.0, 0.0, 2.0);
    }

    @Test
    void q1_negativeZeroIsZero() {
        // -0.0 == 0.0 in Java, so a trailing -0.0 does not count towards the degree
        assertEquals(1, new Polynomial(new double[]{1.0, 2.0, -0.0}).getDegree());
    }

    @Test
    void q1_getCoefficientFarBeyondTheArrayIsZero() {
        Polynomial p = new Polynomial(new double[]{1.0, 2.0, 3.0});

        assertEquals(0.0, p.getCoefficient(3), EPSILON);
        assertEquals(0.0, p.getCoefficient(100_000), EPSILON);
    }

    @Test
    void q1_changingEveryCellOfTheArrayDoesNotChangeThePolynomial() {
        double[] coefficients = {1.0, 2.0, 3.0};
        Polynomial p = new Polynomial(coefficients);

        coefficients[0] = 9.0;
        coefficients[1] = 9.0;
        coefficients[2] = 0.0; // would lower the degree if the array were shared

        assertEquals(2, p.getDegree());
        assertCoefficients(p, 1.0, 2.0, 3.0);
    }

    @Test
    void q1_setCoefficientDoesNotWriteIntoTheCallersArray() {
        double[] coefficients = {1.0, 2.0, 3.0};
        Polynomial p = new Polynomial(coefficients);

        p.setCoefficient(0, 42.0);

        assertEquals(1.0, coefficients[0], EPSILON);
    }

    @Test
    void q1_twoPolynomialsFromTheSameArrayAreIndependent() {
        double[] coefficients = {1.0, 2.0};
        Polynomial a = new Polynomial(coefficients);
        Polynomial b = new Polynomial(coefficients);

        a.setCoefficient(1, 7.0);

        assertCoefficients(b, 1.0, 2.0);
    }

    // ------------------------------------------------------------ Question 2

    @Test
    void q2_setCoefficientOnTheZeroPolynomial() {
        Polynomial p = new Polynomial();

        p.setCoefficient(0, 4.0);
        assertEquals(0, p.getDegree());
        assertCoefficients(p, 4.0);

        p.setCoefficient(3, -1.0);
        assertEquals(3, p.getDegree());
        assertCoefficients(p, 4.0, 0.0, 0.0, -1.0);
    }

    @Test
    void q2_settingTheTopCoefficientToZeroCanDropSeveralDegrees() {
        Polynomial p = new Polynomial(new double[]{5.0, 0.0, 0.0, 0.0, 2.0}); // 5 + 2x^4

        p.setCoefficient(4, 0.0);

        assertEquals(0, p.getDegree());
        assertCoefficients(p, 5.0);
    }

    @Test
    void q2_settingAllCoefficientsToZeroGivesTheZeroPolynomial() {
        Polynomial p = new Polynomial(new double[]{1.0, 2.0});

        p.setCoefficient(1, 0.0);
        p.setCoefficient(0, 0.0);

        assertEquals(0, p.getDegree());
        assertCoefficients(p, 0.0);
        assertEquals(0.0, p.computePolynomial(3.0), EPSILON);
    }

    @Test
    void q2_settingZeroBeyondTheDegreeChangesNothing() {
        Polynomial p = new Polynomial(new double[]{1.0, 2.0, 3.0});

        p.setCoefficient(10, 0.0);

        assertEquals(2, p.getDegree());
        assertCoefficients(p, 1.0, 2.0, 3.0);
    }

    @Test
    void q2_settingALowerCoefficientDoesNotChangeTheDegree() {
        Polynomial p = new Polynomial(new double[]{1.0, 2.0, 3.0});

        p.setCoefficient(1, 0.0);
        assertEquals(2, p.getDegree());

        p.setCoefficient(0, 0.0);
        assertEquals(2, p.getDegree());
        assertCoefficients(p, 0.0, 0.0, 3.0);
    }

    @Test
    void q2_overwritingACoefficientSeveralTimes() {
        Polynomial p = new Polynomial();

        p.setCoefficient(2, 1.0);
        p.setCoefficient(2, -1.0);
        p.setCoefficient(2, 6.0);

        assertEquals(2, p.getDegree());
        assertCoefficients(p, 0.0, 0.0, 6.0);
    }

    @Test
    void q2_growThenShrinkThenGrowAgain() {
        Polynomial p = new Polynomial(new double[]{1.0});

        p.setCoefficient(7, 1.0);
        assertEquals(7, p.getDegree());
        p.setCoefficient(7, 0.0);
        assertEquals(0, p.getDegree());
        p.setCoefficient(3, 2.0);
        assertEquals(3, p.getDegree());
        assertCoefficients(p, 1.0, 0.0, 0.0, 2.0);
    }

    @Test
    void q2_highDegree() {
        Polynomial p = new Polynomial();

        p.setCoefficient(1000, 1.0); // x^1000

        assertEquals(1000, p.getDegree());
        assertEquals(0.0, p.getCoefficient(999), EPSILON);
        assertEquals(1.0, p.getCoefficient(1000), EPSILON);
        assertEquals(1.0, p.computePolynomial(-1.0), EPSILON); // even power
        assertEquals(0.0, p.computePolynomial(0.0), EPSILON);
    }

    // ------------------------------------------------------------ Question 3

    @Test
    void q3_multiplyByZeroGivesTheZeroPolynomial() {
        Polynomial p = new Polynomial(new double[]{1.0, 2.0, 3.0});

        Polynomial zero = p.multiply(0.0);

        assertEquals(0, zero.getDegree());
        assertCoefficients(zero, 0.0);
        assertEquals(0.0, zero.computePolynomial(5.0), EPSILON);
    }

    @Test
    void q3_multiplyByNegativeNumber() {
        // 1 + 0x + 3x^2 times -1: the 0 becomes -0.0, which is still 0
        Polynomial p = new Polynomial(new double[]{1.0, 0.0, 3.0, 0.0});

        Polynomial negated = p.multiply(-1.0);

        assertEquals(2, negated.getDegree());
        assertCoefficients(negated, -1.0, 0.0, -3.0);
    }

    @Test
    void q3_multiplyByAFraction() {
        Polynomial p = new Polynomial(new double[]{2.0, 4.0, 6.0});

        assertCoefficients(p.multiply(0.5), 1.0, 2.0, 3.0);
    }

    @Test
    void q3_multiplyTheZeroPolynomial() {
        Polynomial zero = new Polynomial().multiply(17.0);

        assertEquals(0, zero.getDegree());
        assertCoefficients(zero, 0.0);
    }

    @Test
    void q3_multiplyReturnsANewIndependentPolynomial() {
        Polynomial p = new Polynomial(new double[]{1.0, 2.0});

        Polynomial same = p.multiply(1.0);
        assertNotSame(p, same);

        // Changing the result must not change the original, and the other way around
        same.setCoefficient(0, 100.0);
        same.setCoefficient(5, 1.0);
        assertCoefficients(p, 1.0, 2.0);
        assertEquals(1, p.getDegree());

        p.setCoefficient(1, -2.0);
        assertEquals(100.0, same.getCoefficient(0), EPSILON);
        assertEquals(2.0, same.getCoefficient(1), EPSILON);
    }

    @Test
    void q3_addsTheZeroPolynomial() {
        Polynomial p = new Polynomial(new double[]{1.0, 2.0, 3.0});

        assertCoefficients(p.adds(new Polynomial()), 1.0, 2.0, 3.0);
        assertCoefficients(new Polynomial().adds(p), 1.0, 2.0, 3.0);
        assertEquals(2, p.adds(new Polynomial()).getDegree());
    }

    @Test
    void q3_addsReturnsANewIndependentPolynomial() {
        Polynomial p = new Polynomial(new double[]{1.0, 2.0});
        Polynomial zero = new Polynomial();

        Polynomial sum = p.adds(zero);
        assertNotSame(p, sum);
        assertNotSame(zero, sum);

        sum.setCoefficient(0, 50.0);
        assertCoefficients(p, 1.0, 2.0);
        assertCoefficients(zero, 0.0);
    }

    @Test
    void q3_addsToItself() {
        Polynomial p = new Polynomial(new double[]{1.0, -2.0, 3.0});

        Polynomial doubled = p.adds(p);

        assertCoefficients(doubled, 2.0, -4.0, 6.0);
        assertCoefficients(p, 1.0, -2.0, 3.0);
    }

    @Test
    void q3_addsTheNegationGivesTheZeroPolynomial() {
        Polynomial p = new Polynomial(new double[]{1.0, 2.0, 3.0});

        Polynomial sum = p.adds(p.multiply(-1.0));

        assertEquals(0, sum.getDegree());
        assertCoefficients(sum, 0.0);
    }

    @Test
    void q3_addsWhereSeveralTopPowersCancel() {
        Polynomial a = new Polynomial(new double[]{1.0, 1.0, 2.0, 3.0});
        Polynomial b = new Polynomial(new double[]{0.0, 0.0, -2.0, -3.0});

        Polynomial sum = a.adds(b); // 1 + x

        assertEquals(1, sum.getDegree());
        assertCoefficients(sum, 1.0, 1.0);
    }

    @Test
    void q3_addsUsesTheCurrentCoefficientsAfterSetCoefficient() {
        Polynomial a = new Polynomial(new double[]{1.0});
        Polynomial b = new Polynomial(new double[]{1.0});
        a.setCoefficient(4, 2.0);
        b.setCoefficient(6, 1.0);

        Polynomial sum = a.adds(b); // 2 + 2x^4 + x^6

        assertEquals(6, sum.getDegree());
        assertCoefficients(sum, 2.0, 0.0, 0.0, 0.0, 2.0, 0.0, 1.0);
    }

    @Test
    void q3_addsWithArraysThatEndInZeros() {
        Polynomial a = new Polynomial(new double[]{1.0, 0.0, 0.0, 0.0, 0.0, 0.0});
        Polynomial b = new Polynomial(new double[]{0.0, 1.0});

        Polynomial sum = a.adds(b);

        assertEquals(1, sum.getDegree());
        assertCoefficients(sum, 1.0, 1.0);
    }

    // ------------------------------------------------------------ Question 4

    @Test
    void q4_valueAtZeroIsTheFreeCoefficient() {
        assertEquals(7.0, new Polynomial(new double[]{7.0, 3.0, -2.0}).computePolynomial(0.0), EPSILON);
        assertEquals(0.0, new Polynomial(new double[]{0.0, 3.0, -2.0}).computePolynomial(0.0), EPSILON);
        assertEquals(-4.0, new Polynomial(new double[]{-4.0}).computePolynomial(0.0), EPSILON);
    }

    @Test
    void q4_constantPolynomialHasTheSameValueEverywhere() {
        Polynomial p = new Polynomial(new double[]{5.0});

        assertEquals(5.0, p.computePolynomial(-100.0), EPSILON);
        assertEquals(5.0, p.computePolynomial(0.0), EPSILON);
        assertEquals(5.0, p.computePolynomial(12345.6), EPSILON);
    }

    @Test
    void q4_oddPowersOfNegativeX() {
        Polynomial p = new Polynomial(new double[]{0.0, 1.0, 0.0, 1.0}); // x + x^3

        assertEquals(-10.0, p.computePolynomial(-2.0), EPSILON);
        assertEquals(10.0, p.computePolynomial(2.0), EPSILON);
    }

    @Test
    void q4_valueAtOneIsTheSumOfTheCoefficients() {
        Polynomial p = new Polynomial(new double[]{1.5, -2.0, 0.0, 4.0, -0.5});

        assertEquals(3.0, p.computePolynomial(1.0), EPSILON);
    }

    @Test
    void q4_higherDegree() {
        // 1 + x + ... + x^10 at x = 2 is 2^11 - 1
        double[] ones = new double[11];
        java.util.Arrays.fill(ones, 1.0);

        assertEquals(2047.0, new Polynomial(ones).computePolynomial(2.0), EPSILON);
    }

    @Test
    void q4_fractionalX() {
        Polynomial p = new Polynomial(new double[]{0.0, 0.0, 4.0}); // 4x^2

        assertEquals(1.0, p.computePolynomial(0.5), EPSILON);
        assertEquals(1.0, p.computePolynomial(-0.5), EPSILON);
    }

    @Test
    void q4_reflectsSetCoefficient() {
        Polynomial p = new Polynomial(new double[]{1.0, 2.0, 3.0});

        p.setCoefficient(3, 1.0); // 1 + 2x + 3x^2 + x^3
        assertEquals(61.0, p.computePolynomial(3.0), EPSILON);

        p.setCoefficient(3, 0.0);
        assertEquals(34.0, p.computePolynomial(3.0), EPSILON);
    }

    @Test
    void q4_doesNotChangeThePolynomial() {
        Polynomial p = new Polynomial(new double[]{1.0, 2.0, 3.0});

        p.computePolynomial(10.0);

        assertCoefficients(p, 1.0, 2.0, 3.0);
    }

    // ------------------------------------------------------------ Question 5

    @Test
    void q5_derivativeOfTheZeroPolynomial() {
        Polynomial derivative = new Polynomial().getFirstDerivation();

        assertNotNull(derivative);
        assertEquals(0, derivative.getDegree());
        assertCoefficients(derivative, 0.0);
    }

    @Test
    void q5_derivativeOfALinearPolynomialIsAConstant() {
        Polynomial derivative = new Polynomial(new double[]{4.0, -3.0}).getFirstDerivation();

        assertEquals(0, derivative.getDegree());
        assertCoefficients(derivative, -3.0);
    }

    @Test
    void q5_derivativeWithInternalZeros() {
        // 1 + 2x^3  ->  6x^2
        Polynomial derivative = new Polynomial(new double[]{1.0, 0.0, 0.0, 2.0}).getFirstDerivation();

        assertEquals(2, derivative.getDegree());
        assertCoefficients(derivative, 0.0, 0.0, 6.0);
    }

    @Test
    void q5_derivativeOfAnArrayThatEndsWithZeros() {
        // 3 + 5x (+ 0x^2 + 0x^3)  ->  5
        Polynomial derivative = new Polynomial(new double[]{3.0, 5.0, 0.0, 0.0}).getFirstDerivation();

        assertEquals(0, derivative.getDegree());
        assertCoefficients(derivative, 5.0);
    }

    @Test
    void q5_derivativeAfterSetCoefficient() {
        Polynomial p = new Polynomial();
        p.setCoefficient(5, 2.0); // 2x^5

        Polynomial derivative = p.getFirstDerivation(); // 10x^4

        assertEquals(4, derivative.getDegree());
        assertCoefficients(derivative, 0.0, 0.0, 0.0, 0.0, 10.0);
    }

    @Test
    void q5_repeatedDerivativesEndAtZero() {
        Polynomial p = new Polynomial(new double[]{0.0, 0.0, 0.0, 1.0}); // x^3

        Polynomial d1 = p.getFirstDerivation(); // 3x^2
        Polynomial d2 = d1.getFirstDerivation(); // 6x
        Polynomial d3 = d2.getFirstDerivation(); // 6
        Polynomial d4 = d3.getFirstDerivation(); // 0

        assertCoefficients(d1, 0.0, 0.0, 3.0);
        assertCoefficients(d2, 0.0, 6.0);
        assertCoefficients(d3, 6.0);
        assertCoefficients(d4, 0.0);
        assertEquals(0, d4.getDegree());
    }

    @Test
    void q5_derivativeIsANewIndependentPolynomial() {
        Polynomial p = new Polynomial(new double[]{1.0, 2.0, 3.0});

        Polynomial derivative = p.getFirstDerivation(); // 2 + 6x
        assertNotSame(p, derivative);

        derivative.setCoefficient(0, 99.0);
        assertCoefficients(p, 1.0, 2.0, 3.0);

        p.setCoefficient(2, 0.0);
        assertCoefficients(derivative, 99.0, 6.0);
    }

    @Test
    void q5_derivativeOfAConstantIsNotTheSameObject() {
        Polynomial constant = new Polynomial(new double[]{0.0});

        Polynomial derivative = constant.getFirstDerivation();

        assertNotSame(constant, derivative);
        derivative.setCoefficient(0, 1.0);
        assertCoefficients(constant, 0.0);
    }

    // ------------------------------------------------------------ Question 6

    @Test
    void q6_localMaximum() {
        Polynomial p = new Polynomial(new double[]{0.0, 0.0, -1.0}); // -x^2

        assertTrue(p.isExtrema(0.0));
        assertFalse(p.isExtrema(1.0));
    }

    @Test
    void q6_cubicWithTwoExtrema() {
        // x^3 - 3x: p' = 3x^2 - 3 is 0 at -1 and 1, p'' = 6x is not 0 there
        Polynomial p = new Polynomial(new double[]{0.0, -3.0, 0.0, 1.0});

        assertTrue(p.isExtrema(1.0));
        assertTrue(p.isExtrema(-1.0));
        assertFalse(p.isExtrema(0.0)); // p'' is 0 here, but p' is -3
        assertFalse(p.isExtrema(2.0));
    }

    @Test
    void q6_constantPolynomialHasNoExtremaByTheGivenTest() {
        // Both derivatives are 0 everywhere, so the second condition fails
        Polynomial constant = new Polynomial(new double[]{5.0});

        assertFalse(constant.isExtrema(0.0));
        assertFalse(constant.isExtrema(3.0));
        assertFalse(new Polynomial().isExtrema(0.0));
    }

    @Test
    void q6_linearPolynomialHasNoExtrema() {
        Polynomial p = new Polynomial(new double[]{1.0, 2.0});

        assertFalse(p.isExtrema(0.0));
        assertFalse(p.isExtrema(-0.5)); // where p itself is 0
    }

    @Test
    void q6_xToTheFourthIsRejectedByTheGivenTest() {
        // x^4 has a real minimum at 0, but p''(0) = 0, and the assignment says to use only this test
        Polynomial p = new Polynomial(new double[]{0.0, 0.0, 0.0, 0.0, 1.0});

        assertFalse(p.isExtrema(0.0));
    }

    @Test
    void q6_comparisonWithZeroIsExact() {
        // x^2 - 2x: p'(x) = 2x - 2 is tiny but not 0 next to x = 1
        Polynomial parabola = new Polynomial(new double[]{0.0, -2.0, 1.0});

        assertTrue(parabola.isExtrema(1.0));
        assertFalse(parabola.isExtrema(1.0 + 1e-9));
        assertFalse(parabola.isExtrema(1.0 - 1e-9));
    }

    @Test
    void q6_worksWithPolynomialsBuiltBySetCoefficientAndTrailingZeros() {
        Polynomial built = new Polynomial();
        built.setCoefficient(2, 1.0);
        built.setCoefficient(1, -2.0); // x^2 - 2x
        Polynomial padded = new Polynomial(new double[]{0.0, -2.0, 1.0, 0.0, 0.0});

        assertTrue(built.isExtrema(1.0));
        assertTrue(padded.isExtrema(1.0));
        assertFalse(padded.isExtrema(0.0));
    }

    @Test
    void q6_doesNotChangeThePolynomial() {
        Polynomial p = new Polynomial(new double[]{0.0, -2.0, 1.0});

        p.isExtrema(1.0);
        p.isExtrema(0.0);

        assertEquals(2, p.getDegree());
        assertCoefficients(p, 0.0, -2.0, 1.0);
    }
}
