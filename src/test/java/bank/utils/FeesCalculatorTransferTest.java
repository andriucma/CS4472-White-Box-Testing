package bank.utils;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Transfer fee tests for FeesCalculator.calculateTransferFee, derived with
 * Basis Path Testing (docs/assignment2.md, "Transfer: Basis Path Testing").
 *
 * V(G) = 16, so there are 16 independent basis paths P1-P16. Test case TCn
 * drives basis path Pn: P1-P8 are the student paths, P9-P16 the non-student
 * paths. Expected fees come from the Assignment 2 transfer specification.
 *
 * Columns: test case, basis path, amount, from balance, to balance, student, expected fee.
 */
class FeesCalculatorTransferTest {
	private static final double DELTA = 1e-9;
	private final FeesCalculator calculator = new FeesCalculator();

	@ParameterizedTest(name = "{0} ({1}): amount={2}, from={3}, to={4}, student={5} -> fee={6}")
	@CsvSource({
		// Student, amount < $100
		"TC1, P1, 50, 675, 825, true, 0.05",
		"TC2, P2, 50, 550, 1350, true, 0.025",
		"TC3, P3, 75, 1875, 925, true, 0.375",
		"TC4, P4, 50, 2450, 1575, true, 0.125",
		// Student, amount >= $100
		"TC5, P5, 100, 725, 850, true, 0.05",
		"TC6, P6, 200, 925, 1000, true, 0.05",
		"TC7, P7, 200, 1000, 575, true, 0.5",
		"TC8, P8, 400, 1750, 2200, true, 0.5",
		// Non-student, amount < $100
		"TC9, P9, 75, 925, 425, false, 0.15",
		"TC10, P10, 50, 700, 1425, false, 0.05",
		"TC11, P11, 75, 1925, 850, false, 0.75",
		"TC12, P12, 50, 1650, 2075, false, 0.25",
		// Non-student, amount >= $100
		"TC13, P13, 100, 525, 800, false, 0.1",
		"TC14, P14, 200, 850, 1300, false, 0.1",
		"TC15, P15, 300, 1550, 675, false, 1.5",
		"TC16, P16, 200, 2025, 1450, false, 0.5",
	})
	void transferFee(String id, String basisPath, double amount, double fromBalance, double toBalance,
			boolean student, double expectedFee) {
		double actualFee = calculator.calculateTransferFee(amount, fromBalance, toBalance, student);
		Assertions.assertEquals(expectedFee, actualFee, DELTA, id + " (" + basisPath + ")");
	}
}
