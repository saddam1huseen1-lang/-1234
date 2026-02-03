# النظام المحاسبي - تطبيق Android

## 🎯 نظرة عامة
تطبيق Android أصلي (Native) يعمل بشكل مستقل تماماً بدون الحاجة للإنترنت.

## ✨ المميزات
- ✅ يعمل بشكل مكتفي ذاتياً (Offline-First)
- ✅ يدعم حفظ PDF بشكل صحيح
- ✅ يدعم النسخ الاحتياطي واستعادة البيانات
- ✅ يدعم LocalStorage و IndexedDB
- ✅ واجهة عربية كاملة (RTL)
- ✅ يعمل على Android 7.0+ (API 24+)

## 📦 البنية التقنية
- **WebView متقدم** مع دعم كامل لـ HTML5
- **File System API** للتحميلات
- **DownloadManager** لحفظ الملفات
- **FileProvider** لمشاركة الملفات بشكل آمن

## 🔧 كيفية البناء

### الطريقة 1: باستخدام Android Studio (الأسهل)
1. افتح Android Studio
2. اختر **Open an Existing Project**
3. حدد مجلد `accounting-app-android`
4. انتظر حتى يتم تحميل Gradle
5. اختر **Build > Build Bundle(s) / APK(s) > Build APK(s)**
6. ستجد الملف في: `app/build/outputs/apk/debug/app-debug.apk`

### الطريقة 2: عبر سطر الأوامر
```bash
# للويندوز
gradlew.bat assembleDebug

# للينكس/ماك
./gradlew assembleDebug
```

### الطريقة 3: بناء نسخة Release موقّعة
1. أنشئ Keystore:
```bash
keytool -genkey -v -keystore accounting-app.keystore -alias accounting -keyalg RSA -keysize 2048 -validity 10000
```

2. أضف التوقيع في `app/build.gradle`:
```gradle
android {
    signingConfigs {
        release {
            storeFile file("../accounting-app.keystore")
            storePassword "كلمة_المرور"
            keyAlias "accounting"
            keyPassword "كلمة_المرور"
        }
    }
    buildTypes {
        release {
            signingConfig signingConfigs.release
            minifyEnabled true
            shrinkResources true
        }
    }
}
```

3. ابنِ التطبيق:
```bash
./gradlew assembleRelease
```

## 📱 التثبيت
1. انقل ملف APK إلى هاتفك
2. افتح الملف واضغط على "تثبيت"
3. إذا ظهرت رسالة "تثبيت من مصادر غير معروفة"، فعّل الخيار

## 🔒 الأذونات
التطبيق يطلب الأذونات التالية:
- **INTERNET**: للتحقق من التحديثات (اختياري)
- **WRITE_EXTERNAL_STORAGE**: لحفظ PDF والنسخ الاحتياطية
- **READ_EXTERNAL_STORAGE**: لقراءة النسخ الاحتياطية

## 🛠️ الإصلاحات المطبقة

### مشاكل AppsGeyser (تم إصلاحها)
❌ **المشكلة**: إغلاق التطبيق عند حفظ PDF
✅ **الحل**: WebView محسّن مع DownloadListener مخصص

❌ **المشكلة**: عدم دعم IndexedDB
✅ **الحل**: تفعيل DomStorage وDatabase في WebSettings

❌ **المشكلة**: عدم حفظ البيانات
✅ **الحل**: LocalStorage و IndexedDB ممكّنان بالكامل

### مشاكل Median (تم إصلاحها)
❌ **المشكلة**: يعتمد على الإنترنت
✅ **الحل**: جميع الملفات محملة داخل التطبيق (assets)

## 📂 بنية المشروع
```
accounting-app-android/
├── app/
│   ├── src/main/
│   │   ├── java/com/accounting/app/
│   │   │   └── MainActivity.java      # الكود الرئيسي
│   │   ├── res/                       # الموارد
│   │   │   ├── layout/               # واجهات XML
│   │   │   ├── values/               # الألوان والنصوص
│   │   │   └── xml/                  # إعدادات
│   │   ├── assets/                   # تطبيق الويب الكامل
│   │   │   ├── index.html
│   │   │   ├── script.js
│   │   │   ├── style.css
│   │   │   └── js/                   # المكتبات
│   │   └── AndroidManifest.xml
│   └── build.gradle
├── build.gradle
└── settings.gradle
```

## 🚀 التحسينات

### WebView متقدم
- **JavaScript مفعّل** بالكامل
- **DomStorage** لـ LocalStorage
- **Database** لـ IndexedDB
- **File Access** لقراءة الملفات المحلية
- **Mixed Content** مسموح (للمكتبات)

### معالج التحميلات
- دعم **Data URLs** (لـ PDF المولّد من jsPDF)
- دعم **Blob URLs**
- حفظ تلقائي في مجلد Downloads
- إشعارات التحميل

### الأداء
- **Hardware Acceleration** مفعّل
- **Large Heap** للتطبيقات الكبيرة
- **Cache** محسّن

## 🐛 استكشاف الأخطاء

### التطبيق لا يفتح
- تأكد من أن إصدار Android 7.0 أو أحدث
- امسح cache التطبيق

### لا يمكن حفظ الملفات
- تحقق من أذونات التخزين
- افتح الإعدادات > التطبيقات > النظام المحاسبي > الأذونات

### البيانات لا تُحفظ
- تأكد من عدم مسح cache التطبيق
- لا تستخدم "تنظيف الذاكرة" القوي

## 📧 الدعم
إذا واجهت أي مشكلة، يرجى التواصل عبر:
- فتح Issue على GitHub
- أو التواصل المباشر

## 📄 الترخيص
هذا المشروع مفتوح المصدر.

---
**تم التطوير بواسطة:** فريق التطوير
**الإصدار:** 1.0.0
**آخر تحديث:** 2026-02-03
