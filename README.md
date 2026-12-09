# RDR Map

Android-карта на 2ГИС Mobile SDK (sdk-map 14.1.0) в стиле карты из Red Dead Redemption 2.

## Что нужно один раз
1. Ключ 2ГИС `dgissdk.key` (бесплатный демо-ключ даёт Platform Manager на dev.2gis.com).
   В GitHub: Settings → Secrets and variables → Actions → New secret, имя `DGIS_KEY_B64`,
   значение — содержимое файла `dgissdk.key`, закодированное в base64.
2. Стиль `rdr2.2gis`: собирается в редакторе стилей 2ГИС (styles.2gis.com), экспортируется
   для Android SDK и кладётся в `app/src/main/assets/rdr2.2gis`.

## Сборка APK
Вкладка Actions → Build APK → Run workflow. Готовый APK скачивается из Artifacts.
