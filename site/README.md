# QurilishMol sayti

Qurilish mollari katalogi va admin panel (GitHub Pages uchun).

- `index.html`: sayt va admin panel (admin: sayt manzili oxiriga `#admin`)
- `data.json`: mahsulotlar, do'kon ma'lumoti, login (admin panel shu faylni yangilaydi)
- `img/`: admin panel yuklagan rasmlar

## Joylash
1. GitHub'da Public repo oching (masalan `qurilishmol`) va shu papkadagi hamma fayllarni yuklang.
2. Settings > Pages > Build and deployment: Source "Deploy from a branch", Branch `main`, `/ (root)`.
3. Sayt manzili: `https://FOYDALANUVCHI.github.io/qurilishmol/`

## Admin panelda saqlash uchun GitHub kaliti
GitHub > Settings > Developer settings > Personal access tokens > Fine-grained tokens > Generate new token.
Faqat shu repoga ruxsat bering, Permissions > Contents: Read and write. Kalitni admin panelning "GitHub ulanishi" bo'limiga yozing.
Kalitni hech kimga bermang.
