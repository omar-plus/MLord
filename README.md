# MLord

قارئ مانجا عربي لأندرويد، مبني بـ Kotlin وJetpack Compose وMaterial 3.

هذه المرحلة الأولى: واجهات كاملة تعمل ببيانات تجريبية، بلا شبكة وبلا قراءة فعلية.

## المتطلبات

- JDK 17
- Android SDK: منصة `android-37.1` وأدوات البناء `36.0.0`
- Gradle Wrapper 9.6.0 (مضمّن)

## البناء

```bash
./gradlew assembleDebug        # APK للتجربة
./gradlew testDebugUnitTest    # اختبارات الوحدة
./gradlew lintDebug            # فحص lint
./gradlew assembleRelease      # APK إصدار مع R8
```

## البنية

```
:app                  نقطة البداية، التنقل، شاشة القارئ المؤقتة
:core:designsystem    الثيم والخطوط والمسافات والمكونات المشتركة
:core:common          أدوات التنسيق (التواريخ)
:domain               Kotlin خالص: النماذج وواجهات المستودعات
:data                 تنفيذ وهمي للمستودعات + DataStore للإعدادات
:feature:history      السجل
:feature:library      مكتبتي
:feature:feed         الموجز
:feature:settings     الإعدادات
:feature:details      تفاصيل المانجا
:feature:search       البحث
```

- MVVM مع تدفق أحادي الاتجاه وحالة `UiState` لكل شاشة.
- لا تعتمد أي وحدة `feature` على وحدة `feature` أخرى.
- الواجهات لا تعرف التنفيذ الوهمي: استبدال `:data` لا يغيّر الشاشات.

## الثيم واللغة

- اللون الأساسي مستخرج من شعار التطبيق (`#05D4CE`) ويُستخدم كلون تمييز فقط.
- ثلاثة أوضاع: فاتح، داكن، أسود (AMOLED)، وخيار «حسب النظام». لا يوجد Dynamic Color.
- خط IBM Plex Sans Arabic مضمّن داخل التطبيق.
- العربية هي اللغة الافتراضية، والإنجليزية متاحة. كل النصوص في `strings.xml`.
- حجم الخط بأربع درجات يغيّر كل الواجهة فوراً.

## الإعدادات

كل إعدادات العرضتُحفظ في DataStore وتبقى بعد إغلاق التطبيق.

## GitHub Actions

`.github/workflows/android.yml` يشغّل الاختبارات وlint ويبني APK للتجربة وAPK للإصدار ثم يرفعهما كـ Artifact.

### توقيع الإصدار

لا يُرفع keystore ولا أي سر إلى المستودع. الخطوات:

1. أنشئ مفتاحاً محلياً:
   ```bash
   keytool -genkeypair -v -keystore mlord-release.keystore -alias mlord \
     -keyalg RSA -keysize 2048 -validity 10000
   ```
2. حوّل الملف إلى Base64:
   ```bash
   base64 -w 0 mlord-release.keystore > keystore.b64
   ```
3. أضف في GitHub: Settings → Secrets and variables → Actions:
   - `MLORD_KEYSTORE_BASE64` محتوى ملف `keystore.b64`
   - `MLORD_KEYSTORE_PASSWORD` كلمة مرور الـ keystore
   - `MLORD_KEY_ALIAS` الاسم المستعار (`mlord`)
   - `MLORD_KEY_PASSWORD` كلمة مرور المفتاح
4. احذف الملفات المحلية `mlord-release.keystore` و`keystore.b64` بعد الرفع.

بدون هذه الأسرار يبقى البناء ناجحاً لكن APK الإصدار غير موقّع. R8 يعمل في الحالتين.

## خارج هذه المرحلة

محرك المصادر والإضافات، الشبكة الحقيقية، Room، القارئ الكامل، التنزيلات، الحسابات، Firebase.
