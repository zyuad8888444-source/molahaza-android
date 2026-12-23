# ملاحظة (Molahaza)

تطبيق أندرويد بسيط للملاحظات (عربي) — إضافة/تعديل/حذف/بحث، حفظ محلي داخل الجهاز (JSON).

## البناء محليًا
```bash
export ANDROID_HOME=/path/to/android-sdk
echo "sdk.dir=$ANDROID_HOME" > local.properties
./gradlew :app:assembleDebug
```
الخرج: `app/build/outputs/apk/debug/app-debug.apk`

## البناء عبر GitHub Actions
الـ workflow في `.github/workflows/build-apk.yml` يبني APK debug ويرفعه كـ Artifact.

## المزايا
- إضافة/تعديل/حذف ملاحظات
- بحث فوري
- تخزين محلي بدون صلاحيات إنترنت
- واجهة عربية بسيطة (Material 3)
