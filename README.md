# FluxKey

**لوحة مفاتيح Android لتقليل استنتاج النص المكتوب من حركة الأصابع المصوّرة.**

FluxKey هو مشروع لوحة إدخال نظامية (IME) تغيّر مواقع مفاتيح الأحرف والأرقام عند كل فتح للوحة، بهدف تقليل قابلية استنتاج النص من حركة الأصابع عندما لا يستطيع المراقب قراءة تخطيط اللوحة الحالي.

> **حدود الحماية:** تغيير الترتيب لا يحمي إذا كانت الشاشة ومفاتيحها واضحة في الفيديو، ولا يحمي جهازاً أو نظام تشغيل مخترقاً، ولا يمنع كل قنوات الاستدلال البصري أو السلوكي. لا نقدم وعداً بالحماية المطلقة.

## حالة المشروع

- **Foundation:** موثق في Pull Request #1.
- **Android IME Spike:** نُفذ هيكله الأولي في Pull Request #2.
- **التحقق:** نجح CI في Run #11 وأنتج APK تجريبياً؛ اختبار جهاز Android فعلي ما زال مطلوباً، لذلك لم تُغلق المرحلة الأولى بعد.
- **الإصدار الحالي:** نموذج اختبار حرف واحد، وليس لوحة المفاتيح العشوائية النهائية.

## الروابط

- [خطة التأسيس ومعمارية المنتج — PR #1](https://github.com/younestech31/FluxKey/pull/1)
- [Android IME Spike — PR #2](https://github.com/younestech31/FluxKey/pull/2)
- [خطة التنفيذ في Linear](https://linear.app/younesrahal/project/fluxkey-dd2d833bdeea)
- [توثيق المرحلة الأولى](docs/PHASE_1_IME_SPIKE.md)

## القرارات التقنية

- Android أولاً، باستخدام Kotlin.
- لوحة نظامية أصلية عبر InputMethodService، وليست نافذة Overlay أو WebView.
- إرسال المفاتيح إلى التطبيق المستهدف عبر InputConnection.
- توليد الترتيب لاحقاً بواسطة SecureRandom وFisher–Yates.
- ترتيب جديد في كل جلسة ظهور، مع ثباته أثناء الجلسة.
- لا صلاحية INTERNET، ولا حسابات أو تحليلات أو إعلانات أو سجل كتابة أو تعلم شخصي.

## خريطة الوثائق

| الوثيقة | الغرض |
|---|---|
| [PRODUCT_BRIEF](docs/PRODUCT_BRIEF.md) | تعريف المنتج والنطاق والمتطلبات |
| [THREAT_MODEL](docs/THREAT_MODEL.md) | نموذج التهديد وحدود الحماية |
| [ARCHITECTURE](docs/ARCHITECTURE.md) | المعمارية وتدفق الإدخال |
| [SECURITY_PRIVACY](docs/SECURITY_PRIVACY.md) | الأمن والخصوصية والصلاحيات |
| [ROADMAP](docs/ROADMAP.md) | مراحل التنفيذ وبوابات القبول |
| [TEST_STRATEGY](docs/TEST_STRATEGY.md) | الاختبارات والتقييم الأمني |
| [DEVELOPMENT](docs/DEVELOPMENT.md) | إعداد بيئة التطوير وقواعد المساهمة |
| [PHASE_1_IME_SPIKE](docs/PHASE_1_IME_SPIKE.md) | طريقة بناء واختبار النموذج الأولي |
| [RELEASE_CHECKLIST](docs/RELEASE_CHECKLIST.md) | شروط الإصدار |
| [AGENTS](AGENTS.md) | تعليمات وكلاء البرمجة |

## بنية المرحلة الأولى

~~~text
Android System
  -> FluxKeyInputMethodService
  -> temporary F test key
  -> InputConnection.commitText
  -> focused host field
~~~

النموذج الحالي يثبت مسار التسجيل والإدخال فقط. محرك التبديل العشوائي واللوحات العربية/الفرنسية/الإنجليزية تأتي في مراحل لاحقة.

## إعداد البناء الحالي

| المكون | الإصدار |
|---|---|
| Android Gradle Plugin | 9.4.0 |
| Gradle | 9.6.0 |
| JDK | 17 |
| compileSdk / targetSdk | 37 |
| minSdk | 26 (مقترح مؤقتاً) |

لا تدمج مرحلة أو تعلن نجاحها دون تحقق CI واختبار القبول المحدد في Linear وملفات التوثيق.
