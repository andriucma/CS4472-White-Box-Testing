## Withdrawal: Program Slicing

### 1. Process and Assumptions

We computed a backward static slice of `calculateWithdrawalFee()` in `FeesCalculator.java` for the criterion **FinalUse(fee)**, the statement `return fee`. Starting from that statement, we followed two kinds of dependence backwards until no new statements were added:

- **Data dependence:** a statement is in the slice if it defines a variable that a statement already in the slice uses.
- **Control dependence:** a statement is in the slice if it is a decision that determines whether a statement already in the slice executes.

We then wrote the smallest set of test cases that executes every statement in the slice (statement coverage).

Assumptions:

- Line numbers are the line numbers of `FeesCalculator.java` itself, so they match the JaCoCo report.
- The declaration `double feePercentage;` (line 8) assigns no value, so it is not a definition and is not in the slice.
- The method entry (line 6) is treated as the definition of the parameters `amount`, `accountBalance`, `student` and `dayOfWeek`.
- The call to the round function is ignored, as the assignment allows. The code provided has no such call.
- Expected fees come from the Assignment 2 fee specification, not from the code.
- Statement coverage needs each statement executed once, so one weekend day is enough for line 12. We used Saturday. The `dayOfWeek == Calendar.SUNDAY` half of the condition is on the same line and is not exercised separately.
- The specification does not say what the fee is for a non-student whose balance is exactly $10,000 ("less than $10,000" gives 0.1%, "more than $10,000" gives no fee). There is no oracle for that value, so no test uses it.
- All inputs are valid (positive amount, non-negative balance, `dayOfWeek` a `java.util.Calendar` constant).

### 2. The Slice

#### 2a. Numbered Code

```text
06 | public double calculateWithdrawalFee(double amount, double accountBalance, boolean student, int dayOfWeek) {
07 |     // Calculate fee percentage
08 |     double feePercentage;
09 |     // Check if student
10 |     if (student) {
11 |         // Check if it's weekend
12 |         if ((dayOfWeek == Calendar.SATURDAY) || (dayOfWeek == Calendar.SUNDAY)) {
13 |             feePercentage = 0.0;
14 |         } else {
15 |             feePercentage = 0.001;
16 |         }
17 |     } else {
18 |         if (accountBalance < 1000.00) {
19 |             feePercentage = 0.002;
20 |         } else if (accountBalance < 10000.00) {
21 |             feePercentage = 0.001;
22 |         } else {
23 |             feePercentage = 0.0;
24 |         }
25 |     }
26 |
27 |     // Calculate fee
28 |     double fee = amount * feePercentage;
29 |
30 |     return fee;
31 | }
```

#### 2b. Slice Derivation

| Line | Statement | Why it is in the slice |
|---|---|---|
| 30 | `return fee` | The slicing criterion. Uses `fee`. |
| 28 | `fee = amount * feePercentage` | Defines `fee`, used at 30. Uses `amount` and `feePercentage`. |
| 13 | `feePercentage = 0.0` | Defines `feePercentage`, used at 28. |
| 15 | `feePercentage = 0.001` | Defines `feePercentage`, used at 28. |
| 19 | `feePercentage = 0.002` | Defines `feePercentage`, used at 28. |
| 21 | `feePercentage = 0.001` | Defines `feePercentage`, used at 28. |
| 23 | `feePercentage = 0.0` | Defines `feePercentage`, used at 28. |
| 12 | `if (dayOfWeek == SATURDAY \|\| dayOfWeek == SUNDAY)` | Controls whether 13 or 15 executes. Uses `dayOfWeek`. |
| 20 | `else if (accountBalance < 10000.00)` | Controls whether 21 or 23 executes. Uses `accountBalance`. |
| 18 | `if (accountBalance < 1000.00)` | Controls whether 19 or 20 executes. Uses `accountBalance`. |
| 10 | `if (student)` | Controls whether 12 or 18 executes. Uses `student`. |
| 6 | method entry | Defines `amount` (used at 28), `accountBalance` (18, 20), `student` (10) and `dayOfWeek` (12). |

**Slice(FinalUse(fee)) = {6, 10, 12, 13, 15, 18, 19, 20, 21, 23, 28, 30}**

Every executable statement of the method is in the slice. The method computes nothing except `fee`, so no statement can be removed without changing the returned value.

### 3. Withdrawal Test Cases

Each test case reaches exactly one of the five definitions of `feePercentage`. The five together execute all twelve statements of the slice.

**Expected Fee = Amount × (Fee Percentage / 100)**

| Test Case | Slice Statements Covered | Student | Day | Amount ($) | Balance ($) | Expected Fee (%) | Expected Fee ($) |
|---|---|---|---|---|---|---|---|
| WS1 | 6, 10, 12, 13, 28, 30 | True | Saturday | 200 | 500 | 0% | 0.00 |
| WS2 | 6, 10, 12, 15, 28, 30 | True | Wednesday | 200 | 500 | 0.1% | 0.20 |
| WS3 | 6, 10, 18, 19, 28, 30 | False | Wednesday | 200 | 500 | 0.2% | 0.40 |
| WS4 | 6, 10, 18, 20, 21, 28, 30 | False | Wednesday | 200 | 5000 | 0.1% | 0.20 |
| WS5 | 6, 10, 18, 20, 23, 28, 30 | False | Wednesday | 200 | 20000 | 0% | 0.00 |

The tests are in `src/test/java/bank/utils/FeesCalculatorWithdrawalTest.java`.

## Deposit: DU-Path Testing

### 1. Process and Assumptions

We applied data-flow testing to the variable `interestPercentage` in `calculateDepositInterest()` in `FeesCalculator.java`, for its use in the statement `double interest = amount * interestPercentage`. We listed every definition of the variable, then for each definition found the definition-clear paths from it to the use. Each such path is a DU-path. For each DU-path we wrote one test case that executes every statement on it.

Assumptions:

- Line numbers are the line numbers of `FeesCalculator.java` itself, so they match the JaCoCo report.
- The use is analysed in the code as provided, `double interest = amount * interestPercentage` (line 70), which has no rounding call.
- The declaration `double interestPercentage;` (line 35) assigns no value, so it is not a definition.
- Line 70 is the only use of `interestPercentage`. It is a computation use. The variable has no predicate uses.
- A DU-path starts at the definition, but a test can only reach a definition by first taking the decisions that guard it. The "Executed Path" column lists the full path from method entry that each test follows.
- Expected fees come from the Assignment 2 fee specification, not from the code.
- All inputs are valid (positive amount, non-negative balance).

### 2. DU-Paths

#### 2a. Numbered Code

```text
33 | public double calculateDepositInterest(double amount, double accountBalance, boolean student) {
34 |     // Calculate interest percentage
35 |     double interestPercentage;
36 |     // Check if student
37 |     if (student) {
38 |         // Check amount deposited
39 |         if (amount > 100.00) {
40 |             // Check balance
41 |             if (accountBalance > 1000.00) {
42 |                 interestPercentage = 0.01;
43 |             } else {
44 |                 interestPercentage = 0.005;
45 |             }
46 |         } else {
47 |             if (accountBalance > 5000.00) {
48 |                 interestPercentage = 0.005;
49 |             } else {
50 |                 interestPercentage = 0.002;
51 |             }
52 |         }
53 |     } else {
54 |         if (amount > 500.00) {
55 |             if (accountBalance > 5000.00) {
56 |                 interestPercentage = 0.01;
57 |             } else {
58 |                 interestPercentage = 0.005;
59 |             }
60 |         } else {
61 |             if (accountBalance > 10000.00) {
62 |                 interestPercentage = 0.005;
63 |             } else {
64 |                 interestPercentage = 0.0;
65 |             }
66 |         }
67 |     }
68 |
69 |     // Calculate interest
70 |     double interest = amount * interestPercentage;
71 |
72 |     return interest;
73 | }
```

#### 2b. Definitions and Uses of `interestPercentage`

| Kind | Lines |
|---|---|
| Definitions | 42, 44, 48, 50, 56, 58, 62, 64 |
| Computation use | 70 |
| Predicate uses | none |

#### 2c. DU-Path Table

Each definition is the last statement of its branch, and control goes from it straight to line 70. No other definition of `interestPercentage` lies in between, so each definition has exactly one definition-clear path to the use. There are 8 DU-paths.

| ID | Definition | Use | DU-Path | Executed Path (from method entry) | Condition to Reach the Definition |
|---|---|---|---|---|---|
| DU1 | 42 | 70 | 42 → 70 | 37 → 39 → 41 → 42 → 70 | student, amount > 100, balance > 1000 |
| DU2 | 44 | 70 | 44 → 70 | 37 → 39 → 41 → 44 → 70 | student, amount > 100, balance ≤ 1000 |
| DU3 | 48 | 70 | 48 → 70 | 37 → 39 → 47 → 48 → 70 | student, amount ≤ 100, balance > 5000 |
| DU4 | 50 | 70 | 50 → 70 | 37 → 39 → 47 → 50 → 70 | student, amount ≤ 100, balance ≤ 5000 |
| DU5 | 56 | 70 | 56 → 70 | 37 → 54 → 55 → 56 → 70 | non-student, amount > 500, balance > 5000 |
| DU6 | 58 | 70 | 58 → 70 | 37 → 54 → 55 → 58 → 70 | non-student, amount > 500, balance ≤ 5000 |
| DU7 | 62 | 70 | 62 → 70 | 37 → 54 → 61 → 62 → 70 | non-student, amount ≤ 500, balance > 10000 |
| DU8 | 64 | 70 | 64 → 70 | 37 → 54 → 61 → 64 → 70 | non-student, amount ≤ 500, balance ≤ 10000 |

### 3. Deposit Test Cases

One test case per DU-path. Each test case executes every statement on its DU-path.

**Expected Fee = Amount × (Fee Percentage / 100)**

| Test Case | DU-Path | Student | Amount ($) | Balance ($) | Expected Fee (%) | Expected Fee ($) |
|---|---|---|---|---|---|---|
| DU1 | 42 → 70 | True | 200 | 2000 | 1% | 2.00 |
| DU2 | 44 → 70 | True | 200 | 500 | 0.5% | 1.00 |
| DU3 | 48 → 70 | True | 50 | 6000 | 0.5% | 0.25 |
| DU4 | 50 → 70 | True | 50 | 2000 | 0% | 0.00 |
| DU5 | 56 → 70 | False | 1000 | 6000 | 1% | 10.00 |
| DU6 | 58 → 70 | False | 1000 | 2000 | 0.5% | 5.00 |
| DU7 | 62 → 70 | False | 200 | 20000 | 0.5% | 1.00 |
| DU8 | 64 → 70 | False | 200 | 5000 | 0% | 0.00 |

The tests are in `src/test/java/bank/utils/FeesCalculatorDepositTest.java`.

## Withdrawal and Deposit: Test Results

| Test Case | Operation | Expected Fee ($) | Actual Fee ($) | Result |
|---|---|---|---|---|
| WS1 | Withdrawal | 0.00 | 0.00 | Pass |
| WS2 | Withdrawal | 0.20 | 0.20 | Pass |
| WS3 | Withdrawal | 0.40 | 0.40 | Pass |
| WS4 | Withdrawal | 0.20 | 0.20 | Pass |
| WS5 | Withdrawal | 0.00 | 0.00 | Pass |
| DU1 | Deposit | 2.00 | 2.00 | Pass |
| DU2 | Deposit | 1.00 | 1.00 | Pass |
| DU3 | Deposit | 0.25 | 0.25 | Pass |
| DU4 | Deposit | 0.00 | 0.10 | **Fail** |
| DU5 | Deposit | 10.00 | 10.00 | Pass |
| DU6 | Deposit | 5.00 | 5.00 | Pass |
| DU7 | Deposit | 1.00 | 1.00 | Pass |
| DU8 | Deposit | 0.00 | 0.00 | Pass |

Withdrawal: 5 run, 5 passed. Deposit: 8 run, 7 passed, 1 failed.

### Coverage (JaCoCo)

| Method | Line Coverage | Branch Coverage |
|---|---|---|
| `calculateWithdrawalFee` | 11 of 11 (100%) | 9 of 10 (90%) |
| `calculateDepositInterest` | 17 of 17 (100%) | 14 of 14 (100%) |

The withdrawal line coverage confirms that every statement of the slice is executed. The one missed branch is the `dayOfWeek == Calendar.SUNDAY` half of line 12, which statement coverage does not require. The deposit line coverage confirms that all eight definitions and the use at line 70 are executed.

## Withdrawal and Deposit: Fault Localization

| Failing test | Suspected fault (file, method, line) | One-line justification |
|---|---|---|
| DU4 (`FeesCalculatorDepositTest`) | `FeesCalculator.java`, `calculateDepositInterest`, line 50: `interestPercentage = 0.002;` | DU4 is the only test that reaches the definition at line 50, and it returned 0.10 (0.2% of $50) where the specification says a student depositing $100 or less with a balance of $5,000 or less pays no fee, so the value assigned should be `0.0`. |

No withdrawal test failed. Every statement in the withdrawal slice matches the Assignment 2 specification for the inputs tested.
