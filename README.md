# Лаб 11: Mutation testing — PIT-ээр тестийн чанараа хэмжих

- **Овог нэр:** Э.Номинзул
- **Оюутны код:** `<ОЮУТНЫ_КОД>`
- **Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)

### Орчин (бүтэн гаралт: [`results/env.txt`](results/env.txt))

```
$ java -version
openjdk version "17.0.13" 2024-10-15
OpenJDK Runtime Environment Temurin-17.0.13+11 (build 17.0.13+11)
OpenJDK 64-Bit Server VM Temurin-17.0.13+11 (build 17.0.13+11, mixed mode, sharing)

$ mvn -version
Apache Maven 3.9.9 (8e8579a9e76f7d015ee5ec7bfcdc97d260186937)
Java version: 17.0.13, vendor: Eclipse Adoptium
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

### Ажиллуулах

```bash
mvn clean verify                                              # тест + JaCoCo (target/site/jacoco/index.html)
mvn test-compile org.pitest:pitest-maven:mutationCoverage     # PIT (target/pit-reports/index.html)
```

`src/main` доторх код Starter commit-оос хойш **өөрчлөгдөөгүй** — зөвхөн `src/test` засагдсан.

---

## 1. Эхний хэмжилт (Starter тестүүд)

Нотолгоо: [`results/mvn-verify-start.txt`](results/mvn-verify-start.txt), [`results/jacoco-start.csv`](results/jacoco-start.csv), [`results/pit-start.txt`](results/pit-start.txt)

**JaCoCo:** Line **25/25 (100%)**, Branch **38/41** (3 branch missed — бүгд `scholarship()`-д).

![JaCoCo start](images/jacoco-start.png)

**PIT (STRONGER):**

```
>> Line Coverage (for mutated classes only): 25/25 (100%)
>> Generated 63 mutations Killed 17 (27%)
>> Mutations with no coverage 0. Test strength 27%
```

![PIT start](images/pit-start.png)

**Ажиглалт:** Line coverage 100% боловч mutation coverage ердөө 27% (63-аас 17) байна — тестүүд код бүрийг *ажиллуулж* байгаа ч үр дүнг нь бараг *шалгахгүй* байна гэсэн үг. `assertNotNull`, `assertTrue(0 <= x <= 100)` маягийн сул assertion нь буруу утга буцаасан ч тэнцдэг тул 46 мутант амьд үлдсэн. Өөрөөр хэлбэл хамралт нь "аль мөр ажилласан"-ыг, mutation score нь "алдаа гарвал тест барих уу"-г хэмждэг.

---

## A. Амьд мутантуудын ангилал (Starter дээр 46 SURVIVED)

PIT-ийн мөр бүрийн тайлан (улаан = SURVIVED, ногоон = KILLED):

![PIT start detail](images/pit-start-detail.png)

| Мөр | Мутаци (PIT-ийн тайлбар) | Тоо | Ангилал | Үндэслэл | Арга хэмжээ |
|---|---|---|---|---|---|
| 20 | changed conditional boundary (`score < 0` → `<= 0`, `score > 100` → `>= 100`) | 2 | Тест дутуу | 0 ба 100 оноо зөв дүн буцаах ёстой байтал мутант exception шиднэ — зан төлөв өөрчлөгддөг ч 0, 100-г тестлээгүй. | B2: `letterGrade(0)="F"`, `letterGrade(100)="A"` |
| 23, 24, 25, 26 | changed conditional boundary (`>= 90/80/70/60` → `>`) | 4 | Тест дутуу | 90, 80, 70, 60 яг заагт дүн нэг шат буурна — зан төлөв өөрчлөгддөг ч заагийн утга тестлэгдээгүй. | B2: 90/89.99, 80/79.99, 70/69.99, 60/59.99 |
| 23, 24, 25, 26 | removed conditional — replaced comparison check with true / with false | 8 | Тест дутуу (сул assertion) | Буруу үсгэн дүн буцаадаг ч `assertNotNull` ямар ч String-ийг зөвшөөрнө. | B1: `assertEquals("A", …)` гэх мэт яг утга |
| 23–27 | replaced return value with "" for `letterGrade` | 5 | Тест дутуу (сул assertion) | `""` нь null биш тул `assertNotNull` тэнцэнэ, гэхдээ спецификацид "A".."F" байх ёстой. | B1: яг үсгэн дүнгийн assertEquals |
| 36 | Changed switch default to be first case | 1 | Тест дутуу (сул assertion) | Голчийн утга өөрчлөгдөнө, гэвч `0 ≤ g ≤ 4` муж шалгалт үүнийг барихгүй. | B1: `gpa({40}) == 0.0` яг утга |
| 38, 40 | Replaced double addition with subtraction (`total += 3`, `total += 1`) | 2 | Тест дутуу (сул assertion) | B, D дүн хасах утга өгч голч өөрчлөгдөнө, гэвч муж шалгалт тэнцэнэ (жишээ нь (4−3)/2 = 0.5 ∈ [0,4]). | B1: `gpa({95,85}) == 3.5`, `gpa({75,65}) == 1.5` |
| 44 | replaced double return with 0.0d for `gpa` | 1 | Тест дутуу (сул assertion) | 0.0 нь [0,4] мужид багтдаг тул барихгүй. | B1: яг голчийн assertEquals |
| 48 | changed conditional boundary (`gpa < 0` → `<= 0`, `credits < 0` → `<= 0`) | 2 | Тест дутуу | gpa = 0 эсвэл credits = 0 хүчинтэй оролт байтал мутант exception шиднэ; эдгээр хязгаарыг тестлээгүй. | B2: `scholarship(0.0, 0, false) = 0`, `scholarship(3.0, 0, false) = 50` |
| 48 | removed conditional — replaced comparison check with true | 1 | Тест дутуу | Оролтын шалгалтын нэг нөхцөл унтарч хязгаараас гадуурх утга (сөрөг gpa) exception шидэхгүй болно; сөрөг gpa-гийн тест байгаагүй. | B2: `scholarship(-0.01, 10)` шиднэ |
| 51 | removed conditional — replaced equality check with true / with false (`hasViolation`) | 2 | Тест дутуу (сул assertion) | "Үргэлж 0" эсвэл "зөрчлийг үл тоох" болж өөрчлөгдөнө, гэвч 0..100 муж шалгалт хоёуланг нь зөвшөөрнө. | B1: `scholarship(4.0, 20, true) == 0` + `scholarship(3.9,16,false) == 100` |
| 52 | changed conditional boundary (`gpa >= 3.8` → `>`, `credits >= 15` → `>`) | 2 | Тест дутуу | 3.8/15 яг заагт 100 биш 70 буцаана — заагийн тест байхгүй. | B2: (3.8,15)=100, (3.79,15)=70, (3.8,14)=70 |
| 52 | removed conditional — replaced comparison check with true (×2) / with false (×2) | 4 | Тест дутуу | `&&`-ийн нэг талыг тогтмол болгоход өөр хувь буцаана; "нэг нөхцөл л үнэн" хослол тестлэгдээгүй, assertion сул. | B1 + B2: (3.5,16)=70, (3.9,13)=70 |
| 52 | replaced int return with 0 for `scholarship` | 1 | Тест дутуу (сул assertion) | 100-ийн оронд 0 буцаах нь 0..100 мужид багтана. | B1: `assertEquals(100, …)` |
| 53 | changed conditional boundary (`gpa >= 3.4` → `>`, `credits >= 12` → `>`) | 2 | Тест дутуу | 3.4/12 заагт 70 биш 50 буцаана. | B2: (3.4,12)=70, (3.39,12)=50, (3.4,11)=50 |
| 53 | removed conditional — replaced comparison check with true (×2) / with false (×2) | 4 | Тест дутуу | `&&`-ийн нэг тал тогтмол болж 70/50 солигдоно; хослол тестлэгдээгүй. | B1 + B2: (3.1,13)=50, (3.5,5)=50 |
| 53 | replaced int return with 0 | 1 | Тест дутуу (сул assertion) | 70-ийн оронд 0 нь мужид багтана. | B1: `assertEquals(70, …)` |
| 54 | changed conditional boundary (`gpa >= 3.0` → `>`) | 1 | Тест дутуу | gpa = 3.0 үед 50 биш 0 буцаана. | B2: (3.0,0)=50, (2.99,20)=0 |
| 54 | removed conditional — replaced comparison check with true / with false | 2 | Тест дутуу (сул assertion) | 50/0 солигдоно, муж шалгалт барихгүй. | B1: яг хувийн assertEquals |
| 54 | replaced int return with 0 | 1 | Тест дутуу (сул assertion) | 50-ийн оронд 0 нь мужид багтана. | B1: `assertEquals(50, …)` |
| | **Нийт** | **46** | **46 тест дутуу, 0 equivalent** | | |

**Equivalent мутант:** Энэ 63 мутантаас нэг нь ч equivalent биш — бүгдийг нь доорх B хэсгийн тестээр алж чадсан нь (63/63) үүнийг баталж байна. Жишээ нь 36-р мөрийн `switch` мутантыг эхэндээ equivalent гэж сэжиглэж болох байсан ч `gpa({40}) == 0.0` гэсэн яг утгын шалгалт түүнийг алсан.

---

## B. Тестүүдийг хүчтэй болгох

### B1 — Assertion-уудыг яг утгын болгосон

Оролтууд нь Starter-тай **ижил**, зөвхөн шалгалт өөрчлөгдсөн:

| Өмнө (сул) | Дараа (хүчтэй) |
|---|---|
| `assertNotNull(calc.letterGrade(95))` | `assertEquals("A", calc.letterGrade(95))` (B, C, D, F мөн адил) |
| `assertTrue(g1 >= 0 && g1 <= 4)` | `assertEquals(3.5, calc.gpa({95, 85}), 1e-9)`, `1.5`, `0.0` |
| `assertTrue(s1 >= 0 && s1 <= 100)` | `assertEquals(100, …)`, `70`, `50`, `0`, `0` |

```
>> Generated 63 mutations Killed 45 (71%)      (results/pit-B1.txt)
```

![PIT B1](images/pit-B1.png)

B1-ийн дараа үлдсэн 18 мутант бүгд **зааг утга** (boundary) болон `&&`-ийн **нэг талыг** тогтмол болгосон мутантууд — оролт нь заагаас хол байсан тул яг утга шалгасан ч барихгүй.
