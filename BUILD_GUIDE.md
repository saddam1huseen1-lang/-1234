# 📱 دليل بناء التطبيق - خطوة بخطوة

## 🎯 المتطلبات الأساسية

### 1. تثبيت Android Studio
1. حمّل Android Studio من: https://developer.android.com/studio
2. ثبّت البرنامج (الحجم حوالي 1 GB)
3. عند أول تشغيل، اتبع معالج الإعداد لتحميل Android SDK

### 2. تثبيت Java Development Kit (JDK)
- Android Studio يأتي مع JDK مدمج
- أو يمكنك تحميل JDK 17 من: https://adoptium.net/

---

## 🔨 طريقة البناء 1: Android Studio (الأسهل - مُوصى بها)

### الخطوة 1: فتح المشروع
1. افتح Android Studio
2. اختر **File > Open**
3. تصفح إلى مجلد `accounting-app-android`
4. اضغط **OK**

### الخطوة 2: انتظار Gradle Sync
- سيبدأ Android Studio بتحميل المكتبات تلقائياً
- انتظر حتى ترى رسالة "Gradle sync finished" في الأسفل
- قد يستغرق هذا 5-10 دقائق في أول مرة

### الخطوة 3: بناء APK للتجربة (Debug)
1. اذهب إلى: **Build > Build Bundle(s) / APK(s) > Build APK(s)**
2. انتظر حتى ترى إشعار "APK(s) generated successfully"
3. اضغط على **locate** لفتح مجلد الملف
4. ستجد الملف في: `app/build/outputs/apk/debug/app-debug.apk`

### الخطوة 4: بناء APK موقّع (Release)
لتطبيق احترافي جاهز للنشر:

#### 4.1 إنشاء Keystore
1. اذهب إلى: **Build > Generate Signed Bundle / APK**
2. اختر **APK** ثم **Next**
3. اضغط **Create new...** لإنشاء keystore جديد
4. املأ البيانات:
   - **Key store path**: اختر مكان حفظ الملف (مثلاً: `accounting-app.jks`)
   - **Password**: كلمة مرور قوية (احتفظ بها!)
   - **Alias**: `accounting`
   - **Password**: نفس كلمة المرور أعلاه
   - **Validity**: 25 (سنة)
   - **Certificate**: املأ البيانات (اسمك، المنظمة، إلخ)
5. اضغط **OK**

#### 4.2 توقيع وبناء APK
1. بعد إنشاء Keystore، ستعود للشاشة السابقة
2. اختر **release** في Build Variants
3. اضغط **Next** ثم **Finish**
4. ستجد الملف في: `app/build/outputs/apk/release/app-release.apk`

---

## ⚙️ طريقة البناء 2: سطر الأوامر (للمتقدمين)

### على Windows:

#### بناء Debug APK:
```cmd
cd accounting-app-android
gradlew.bat assembleDebug
```

#### بناء Release APK:
أولاً، أنشئ keystore:
```cmd
keytool -genkey -v -keystore accounting-app.jks -alias accounting -keyalg RSA -keysize 2048 -validity 10000
```

ثم عدّل ملف `app/build.gradle` وأضف:
```gradle
android {
    signingConfigs {
        release {
            storeFile file("../accounting-app.jks")
            storePassword "كلمة_المرور_هنا"
            keyAlias "accounting"
            keyPassword "كلمة_المرور_هنا"
        }
    }
    buildTypes {
        release {
            signingConfig signingConfigs.release
        }
    }
}
```

ثم ابنِ:
```cmd
gradlew.bat assembleRelease
```

### على Linux/Mac:

#### بناء Debug APK:
```bash
cd accounting-app-android
./gradlew assembleDebug
```

#### بناء Release APK:
```bash
# إنشاء keystore
keytool -genkey -v -keystore accounting-app.jks -alias accounting -keyalg RSA -keysize 2048 -validity 10000

# البناء
./gradlew assembleRelease
```

---

## 📦 مواقع ملفات APK

### Debug APK:
```
app/build/outputs/apk/debug/app-debug.apk
```

### Release APK:
```
app/build/outputs/apk/release/app-release.apk
```

---

## 📱 تثبيت APK على الهاتف

### الطريقة 1: USB (الأسرع)
1. فعّل "وضع المطور" على هاتفك:
   - الإعدادات > حول الهاتف
   - اضغط على "رقم الإصدار" 7 مرات
2. فعّل "تصحيح USB":
   - الإعدادات > خيارات المطور > تصحيح USB
3. صِل الهاتف بالكمبيوتر عبر USB
4. في Android Studio: **Run > Run 'app'**

### الطريقة 2: نقل الملف
1. انسخ ملف APK إلى هاتفك (عبر USB أو سحابة)
2. افتح مدير الملفات على الهاتف
3. اضغط على ملف APK
4. إذا ظهرت رسالة "تثبيت من مصادر غير معروفة":
   - اذهب إلى الإعدادات وفعّل "السماح من هذا المصدر"
5. اضغط "تثبيت"

---

## 🎨 تخصيص التطبيق

### تغيير الأيقونة:
1. ضع ملفات الأيقونة في:
   - `app/src/main/res/mipmap-hdpi/ic_launcher.png` (72x72)
   - `app/src/main/res/mipmap-mdpi/ic_launcher.png` (48x48)
   - `app/src/main/res/mipmap-xhdpi/ic_launcher.png` (96x96)
   - `app/src/main/res/mipmap-xxhdpi/ic_launcher.png` (144x144)
   - `app/src/main/res/mipmap-xxxhdpi/ic_launcher.png` (192x192)

### تغيير اسم التطبيق:
عدّل `app/src/main/res/values/strings.xml`:
```xml
<string name="app_name">اسم_جديد_هنا</string>
```

### تغيير اللون الأساسي:
عدّل `app/src/main/res/values/themes.xml`:
```xml
<item name="colorPrimary">#اللون_الجديد</item>
```

---

## 🐛 حل المشاكل الشائعة

### مشكلة: "SDK not found"
**الحل:**
1. افتح Android Studio
2. اذهب إلى: **Tools > SDK Manager**
3. ثبّت Android SDK Platform 34
4. ثبّت Android SDK Build-Tools

### مشكلة: "Gradle sync failed"
**الحل:**
1. تحقق من اتصال الإنترنت
2. في Android Studio: **File > Invalidate Caches / Restart**
3. احذف مجلد `.gradle` وأعد المحاولة

### مشكلة: "Java version incompatible"
**الحل:**
1. في Android Studio: **File > Project Structure**
2. اختر JDK 17 في **Gradle JDK**

### مشكلة: التطبيق يغلق عند الفتح
**الحل:**
1. تحقق من أن إصدار Android 7.0+ (API 24+)
2. اقرأ اللوجات: `adb logcat`

### مشكلة: لا يمكن حفظ الملفات
**الحل:**
1. تأكد من منح إذن التخزين عند أول فتح
2. إعدادات > التطبيقات > النظام المحاسبي > الأذونات > التخزين

---

## 📊 معلومات الأداء

- **حجم APK**: ~5-8 MB (بعد التحسين)
- **الحد الأدنى من Android**: 7.0 (API 24)
- **الهدف**: Android 14 (API 34)
- **الأذونات المطلوبة**: التخزين فقط

---

## 🎯 الخطوات التالية (اختياري)

### رفع التطبيق على Google Play:
1. سجّل حساب مطور في: https://play.google.com/console
2. ادفع رسوم لمرة واحدة (25 دولار)
3. أنشئ تطبيق جديد
4. ارفع ملف APK الموقّع (Release)
5. املأ بيانات المتجر (وصف، صور، إلخ)
6. انشر التطبيق

### تحسينات إضافية:
- تحويل إلى **Android App Bundle (AAB)** لتقليل الحجم
- إضافة **Firebase Analytics** لتتبع الاستخدام
- إضافة **Crashlytics** لمراقبة الأخطاء
- تفعيل **ProGuard** لتصغير الكود

---

## 📞 الدعم الفني

إذا واجهت أي مشكلة:
1. اقرأ ملف `README.md` أولاً
2. تحقق من قسم "حل المشاكل الشائعة" أعلاه
3. ابحث في Google عن رسالة الخطأ
4. اسأل في منتديات Android Developers

---

## ✅ قائمة التحقق النهائية

قبل نشر التطبيق، تأكد من:
- [ ] التطبيق يعمل بشكل صحيح على جهاز حقيقي
- [ ] حفظ PDF يعمل
- [ ] النسخ الاحتياطي واستعادة البيانات تعمل
- [ ] جميع الميزات تعمل بدون إنترنت
- [ ] الأيقونة واضحة وجميلة
- [ ] اسم التطبيق صحيح
- [ ] تم توقيع APK بـ keystore (للإصدار Release)
- [ ] تم اختبار التطبيق على أكثر من جهاز

---

**🎉 مبروك! الآن لديك تطبيق Android احترافي ومكتفي ذاتياً!**
