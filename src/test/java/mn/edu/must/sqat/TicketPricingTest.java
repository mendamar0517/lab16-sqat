package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * ЭХЛЭЛИЙН тестүүд — ангиудын ДУНДААС авсан "аюулгүй" утгууд.
 *
 * <p>Эдгээр бүгд ногоон. Гэхдээ Лаб 9, 11-ийн сургамжийг сана:
 * хамралт өндөр, тест ногоон байлаа гээд код зөв гэсэн үг БИШ.
 * Таны ажил: спецификациас ЗААГ утгын тестүүд нэмж зөрүүг илрүүлэх.</p>
 */
class TicketPricingTest {

    private final TicketPricing tp = new TicketPricing();

    @Test
    @DisplayName("basePrice: багачууд (3 нас) үнэгүй")
    void toddlerFree() {
        assertEquals(0, tp.basePrice(3));
    }

    @Test
    @DisplayName("basePrice: хүүхэд (12 нас) 5000")
    void childPrice() {
        assertEquals(5000, tp.basePrice(12));
    }

    @Test
    @DisplayName("basePrice: том хүн (30 нас) 10000")
    void adultPrice() {
        assertEquals(10000, tp.basePrice(30));
    }

    @Test
    @DisplayName("basePrice: ахмад (70 нас) 4000")
    void seniorPrice() {
        assertEquals(4000, tp.basePrice(70));
    }

    @Test
    @DisplayName("basePrice: сөрөг нас exception")
    void negativeAgeThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(-1));
    }

    @Test
    @DisplayName("finalPrice: groupSize 0 exception")
    void zeroGroupThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, 0));
    }

    @Test
    @DisplayName("finalPrice: амралтын өдөр үнэ нэмэгддэг (СУЛ тест!)")
    void weekendCostsMore() {
        // Лаб 11-ийн 'сул assert'-ын жишээ: чиглэлийг л шалгаж байна, ХЭМЖЭЭГ биш.
        // Спецификаци яг хэд гэж хэлж байгааг тестээр шалгах нь ТАНЫ даалгавар.
        assertTrue(tp.finalPrice(30, true, 1) > tp.finalPrice(30, false, 1));
    }

    @Test
    @DisplayName("finalPrice: 10 хүний бүлэг, энгийн өдөр 8500")
    void groupDiscountWeekday() {
        assertEquals(8500, tp.finalPrice(30, false, 10));
    }

    // ---- Спецификацид суурилсан тестүүд (test-design.md, T1-T22) ----

    @ParameterizedTest(name = "T: basePrice({0}) = {1}")
    @CsvSource({
        "0, 0",
        "5, 0",
        "6, 5000",
        "17, 5000",
        "18, 10000",
        "64, 10000",
        "65, 4000",
        "120, 4000"
    })
    @DisplayName("basePrice: ангиудын зааг утгууд (T2-T9)")
    void basePriceAtBoundaries(int age, int expected) {
        assertEquals(expected, tp.basePrice(age), () -> "basePrice(" + age + ")");
    }

    @ParameterizedTest(name = "T: basePrice({0}) -> IllegalArgumentException")
    @ValueSource(ints = {-1, 121})
    @DisplayName("basePrice: 0-120-оос гадуурх нас (T1, T10)")
    void basePriceOutOfRangeThrows(int age) {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(age));
    }

    @ParameterizedTest(name = "T: finalPrice({0}, {1}, {2}) = {3}")
    @CsvSource({
        "30, false, 1, 10000",
        "30, true, 1, 12000",
        "30, false, 9, 10000",
        "30, false, 10, 8500",
        "30, true, 10, 10200",
        "12, true, 1, 6000",
        "70, true, 10, 4080",
        "3, true, 10, 0",
        "6, false, 1, 5000"
    })
    @DisplayName("finalPrice: нэмэгдэл, хөнгөлөлт, тэдгээрийн дараалал (T11-T19)")
    void finalPriceCombinations(int age, boolean weekend, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(age, weekend, groupSize),
                () -> "finalPrice(" + age + ", " + weekend + ", " + groupSize + ")");
    }

    @ParameterizedTest(name = "T: finalPrice(30, false, {0}) -> IllegalArgumentException")
    @ValueSource(ints = {0, -1})
    @DisplayName("finalPrice: groupSize < 1 (T20, T21)")
    void finalPriceInvalidGroupThrows(int groupSize) {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, groupSize));
    }

    @Test
    @DisplayName("finalPrice: хүчингүй нас basePrice-аас дамжина (T22)")
    void finalPriceInvalidAgeThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(-1, false, 1));
    }

    // ---- PR #2: спецификацийн шинж чанарын (invariant) тестүүд — бүх хүчинтэй насаар ----

    @ParameterizedTest(name = "weekend = {0}")
    @ValueSource(booleans = {false, true})
    @DisplayName("finalPrice: аль ч хүчинтэй оролтод үнэ сөрөг биш")
    void finalPriceNeverNegative(boolean weekend) {
        for (int age = 0; age <= 120; age++) {
            for (int group = 1; group <= 12; group++) {
                assertTrue(tp.finalPrice(age, weekend, group) >= 0, "age=" + age + ", group=" + group);
            }
        }
    }

    @ParameterizedTest(name = "weekend = {0}")
    @ValueSource(booleans = {false, true})
    @DisplayName("finalPrice: бүлгийн хөнгөлөлт үнийг хэзээ ч өсгөхгүй")
    void groupDiscountNeverIncreasesPrice(boolean weekend) {
        for (int age = 0; age <= 120; age++) {
            int single = tp.finalPrice(age, weekend, 1);
            int group = tp.finalPrice(age, weekend, 10);
            assertTrue(group <= single, "age=" + age);
        }
    }

    @Test
    @DisplayName("finalPrice: амралтын өдөр ажлын өдрөөс хэзээ ч хямд биш")
    void weekendNeverCheaperThanWeekday() {
        for (int age = 0; age <= 120; age++) {
            assertTrue(tp.finalPrice(age, true, 1) >= tp.finalPrice(age, false, 1), "age=" + age);
        }
    }

    @Test
    @DisplayName("finalPrice: 10 ба түүнээс дээш бүлэгт хөнгөлөлт ижил")
    void discountSameForAnyLargeGroup() {
        for (int age = 0; age <= 120; age++) {
            assertEquals(tp.finalPrice(age, true, 10), tp.finalPrice(age, true, 50), "age=" + age);
        }
    }
}
