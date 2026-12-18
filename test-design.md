# Лаб 16 — Тест дизайны хүснэгт (Хэсэг 1)

Спецификаци — `TicketPricing.java`-гийн Javadoc. Хүлээгдэх үр дүнг зөвхөн спецификациас тооцов; кодын одоогийн зан төлөвийг үнэн гэж аваагүй.

## 1. Equivalence partitioning — ангиуд

### basePrice(age)

| № | Анги | Муж | Хүлээгдэх үр дүн |
|---|------|-----|------------------|
| E1 | Хүчингүй доод | age < 0 | IllegalArgumentException |
| E2 | Багачууд | 0 <= age <= 5 | 0 |
| E3 | Хүүхэд | 6 <= age <= 17 | 5000 |
| E4 | Том хүн | 18 <= age <= 64 | 10000 |
| E5 | Ахмад | 65 <= age <= 120 | 4000 |
| E6 | Хүчингүй дээд | age > 120 | IllegalArgumentException |

### finalPrice(age, weekend, groupSize) — нэмэлт хэмжигдэхүүнүүд

| № | Анги | Муж/утга | Хүлээгдэх нөлөө |
|---|------|----------|-----------------|
| F1 | Хүчингүй бүлэг | groupSize < 1 | IllegalArgumentException |
| F2 | Жижиг бүлэг | 1 <= groupSize <= 9 | хөнгөлөлтгүй |
| F3 | Том бүлэг | groupSize >= 10 | нэмэгдлийн дараах үнээс 15% хөнгөлөлт (`p * 85 / 100`) |
| F4 | Ажлын өдөр | weekend = false | нэмэгдэлгүй |
| F5 | Амралтын өдөр | weekend = true | суурь үнэ дээр 20% нэмэгдэл (`p * 120 / 100`) |
| F6 | Хүчингүй нас | age ∈ E1 ∪ E6 | basePrice-ийн IllegalArgumentException дамжина |

Тооцооны жишээ (спецификациас): том хүн, амралтын өдөр, 10 хүн → 10000 → 12000 → 12000 · 85 / 100 = 10200.

## 2. Boundary value analysis — зааг утгууд

| Зааг | Тестлэх утгууд | Яагаад |
|------|----------------|--------|
| -1 / 0 | -1, 0 | E1/E2: хүчингүй ↔ багачууд |
| 5 / 6 | 5, 6 | E2/E3: үнэгүй ↔ хүүхдийн үнэ |
| 17 / 18 | 17, 18 | E3/E4: хүүхэд ↔ том хүн |
| 64 / 65 | 64, 65 | E4/E5: том хүн ↔ ахмад |
| 120 / 121 | 120, 121 | E5/E6: ахмад ↔ хүчингүй |
| groupSize 0 / 1 | 0, 1 (мөн -1) | F1/F2: хүчингүй ↔ хүчинтэй бүлэг |
| groupSize 9 / 10 | 9, 10 | F2/F3: хөнгөлөлтгүй ↔ хөнгөлөлттэй |
| weekend | false, true | F4/F5: Boolean-ийн хоёр утга |

## 3. Тестийн төлөвлөгөө

| ID | Дуудлага | Хүлээгдэх үр дүн | EP/BVA эх |
|----|----------|------------------|-----------|
| T1 | basePrice(-1) | IllegalArgumentException | E1, зааг -1/0 |
| T2 | basePrice(0) | 0 | E2, зааг -1/0 |
| T3 | basePrice(5) | 0 | E2, зааг 5/6 |
| T4 | basePrice(6) | 5000 | E3, зааг 5/6 |
| T5 | basePrice(17) | 5000 | E3, зааг 17/18 |
| T6 | basePrice(18) | 10000 | E4, зааг 17/18 |
| T7 | basePrice(64) | 10000 | E4, зааг 64/65 |
| T8 | basePrice(65) | 4000 | E5, зааг 64/65 |
| T9 | basePrice(120) | 4000 | E5, зааг 120/121 |
| T10 | basePrice(121) | IllegalArgumentException | E6, зааг 120/121 |
| T11 | finalPrice(30, false, 1) | 10000 | F2, F4, зааг 0/1 |
| T12 | finalPrice(30, true, 1) | 12000 | F5 |
| T13 | finalPrice(30, false, 9) | 10000 | F2, зааг 9/10 |
| T14 | finalPrice(30, false, 10) | 8500 | F3, зааг 9/10 |
| T15 | finalPrice(30, true, 10) | 10200 | F3 + F5: дараалал (нэмэгдэл → хөнгөлөлт) |
| T16 | finalPrice(12, true, 1) | 6000 | E3 + F5 |
| T17 | finalPrice(70, true, 10) | 4080 | E5 + F3 + F5 |
| T18 | finalPrice(3, true, 10) | 0 | E2 + F3 + F5: үнэгүй хэвээр |
| T19 | finalPrice(6, false, 1) | 5000 | E3 зааг finalPrice-аар дамжин |
| T20 | finalPrice(30, false, 0) | IllegalArgumentException | F1, зааг 0/1 |
| T21 | finalPrice(30, false, -1) | IllegalArgumentException | F1 |
| T22 | finalPrice(-1, false, 1) | IllegalArgumentException | F6 |

T1–T10 нь `basePriceAtBoundaries` / `basePriceOutOfRangeThrows`, T11–T19 нь `finalPriceCombinations`, T20–T21 нь `finalPriceInvalidGroupThrows`, T22 нь `finalPriceInvalidAgeThrows` параметрт тестүүдэд хэрэгжинэ.
