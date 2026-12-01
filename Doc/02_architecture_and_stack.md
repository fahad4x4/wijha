# وجهة (Wijha): المعمارية والتقنيات

## اللغة والواجهة
- Kotlin.
- Jetpack Compose مع Material 3.
- Navigation Compose، وتعريف كل المسارات في ملف واحد.
- قراءة الحالة عبر `collectAsStateWithLifecycle`.

## البنية (MVVM + Unidirectional Data Flow)
- الحالة تنزل من ViewModel إلى الواجهة، والأحداث ترتفع من الواجهة.
- كل شاشة لها ViewModel خاص بها، والشاشة لا تحسب شيئاً.
- الواجهات (interfaces) للمصادر: `LocationSource`، `CompassSource`، `LocationRepository`، `SettingsRepository`.

## طبقات المشروع
- **core:** الحسابات الهندسية (Haversine، الزاوية، التطبيع)، نماذج البيانات، التحقق من الإحداثيات، الثوابت.
- **data:** الموقع، البوصلة، Room، DataStore، قراءة وكتابة JSON.
- **service:** الخدمة الأمامية، رقيقة، تشغّل المنطق من core وdata.
- **ui:** الشاشات الأربع عشرة، وViewModel لكل شاشة، والتنقل، والثيم، والنصوص.

## حقن الاعتماديات
- Hilt، وهو المعيار الرسمي من Google.
- `@HiltAndroidApp` على التطبيق، و`@HiltViewModel` على كل ViewModel، و`@AndroidEntryPoint` على الخدمة.
- الإعداد الأولي أطول، لكن إضافة أي اعتمادية بعدها سطر واحد.

## المكتبات
| الغرض | المكتبة |
|---|---|
| الموقع | Play Services Location (FusedLocationProviderClient) |
| البوصلة | SensorManager (Rotation Vector) |
| قاعدة البيانات | Room |
| الإعدادات | DataStore |
| ملف JSON | kotlinx.serialization |
| الحقن | Hilt (KSP) |
| الاختبار | JUnit، MockK، Turbine |

- إدارة الإصدارات عبر Gradle Version Catalog (`libs.versions.toml`).
- Coroutines و Flow لكل العمليات غير المتزامنة.

## الصلاحيات
- `ACCESS_FINE_LOCATION`
- `ACCESS_BACKGROUND_LOCATION` (تُطلب منفصلة بعد موافقة الموقع أثناء الاستخدام)
- `FOREGROUND_SERVICE`
- `FOREGROUND_SERVICE_LOCATION`
- `POST_NOTIFICATIONS`

## الخدمة الخلفية
- `ForegroundService` مع `foregroundServiceType="location"`.
- إشعار دائم أثناء التوجيه.
- تحذير: بعض شركات الجوالات تقتل الخدمات، والحل توجيه المستخدم لاستثناء التطبيق من تحسين البطارية.

## الحساب الهندسي
- المسافة: Haversine.
- الاتجاه: زاوية الهدف من الموقع الحالي، ناقص اتجاه البوصلة، مع التطبيع.
- التنعيم: متوسط دائري متحرك.
- الوصول: حد المسافة حوالي 20 متراً.

## الدعم اللغوي والثيم
- النصوص في `strings.xml` للإنجليزية وفي `values-ar` للعربية.
- التعليمات تُخزن كمفاتيح (`turn_left`، `turn_right`) وتُترجم عند العرض.
- اللغة تُتبع من الجهاز أو تُحدد يدوياً من الإعدادات، والثيم من الإعدادات.
- أسماء المواقع تبقى كما كتبها المستخدم ولا تُترجم.

## قواعد الصيانة
- شاشة واحدة = ViewModel واحد = وظيفة واحدة.
- مستودع إعدادات واحد.
- لا تعليقات تشرح ما يفعله الكود، بل أسماء واضحة.
- لا طبقات Use Case لكل عملية صغيرة.
