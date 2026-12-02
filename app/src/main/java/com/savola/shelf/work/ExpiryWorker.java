// ExpiryWorker.java
// الملف ده بيعمل إيه: فحص الصلاحية في الخلفية — كل 24 ساعة بيدوّر على المنتجات
// اللي قربت تنتهي (خلال 7 أيام) ويبعت إشعار واحد مجمّع بأسمائها.
// بيتكلم مع مين: مع App.java (اللي بيجدوله عند التشغيل)، ومع AppDatabase
// (بيقرا حالات المنتجات)، ومع نظام أندرويد (NotificationManager).
// أهم حاجة ممكن تتعدل فيه:
// ✏️ هنا تغيّر مدة تنبيه الصلاحية (بالأيام) — غيّر EXPIRY_WARNING_DAYS تحت.
// مفيش إنترنت ومفيش Foreground Service — ده شغل خلفية عادي بـ WorkManager.

package com.savola.shelf.work;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.savola.shelf.R;
import com.savola.shelf.data.AppDatabase;
import com.savola.shelf.data.Branch;
import com.savola.shelf.data.Prefs;
import com.savola.shelf.data.Product;
import com.savola.shelf.data.ProductState;
import com.savola.shelf.ui.MainActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * عامل (Worker) فحص الصلاحية — بيشتغل في الخلفية كل 24 ساعة.
 * <p>
 * الفكرة: المستخدم مش لازم يفتح التطبيق عشان يعرف إن منتج قرب ينتهي.
 * الـ WorkManager بيصحّي الـ Worker ده مرة في اليوم، بيفحص كل المنتجات
 * اللي ليها تاريخ انتهاء مسجّل، ولو لقى منتجات هتنتهي خلال مدة التنبيه
 * بيبعت إشعار واحد فيه العدد وأسماء أول 3 منتجات والفرع.
 * لو مفيش منتجات قربت تنتهي، مش بيبعت حاجة خالص.
 * </p>
 */
public class ExpiryWorker extends Worker {

    /**
     * ✏️ هنا تغيّر مدة تنبيه الصلاحية (بالأيام):
     * المنتج اللي فاضل له العدد ده من الأيام أو أقل هيظهر في الإشعار.
     * مثلاً 7 يعني "نبّهني عن أي منتج هينتهي خلال أسبوع".
     */
    public static final int EXPIRY_WARNING_DAYS = 7;

    /** معرّف قناة الإشعارات (ثابت، لازم يفضل زي ما هو عشان القناة متتكررش). */
    public static final String CHANNEL_ID = "expiry_channel";

    /** اسم الشغل الدوري الثابت عند WorkManager (ثابت عشان KEEP يعرف إنه نفس الشغل). */
    private static final String UNIQUE_WORK_NAME = "expiry-check";

    /** رقم الإشعار (ثابت عشان الإشعار الجديد يستبدل القديم مش يتراكم). */
    private static final int NOTIFICATION_ID = 1001;

    /**
     * كونستركتور الـ Worker — الـ WorkManager هو اللي بيناديه، مش إحنا.
     * @param context سياق التطبيق.
     * @param params بارامترات الشغل (مش بنستخدمها دلوقتي).
     */
    public ExpiryWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    /**
     * ينشئ قناة إشعار الصلاحية (لازم في Android 8+ عشان أي إشعار يظهر).
     * آمنة لو اتنادت أكتر من مرة: أندرويد بيتجاهل إنشاء قناة موجودة أصلاً.
     * الاسم والوصف بييجوا من strings.xml بالعربي.
     * @param context أي Context.
     */
    public static void createChannel(Context context) {
        // القنوات موجودة من Android 8 (API 26) بس؛ الأجهزة الأقدم مش محتاجاها.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) {
            return;
        }
        // IMPORTANCE_DEFAULT: الإشعار يظهر بصوت خفيف، من غير ما يقطع المستخدم.
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.expiry_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT);
        channel.setDescription(context.getString(R.string.expiry_channel_desc));
        manager.createNotificationChannel(channel);
    }

    /**
     * يجدول فحص الصلاحية كل 24 ساعة.
     * ExistingPeriodicWorkPolicy.KEEP معناها: لو الشغل متجدول قبل كده،
     * سيبه زي ما هو ومتعملش نسخة تانية منه (عشان ميتكررش الإشعار).
     * @param context أي Context (يفضل Application Context).
     */
    public static void schedule(Context context) {
        // شغل دوري كل 24 ساعة — أقصر فترة مسموحة للـ PeriodicWork هي 15 دقيقة،
        // وإحنا عايزين مرة في اليوم فـ 24 ساعة مناسبة.
        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(
                ExpiryWorker.class, 24, TimeUnit.HOURS)
                .build();
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request);
    }

    /**
     * يبعت إشعار تجريبي فوراً (زرار "جرّب الإشعار الآن" في الإعدادات).
     * الإشعار التجريبي مش بيفحص قاعدة البيانات، هو بس بيتأكد إن
     * الإشعارات شغالة وبتوصل للمستخدم.
     * @param context أي Context.
     */
    public static void sendTestNotification(Context context) {
        // لازم القناة تبقى موجودة قبل ما نبعت أي إشعار.
        createChannel(context);

        // عنوان تجريبي: بنستخدم نفس نص عنوان إشعار الصلاحية مع عدد 1.
        String title = context.getString(R.string.expiry_notification_title, 1);
        String text = context.getString(R.string.expiry_channel_desc);

        Notification notification = buildNotification(context, title, text);
        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(NOTIFICATION_ID, notification);
        }
    }

    /**
     * الشغل نفسه: بيتفحص المنتجات اللي قربت تنتهي ويبعت الإشعار.
     * بيتنادى من WorkManager على Background thread، فمسموح نقرا قاعدة البيانات هنا.
     * @return Result.success() في كل الحالات العادية (حتى لو مفيش منتجات)،
     * وResult.failure() لو حصل استثناء غير متوقع.
     */
    @NonNull
    @Override
    public Result doWork() {
        try {
            // 1) لو المستخدم قافل الإشعارات من الإعدادات، منبعتش حاجة ونخلص بنجاح.
            if (!Prefs.notificationsEnabled(getApplicationContext())) {
                return Result.success();
            }

            // 2) بنحدد الفترة: من دلوقتي لحد دلوقتي + مدة التنبيه (7 أيام).
            // أي منتج تاريخ انتهائه واقع في الفترة دي (ولسه منتهاش) هيظهر في الإشعار.
            long now = System.currentTimeMillis();
            long to = now + EXPIRY_WARNING_DAYS * 24L * 60L * 60L * 1000L;

            AppDatabase db = AppDatabase.getInstance(getApplicationContext());
            List<ProductState> expiring = db.productStateDao().getExpiring(now, to);

            // 3) لو مفيش منتجات قربت تنتهي، مفيش إشعار — ونرجع نجاح عادي.
            if (expiring == null || expiring.isEmpty()) {
                return Result.success();
            }

            // 4) بنجيب أسماء أول 3 منتجات من اللي قربت تنتهي.
            List<String> names = new ArrayList<>();
            int limit = Math.min(3, expiring.size());
            for (int i = 0; i < limit; i++) {
                Product product = db.productDao().getById(expiring.get(i).productId);
                if (product != null && product.name != null) {
                    names.add(product.name);
                }
            }
            if (names.isEmpty()) {
                return Result.success();
            }

            // 5) بنجيب اسم الفرع بتاع أول منتج (كل المنتجات اللي في الإشعار
            // غالباً من نفس الفرع اللي المستخدم سجّل فيه تواريخ).
            String branchName = "";
            Branch branch = db.branchDao().getById(expiring.get(0).branchId);
            if (branch != null && branch.name != null) {
                branchName = branch.name;
            }

            // 6) بنبني نص الإشعار: لو منتج واحد بنقول اسمه،
            // ولو أكتر بنقول أول 3 أسماء + "وغيرها".
            String joinedNames = joinNames(names);
            String text;
            if (expiring.size() == 1) {
                text = getApplicationContext().getString(
                        R.string.expiry_notification_single, joinedNames, branchName);
            } else {
                text = getApplicationContext().getString(
                        R.string.expiry_notification_text, joinedNames, branchName);
            }
            String title = getApplicationContext().getString(
                    R.string.expiry_notification_title, expiring.size());

            // 7) نبعت الإشعار المجمّع (واحد بس مهما كان عدد المنتجات).
            Notification notification = buildNotification(getApplicationContext(), title, text);
            NotificationManager manager = (NotificationManager)
                    getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager != null) {
                manager.notify(NOTIFICATION_ID, notification);
            }

            return Result.success();
        } catch (Exception e) {
            // أي خطأ غير متوقع (مثلاً قاعدة البيانات مش جاهزة) — بنرجع failure
            // من غير ما نوقّع التطبيق، والـ WorkManager هيحاول تاني في الميعاد الجاي.
            return Result.failure();
        }
    }

    /**
     * يدمج قائمة أسماء بفاصلة عربية (،).
     * @param names قائمة الأسماء.
     * @return نص واحد، مثلاً "عافية ذرة، روابي".
     */
    private static String joinNames(List<String> names) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < names.size(); i++) {
            if (i > 0) {
                out.append("، ");
            }
            out.append(names.get(i));
        }
        return out.toString();
    }

    /**
     * يبني كائن الإشعار نفسه (من غير إرسال).
     * الضغط على الإشعار بيفتح التطبيق من شاشة الـ Splash.
     * ملحوظة: بنستخدم android.app.Notification.Builder (مش NotificationCompat)
     * عشان الـ Builder بتاع أندرويد نفسه كافي هنا ومش محتاج مكتبة إضافية.
     * @param context أي Context.
     * @param title عنوان الإشعار.
     * @param text نص الإشعار.
     * @return الإشعار الجاهز للإرسال.
     */
    private static Notification buildNotification(Context context, String title, String text) {
        // الضغط على الإشعار يفتح التطبيق من الأول (الشاشة الرئيسية).
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        // FLAG_IMMUTABLE إجباري في أندرويد الحديث: الـ PendingIntent ميتعدلش بعد إنشائه.
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification.Builder builder = new Notification.Builder(context)
                .setContentTitle(title)
                .setContentText(text)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);
        // setChannelId لازم عشان الإشعار يتبعت على قناة الصلاحية (Android 8+).
        builder.setChannelId(CHANNEL_ID);
        return builder.build();
    }
}
