# FluxKey

**لوحة مفاتيح Android لتقليل استنتاج النص المكتوب من حركة الأصابع المصوّرة.**

FluxKey مشروع لوحة إدخال أصلية لنظام Android (IME). المبدأ الأساسي هو إعادة توزيع مفاتيح الأحرف والأرقام عشوائياً عند كل مرة تظهر فيها لوحة المفاتيح، بحيث لا يستطيع المراقب الذي يرى حركة الأصابع فقط افتراض أن كل موضع على الشاشة يقابل دائماً الحرف نفسه.

> **حدود الحماية:** يستهدف FluxKey تقليل هجمات استنتاج الكتابة من حركة الأصابع عندما لا يستطيع المهاجم قراءة تخطيط لوحة المفاتيح الحالي. إذا كانت الشاشة ومفاتيحها ظاهرة بوضوح في الفيديو، أو كان الجهاز/نظام التشغيل مخترقاً، فإن تغيير الترتيب وحده لا يمنع الهجوم. لا نصف المنتج بأنه حماية مطلقة أو مانع شامل لتسجيل المفاتيح.

## حالة المشروع

المستودع بدأ بملف README فقط. هذا الفرع يؤسس تعريف المنتج، ونموذج التهديد، والمعمارية، وخطة التنفيذ والاختبار. لم يبدأ تنفيذ التطبيق بعد.

## القرارات الأساسية

- **المنصة الأولى:** Android فقط.
- **نوع التطبيق:** لوحة مفاتيح نظامية عبر InputMethodService، وليست نافذة عائمة أو لوحة داخل تطبيق واحد.
- **اللغة الأساسية:** Kotlin.
- **المبدأ الأمني:** ترتيب جديد باستخدام مولّد عشوائي آمن تشفيرياً في كل مرة تظهر فيها لوحة المفاتيح.
- **الخصوصية:** دون حسابات أو خادم أو تحليلات أو إعلانات أو جمع للنص المدخل. لا تُطلب صلاحية الإنترنت في الإصدار الأول.
- **المحتوى الأول:** لوحة رقمية عشوائية ولوحة نصية عربية/فرنسية/إنجليزية، مع تعطيل التنبؤ والتعلم الشخصي داخل FluxKey.

## خريطة الوثائق

| الوثيقة | الغرض |
|---|---|
| [ملخص المنتج](docs/PRODUCT_BRIEF.md) | المشكلة، المستخدمون، النطاق، مبادئ UX ومعايير النجاح |
| [نموذج التهديد](docs/THREAT_MODEL.md) | ما الذي نحميه، من المهاجم، وحدود الحماية |
| [المعمارية](docs/ARCHITECTURE.md) | مكونات التطبيق، تدفق الإدخال، دورة حياة IME ومحرك التبديل |
| [الأمن والخصوصية](docs/SECURITY_PRIVACY.md) | ضوابط البيانات والصلاحيات والسجلات وسلسلة التوريد |
| [خارطة الطريق](docs/ROADMAP.md) | المراحل وبوابات القبول وترتيب التنفيذ |
| [استراتيجية الاختبار](docs/TEST_STRATEGY.md) | الاختبارات الوظيفية والأمنية وتجارب قياس مقاومة الاستدلال |
| [دليل التطوير](docs/DEVELOPMENT.md) | بنية الشفرة، قواعد المساهمات وضوابط الوكلاء البرمجيين |
| [قائمة الإصدار](docs/RELEASE_CHECKLIST.md) | شروط الإطلاق والتوزيع |
| [ADR-0001](docs/decisions/ADR-0001-ANDROID-KOTLIN-IME.md) | قرار المنصة والتقنيات |
| [ADR-0002](docs/decisions/ADR-0002-SESSION-RANDOMIZATION.md) | قرار التبديل العشوائي لكل جلسة |

## الشكل المعماري المختصر

~~~text
Android System
    |
    v
FluxKeyInputMethodService
    |
    +--> InputProfileResolver
    |
    +--> KeyboardSessionCoordinator
    |       |
    |       +--> Secure LayoutGenerator (SecureRandom + Fisher-Yates)
    |       +--> KeyboardLayoutCatalog (Arabic / French AZERTY / English QWERTY)
    |
    +--> KeyboardRenderer
    |
    +--> InputDispatcher
             |
             v
       Android InputConnection
             |
             v
       Target application
~~~

يجب أن تبقى طبقة توليد الترتيب مستقلة عن الواجهة، وأن تظل طبقة الإدخال محدودة في إرسال ضغطات المفاتيح المقصودة. لا تحتاج FluxKey إلى قراءة النص الموجود في الحقل كي تعمل.

## مصادر تقنية مرجعية

- [Android: Create an input method](https://developer.android.com/develop/ui/views/touch-and-input/creating-input-method)
- [Android: InputMethodService API](https://developer.android.com/reference/android/inputmethodservice/InputMethodService)
- [Android: SecureRandom API](https://developer.android.com/reference/java/security/SecureRandom)
- [Android security checklist](https://developer.android.com/privacy-and-security/security-tips)
- [Towards a General Video-based Keystroke Inference Attack — USENIX Security 2023](https://www.usenix.org/conference/usenixsecurity23/technical-sessions)
- [EyeTell — IEEE Symposium on Security and Privacy 2018](https://doi.org/10.1109/SP.2018.00010)

## قاعدة غير قابلة للتفاوض

أي ميزة تتطلب تسجيل ما يكتبه المستخدم، أو قراءة النص المحيط بالمؤشر، أو إرسال بيانات الكتابة إلى جهة خارجية، أو إضافة صلاحية غير ضرورية، يجب رفضها ما لم يثبت أنها ضرورية ويُعتمد لها قرار أمني صريح. لا تدخل أي من هذه القدرات في نطاق المنتج الحالي.
