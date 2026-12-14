# QurilishMol

Qurilish mollari katalogi uchun Android ilova (Kotlin, Jetpack Compose).
Ilova sayt bilan bir xil dizaynda: saytning o'zini ochadi, shuning uchun admin panelda
(sayt havolasi oxiriga `#admin` qo'shiladi) qilingan har bir o'zgarish ilovada ham ko'rinadi.

APK GitHub Actions orqali avtomatik yig'iladi (Actions > Build APK > Artifacts > qurilishmol-apk).

## Sozlash

- Sayt manzili `app/src/main/java/com/example/qurilishmol/MainActivity.kt` faylidagi `SITE_URL` qatorida turadi.
- Sayt havolasi hammaga ochiq bo'lishi kerak (sahifadagi "Share" orqali), aks holda ilova uni ocha olmaydi.
- Telefon raqamlar ("Qo'ng'iroq qilish") qo'ng'iroq oynasini ochadi, xarita havolasi brauzerda ochiladi.
- Admin panelda rasm yuklash uchun ilova galereyadan rasm tanlashga ruxsat beradi.
- Sahifa o'ng pastdagi yangilash tugmasi (↻) bilan yangilanadi. Ilovaga 30 soniyadan keyin qaytilsa, u o'zi ham yangilanadi.
