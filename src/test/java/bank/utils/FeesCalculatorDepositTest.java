package bank.utils;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;


class FeesCalculatorDepositTest {
	private static final double DELTA = 1e-9;
	private final FeesCalculator calculator = new FeesCalculator();

	@ParameterizedTest(name = "{0}: amount={1}, balance={2}, student={3} -> fee={4}")
	@CsvSource({
		"DU1, 200, 2000, true, 2.0",
		"DU2, 200, 500, true, 1.0",
		"DU3, 50, 6000, true, 0.25",
		"DU4, 50, 2000, true, 0",
		"DU5, 1000, 6000, false, 10.0",
		"DU6, 1000, 2000, false, 5.0",
		"DU7, 200, 20000, false, 1.0",
		"DU8, 200, 5000, false, 0",
	})
	void depositFee(String id, double amount, double balance, boolean student, double expectedFee) {
		double actualFee = calculator.calculateDepositInterest(amount, balance, student);
		Assertions.assertEquals(expectedFee, actualFee, DELTA, id);
	}
}
