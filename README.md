# KmLocation

GPS trayektoriya kuzatuvchi Android ilova. Foydalanuvchining joylashuvini doimiy kuzatadi, bosib o'tilgan yo'lni xaritada (OpenStreetMap) chizadi, umumiy masofani (km) hisoblaydi va har bir safarni tarixga saqlaydi.

## Imkoniyatlar
- Joriy joylashuvni real vaqtda kuzatish (foreground service orqali, ilova fonda bo'lsa ham ishlaydi)
- Bosib o'tilgan yo'lni xaritada chiziq (polyline) sifatida ko'rsatish
- Umumiy masofani km da hisoblash
- Har bir safarni (trip) sana, masofa va davomiylik bilan saqlash (Room DB)
- Safarlar tarixini ko'rish va tanlangan safarni xaritada qayta ko'rish

## Texnologiyalar
- Kotlin
- OpenStreetMap (osmdroid) — xarita uchun, API kalit shart emas
- FusedLocationProviderClient — aniq va tejamkor joylashuv olish uchun
- Room — mahalliy ma'lumotlar bazasi
- Foreground Service — fonda kuzatuvni davom ettirish uchun

## Ochish va ishga tushirish
1. Android Studio (Hedgehog yoki undan yangi versiya) ni oching
2. "Open" orqali ushbu `KmLocation` papkasini tanlang
3. Android Studio gradle wrapper faylini avtomatik yaratishni so'rasa — "OK" bosing (yoki `gradle wrapper` buyrug'ini terminalda bajaring)
4. Gradle sync tugashini kuting (internet aloqasi kerak — kutubxonalar yuklanadi)
5. Haqiqiy qurilma yoki emulyatorda ishga tushiring (emulyatorda joylashuvni Extended Controls > Location orqali simulyatsiya qiling)

## Ruxsatlar
Ilova birinchi marta "Boshlash" tugmasi bosilganda joylashuv ruxsatlarini so'raydi:
- ACCESS_FINE_LOCATION / ACCESS_COARSE_LOCATION
- Android 13+ da POST_NOTIFICATIONS

Fon rejimida (ilova yopiq bo'lganda ham) kuzatuvni davom ettirish uchun qurilma sozlamalaridan "Ruxsat berish → Doim" (Allow all the time) tanlanishi tavsiya etiladi.

## Keyingi qadamlar (agar kerak bo'lsa)
- Safarni CSV/GPX formatda eksport qilish
- Safar nomini tahrirlash va o'chirish funksiyasi
- Xarita uslubini (dark mode) qo'shish
