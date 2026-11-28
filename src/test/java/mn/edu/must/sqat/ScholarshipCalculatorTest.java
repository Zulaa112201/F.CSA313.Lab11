package mn.edu.must.sqat;

// ЛАБ 11 — хүчтэй болгосон тестийн багц.
// B1: сул assertion-уудыг ЯГ УТГЫН assertEquals болгосон.
// B2: зааг утгын (boundary) тестүүд, оролтын хязгаар, switch-ийн бүх үсгэн дүн,
//     нөхцөлийн хослол (&&) тус бүрийг дангаар нь шалгах тестүүд нэмсэн.

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ScholarshipCalculatorTest {

    ScholarshipCalculator calc;

    @BeforeEach
    void setUp() { calc = new ScholarshipCalculator(); }

    // ================= letterGrade =================

    // B1: муж бүрт ЯГ үсгэн дүнг шалгана
    @Test
    void letterGrade_returnsExactGradeForAllRanges() {
        assertEquals("A", calc.letterGrade(95));
        assertEquals("B", calc.letterGrade(85));
        assertEquals("C", calc.letterGrade(75));
        assertEquals("D", calc.letterGrade(65));
        assertEquals("F", calc.letterGrade(30));
    }

    // B2: заагийн хоёр талын утга (90/89.99, 80/79.99, 70/69.99, 60/59.99) ба 0, 100
    @ParameterizedTest(name = "letterGrade({0}) = {1}")
    @CsvSource({
            "100,   A",
            "90,    A",
            "89.99, B",
            "80,    B",
            "79.99, C",
            "70,    C",
            "69.99, D",
            "60,    D",
            "59.99, F",
            "0,     F"
    })
    void letterGrade_boundaries(double score, String expected) {
        assertEquals(expected, calc.letterGrade(score));
    }

    @Test
    void letterGrade_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(-1));
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(101));
    }

    // B2: хүчинтэй мужийн яг гадна талын утга
    @ParameterizedTest(name = "letterGrade({0}) throws")
    @ValueSource(doubles = {-0.01, 100.01})
    void letterGrade_justOutsideRange_throws(double score) {
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(score));
    }

    // ================= gpa =================

    // B1: ЯГ голчийг шалгана
    @Test
    void gpa_returnsExactAverage() {
        assertEquals(3.5, calc.gpa(new double[]{95, 85}), 1e-9);  // (4+3)/2
        assertEquals(1.5, calc.gpa(new double[]{75, 65}), 1e-9);  // (2+1)/2
        assertEquals(0.0, calc.gpa(new double[]{40}), 1e-9);      // F = 0
    }

    // B2: switch-ийн үсгэн дүн бүрийг дангаар нь (A=4, B=3, C=2, D=1, F=0)
    @ParameterizedTest(name = "gpa([{0}]) = {1}")
    @CsvSource({
            "95, 4.0",
            "85, 3.0",
            "75, 2.0",
            "65, 1.0",
            "30, 0.0"
    })
    void gpa_singleLetter_eachCase(double score, double expected) {
        assertEquals(expected, calc.gpa(new double[]{score}), 1e-9);
    }

    @Test
    void gpa_allLettersTogether() {
        // (4 + 3 + 2 + 1 + 0) / 5 = 2.0
        assertEquals(2.0, calc.gpa(new double[]{95, 85, 75, 65, 30}), 1e-9);
    }

    @Test
    void gpa_boundaryScores() {
        // 90->A(4), 80->B(3), 70->C(2), 60->D(1): 10/4 = 2.5
        assertEquals(2.5, calc.gpa(new double[]{90, 80, 70, 60}), 1e-9);
        // 89.99->B(3), 79.99->C(2), 69.99->D(1), 59.99->F(0): 6/4 = 1.5
        assertEquals(1.5, calc.gpa(new double[]{89.99, 79.99, 69.99, 59.99}), 1e-9);
    }

    @Test
    void gpa_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(null));
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(new double[]{}));
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(new double[]{101}));
    }

    // ================= scholarship =================

    // B1: дүрэм бүрийн ЯГ хувийг шалгана
    @Test
    void scholarship_returnsExactPercent() {
        assertEquals(100, calc.scholarship(3.9, 16, false));
        assertEquals(70,  calc.scholarship(3.5, 13, false));
        assertEquals(50,  calc.scholarship(3.1, 5, false));
        assertEquals(0,   calc.scholarship(2.0, 1, false));
        assertEquals(0,   calc.scholarship(4.0, 20, true));
    }

    // B2: 3.8/15, 3.4/12, 3.0 заагууд ба оролтын хязгаар (gpa 0, 4; credits 0)
    @ParameterizedTest(name = "scholarship({0}, {1}, false) = {2}")
    @CsvSource({
            // 100%-ийн заг: gpa 3.8 ба credits 15
            "3.8,  15, 100",
            "3.79, 15, 70",
            "3.8,  14, 70",
            // 70%-ийн заг: gpa 3.4 ба credits 12
            "3.4,  12, 70",
            "3.39, 12, 50",
            "3.4,  11, 50",
            // 50%-ийн заг: gpa 3.0
            "3.0,  0,  50",
            "2.99, 20, 0",
            // оролтын хязгаарууд
            "0.0,  0,  0",
            "4.0,  0,  50",
            "4.0,  15, 100"
    })
    void scholarship_boundaries(double gpa, int credits, int expected) {
        assertEquals(expected, calc.scholarship(gpa, credits, false));
    }

    // B2: && нөхцөлийн нэг тал нь л үнэн байх хослолууд
    @ParameterizedTest(name = "scholarship({0}, {1}, false) = {2}")
    @CsvSource({
            "3.5, 16, 70",   // кредит 15+ ч голч 3.8 хүрэхгүй
            "3.9, 13, 70",   // голч 3.8+ ч кредит 15 хүрэхгүй
            "3.1, 13, 50",   // кредит 12+ ч голч 3.4 хүрэхгүй
            "3.5, 5,  50"    // голч 3.4+ ч кредит 12 хүрэхгүй
    })
    void scholarship_onlyOneConditionTrue(double gpa, int credits, int expected) {
        assertEquals(expected, calc.scholarship(gpa, credits, false));
    }

    @Test
    void scholarship_violation_alwaysZero() {
        assertEquals(0, calc.scholarship(4.0, 20, true));
        assertEquals(0, calc.scholarship(3.5, 13, true));
        assertEquals(0, calc.scholarship(3.0, 0, true));
    }

    @Test
    void scholarship_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(4.1, 10, false));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(3.0, -1, false));
    }

    @ParameterizedTest(name = "scholarship({0}, {1}) throws")
    @CsvSource({
            "-0.01, 10",
            "4.01,  10",
            "3.0,   -1"
    })
    void scholarship_justOutsideRange_throws(double gpa, int credits) {
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(gpa, credits, false));
    }
}
