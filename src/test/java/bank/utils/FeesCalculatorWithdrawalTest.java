package bank.utils;

import java.util.Calendar;
import java.util.stream.Stream;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;


class FeesCalculatorWithdrawalTest {
	private static final double DELTA = 1e-9;
	private final FeesCalculator calculator = new FeesCalculator();

	static Stream<Arguments> sliceCases() {
		return Stream.of(
			Arguments.of("WS1", 200.0, 500.0, true, Calendar.SATURDAY, 0.0),
			Arguments.of("WS2", 200.0, 500.0, true, Calendar.WEDNESDAY, 0.2),
			Arguments.of("WS3", 200.0, 500.0, false, Calendar.WEDNESDAY, 0.4),
			Arguments.of("WS4", 200.0, 5000.0, false, Calendar.WEDNESDAY, 0.2),
			Arguments.of("WS5", 200.0, 20000.0, false, Calendar.WEDNESDAY, 0.0)
		);
	}

	@ParameterizedTest(name = "{0}: amount={1}, balance={2}, student={3}, day={4} -> fee={5}")
	@MethodSource("sliceCases")
	void withdrawalFee(String id, double amount, double balance, boolean student, int dayOfWeek,
			double expectedFee) {
		double actualFee = calculator.calculateWithdrawalFee(amount, balance, student, dayOfWeek);
		Assertions.assertEquals(expectedFee, actualFee, DELTA, id);
	}
}
