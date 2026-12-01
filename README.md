# ایجنت من — BF-Agent 🤖

اپ اندروید شخصیِ شما: **چت هوشمند فارسی + کارها و یادآوری با هشدار + تاریخچهٔ گفتگو**، با ظاهر شیشه‌ای و رابط راست‌به‌چپ. مغز ایجنت به **GLM** وصل می‌شود (مدل `glm-4-flash` در سرویس BigModel رایگان است).

---

## ۱) اجرا با Android Studio (سریع‌ترین راه تست)

1. پوشهٔ پروژه را در Android Studio باز کنید (`File > Open` → پوشهٔ `BF-Agent`).
2. صبر کنید تا Gradle و وابستگی‌ها دانلود شوند (اینترنت لازم است؛ Gradle 8.9 و JDK 17).
3. گوشی را با USB وصل کنید (حالت Developer + USB Debugging) یا یک شبیه‌ساز بسازید.
4. دکمهٔ **Run** ▶ را بزنید — اپ روی گوشی نصب و اجرا می‌شود.

> اگر Android Studio هنگام Sync دربارهٔ Gradle Wrapper پرسید، از منوی `File > Settings > Build Tools > Gradle` گزینهٔ «Use Gradle from: 'wrapper task in files'» را انتخاب کنید یا دستور `gradle wrapper --gradle-version 8.9` را در ریشهٔ پروژه اجرا کنید.

## ۲) گرفتن APK واقعی بدون نصب Android Studio (GitHub Actions)

1. یک مخزن (Repository) جدید در گیت‌هاب بسازید.
2. همهٔ فایل‌های پوشهٔ `BF-Agent` را آپلود/push کنید (فایل‌های مخفی مثل `.github` را جا ندهید).
3. در تب **Actions** → ورک‌فلو **Build APK** → **Run workflow**.
4. بعد از چند دقیقه در همان اجرا، فایل آرتیفکت **BF-Agent-debug-apk** را دانلود کنید → همان APK است؛ به گوشی منتقل و نصب کنید (اجازهٔ نصب از منابع ناشناس).

این ورک‌فلو در هر push هم به‌طور خودکار APK می‌سازد.

## ۳) کلید رایگان GLM

- به [open.bigmodel.cn](https://open.bigmodel.cn) بروید، ثبت‌نام کنید و از بخش **API Keys** کلید بگیرید. مدل **glm-4-flash** رایگان است.
- در اپ: تب **تنظیمات** → کلید API را بچسبانید → Endpoint روی `BigModel` بماند → **ذخیره** → دکمهٔ **تست اتصال** را بزنید.
- اگر حساب [z.ai](https://z.ai) دارید، Endpoint را روی `Z.ai` بگذارید و نام مدل را مطابق مستندات همان سرویس تنظیم کنید.

## ۴) امکانات

- **چت هوشمند:** مکالمهٔ فارسی با GLM، حباب‌های پیام، ورودی صوتی فارسی (دکمهٔ میکروفن)، پاسخ خطاهای شبکه داخل چت.
- **تاریخچه:** چندین گفتگوی جدا؛ از منوی ⋮ بالای چت جابه‌جا، حذف یا گفتگوی جدید بسازید. همه‌چیز روی گوشی ذخیره می‌شود.
- **کارها و یادآوری:** افزودن کار با تاریخ/ساعت (تقویم و ساعت شیشه‌ای)، تکرار روزانه، هشدار نوتیفیکیشن دقیق با AlarmManager؛ بعد از ری‌استارت گوشی هم یادآوری‌ها برمی‌گردند.
- **ظاهر شیشه‌ای:** گرادیان تیره با حباب‌های نوری (بلور واقعی روی اندروید ۱۲+)، کارت‌های نیمه‌شفاف، RTL کامل فارسی.

## ۵) مجوزها و نکات

- `POST_NOTIFICATIONS`: اندروید ۱۳+ موقع ساخت اولین کار با یادآوری پرسیده می‌شود — «Allow» بدهید تا هشدار ببینید.
- `SCHEDULE_EXACT_ALARM` (اندروید ۱۲+): در تب تنظیمات کارت «یادآوری دقیق» را تأیید کنید؛ وگرنه هشدارها تقریبی می‌شوند.
- کلید API فقط در حافظهٔ داخلی خود گوشی ذخیره می‌شود و به هیچ سروری جز GLM ارسال نمی‌شود.

## ۶) شخصی‌سازی

- **شخصیت ایجنت:** متن `SYSTEM_PROMPT` در `app/src/main/java/com/bfagent/app/AgentViewModel.kt` را ویرایش کنید.
- **رنگ‌ها:** `app/src/main/java/com/bfagent/app/ui/theme/Theme.kt` → شیء `GlassColors`.
- **نام اپ:** `app/src/main/res/values/strings.xml`.

## ساختار پروژه

```
app/src/main/java/com/bfagent/app/
├── MainActivity.kt            # اسکلت اپ + نوار پایین (چت/کارها/تنظیمات)
├── AgentViewModel.kt          # وضعیت، ذخیره‌سازی، اتصال به GLM، کارها
├── data/
│   ├── Models.kt              # ChatMessage، Conversation، Task، Settings
│   └── Store.kt               # ذخیرهٔ JSON (بدون Room/KSP — ساخت بدون خطا)
├── glm/GlmClient.kt           # کلاینت HTTP سازگار با BigModel / Z.ai
├── reminders/Reminders.kt     # AlarmManager، نوتیفیکیشن، BootReceiver
└── ui/
    ├── theme/Theme.kt         # پوستهٔ شیشه‌ای
    ├── ChatScreen.kt
    ├── TasksScreen.kt
    └── SettingsScreen.kt
```
