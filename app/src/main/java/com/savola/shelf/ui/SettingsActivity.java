/*
 * SettingsActivity.java
 * الملف ده بيعمل إيه: شاشة الإعدادات — إدارة الفروع (إضافة/تعديل/حذف)،
 * تفعيل إشعارات الصلاحية وطلب إذنها على Android 13+، زرار "جرّب
 * الإشعار الآن"، تصدير نسخة احتياطية من قاعدة البيانات، و"عن التطبيق"
 * (الكريديتس + رقم النسخة).
 * بيتكلم مع مين: مع BranchDao و ProductStateDao و PriceLogDao و Prefs،
 * ومع BuildConfig (رقم النسخة).
 * أهم حاجة ممكن تتعدل فيه: اسم ملف النسخة الاحتياطية واسم قاعدة البيانات.
 */
package com.savola.shelf.ui;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Outline;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.savola.shelf.BuildConfig;
import com.savola.shelf.R;
import com.savola.shelf.data.Branch;
import com.savola.shelf.data.CreditsData;
import com.savola.shelf.data.Prefs;

import java.util.ArrayList;
import java.util.List;

/**
 * شاشة الإعدادات (التاب التالت في الـ Bottom Navigation).
 */
public class SettingsActivity extends BaseActivity {

    /** رقم طلب إذن الإشعارات (عشان نعرفه في onRequestPermissionsResult). */
    private static final int REQUEST_GREETING_PERMISSION = 1001;
    private static final String GREETING_CHANNEL_ID = "greeting_channel";
    private static final int GREETING_NOTIFICATION_ID = 2001;

    /** قائمة الفروع المعروضة حالياً. */
    private final List<Branch> branches = new ArrayList<>();

    /** Adapter قائمة الفروع (مع زراري تعديل/حذف). */
    private BranchAdapter adapter;

    /** بعد طلب إذن الإشعارات من الضغطة المطوّلة على الصورة: نعرض الإشعار لو اتوافق. */
    private boolean pendingGreeting = false;

    /**
     * بتتنده أول ما الشاشة تتفتح: بنركّب إدارة الفروع وسويتش الإشعارات
     * وزرار التجربة والتصدير وعن التطبيق والـ Bottom Navigation.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // قسم الـ Credits (أول قسم في الصفحة): الصورة والاسم والروابط من CreditsData.
        bindCredits();

        // إدارة الفروع: نفس منطق الشاشة الرئيسية (إضافة/تعديل/حذف).
        RecyclerView branchesRecycler = findViewById(R.id.branchesRecycler);
        branchesRecycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BranchAdapter(branches, new BranchAdapter.OnBranchAction() {
            @Override
            public void onBranchClick(Branch branch) {
                // الضغط على فرع من الإعدادات مبيعملش حاجة (الاختيار من الرئيسية).
            }

            @Override
            public void onEdit(Branch branch) {
                showBranchDialog(branch, (name, chain) ->
                        updateBranch(branch, name, chain, SettingsActivity.this::loadBranches));
            }

            @Override
            public void onDelete(Branch branch) {
                showDeleteBranchConfirm(branch, () -> deleteBranchCompletely(branch, SettingsActivity.this::loadBranches));
            }
        });
        branchesRecycler.setAdapter(adapter);

        Button addBranchButton = findViewById(R.id.addBranchButton);
        addBranchButton.setOnClickListener(v ->
                showBranchDialog(null, (name, chain) -> saveNewBranch(name, chain, this::loadBranches)));

        // سويتش الإشعارات: حالته من Prefs، والـ Listener بيتعامل مع الإذن.
        TextView versionText = findViewById(R.id.versionText);
        versionText.setText(getString(R.string.app_version, BuildConfig.VERSION_NAME));
        TextView aboutText = findViewById(R.id.aboutText);
        aboutText.setText(R.string.credits);

        // زرار تصدير نسخة احتياطية من قاعدة البيانات.
        ViewGroup bottomNav = findViewById(R.id.bottomNav);
        setupBottomNav(bottomNav, R.id.nav_settings);

        loadBranches();
        // التحميل اللي في onCreate بيجيب أحدث بيانات، فالعلامة (لو كانت
        // متسابة من جلسة قديمة) بتتلغي عشان onResume ميعيدش التحميل فوراً.
        Prefs.setBranchesChanged(this, false);
    }

    /**
     * يرسم قسم الـ Credits: الصورة والاسم والسطر التعريفي من CreditsData،
     * وأزرار التواصل (واتساب / فيسبوك / إنستجرام / GitHub) — أزرار رأسية
     * كاملة العرض، كل زرار بأيقونته.
     * <p>
     * القاعدة: أي رابط فاضي في CreditsData الزرار بتاعه بيختفي لوحده،
     * وأي رابط مليان زراره بيفتح الرابط لما المستخدم يدوس عليه.
     * البيانات بتيجي من الكود بس (CreditsData.java) — مفيش تعديل من التطبيق.
     * </p>
     */
    private void bindCredits() {
        // الصورة والاسم: من CreditsData (القيم من الكود بس).
        ImageView creditsPhoto = findViewById(R.id.creditsPhoto);
        creditsPhoto.setImageResource(CreditsData.PHOTO_RES);
        // الصورة بتتقص على شكل دايرة (نفس شكل الحلقة البيضاء اللي حواليها):
        // الصورة الأصلية مستطيلة، فمن غير القص ده زواياها كانت هتطلع
        // برّه الحلقة وتبان مش متناسقة. (من v7.8 — الصورة نفسها
        // اتقصت من الأشرطة السوداء اللي كانت في الملف الأصلي.)
        creditsPhoto.setOnLongClickListener(v -> {
            onPhotoLongPress();
            return true;
        });
        creditsPhoto.setClipToOutline(true);
        creditsPhoto.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setOval(0, 0, view.getWidth(), view.getHeight());
            }
        });
        TextView creditsName = findViewById(R.id.creditsName);
        creditsName.setText(CreditsData.getName());
        TextView creditsRole = findViewById(R.id.creditsRole);
        creditsRole.setText(CreditsData.getRole());

        // أزرار التواصل: كل زرار بيظهر بس لو الرابط بتاعه مليان في CreditsData.
        // (رابط الواتساب بيتبني من strings.xml عشان الرقم يتحط في الصيغة.)
        setupLinkButton(findViewById(R.id.whatsappButton),
                CreditsData.getWhatsappNumber().isEmpty() ? null
                        : getString(R.string.whatsapp_url_format, CreditsData.getWhatsappNumber()));
        setupLinkButton(findViewById(R.id.facebookButton),
                CreditsData.getFacebookUrl().isEmpty() ? null : CreditsData.getFacebookUrl());
        setupLinkButton(findViewById(R.id.instagramButton),
                CreditsData.getInstagramUrl().isEmpty() ? null : CreditsData.getInstagramUrl());
        setupLinkButton(findViewById(R.id.githubButton),
                CreditsData.getGithubUrl().isEmpty() ? null : CreditsData.getGithubUrl());
    }

    /**
     * يظبط زرار رابط واحد: لو الرابط null (فاضي في CreditsData) يخفي الزرار،
     * وإلا يركّب ضغطة بتفتح الرابط في المتصفح أو التطبيق المناسب.
     * @param button الزرار.
     * @param url الرابط الكامل (https://...)، أو null للإخفاء.
     */
    private void setupLinkButton(Button button, final String url) {
        if (button == null) {
            return;
        }
        if (url == null || url.isEmpty()) {
            button.setVisibility(View.GONE);
            return;
        }
        button.setVisibility(View.VISIBLE);
        button.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            } catch (ActivityNotFoundException e) {
                // مفيش تطبيق يفتح الرابط ده (مثلاً مفيش متصفح): ننبّه المستخدم.
                showToast(R.string.credits_no_link);
            }
        });
    }

    /**
     * لما نرجع للشاشة دي نحدّث قائمة الفروع بس لو اتغيّرت فعلاً —
     * الرجوع العادي من غير تغيير مبيعملش استعلام من جديد.
     */
    @Override
    protected void onResume() {
        super.onResume();
        if (Prefs.isBranchesChanged(this)) {
            Prefs.setBranchesChanged(this, false);
            loadBranches();
        }
    }

    /**
     * زرار الرجوع من تاب الإعدادات بيخرج من التطبيق (شوف BaseActivity.exitAppOnBack).
     */
    @Override
    public void onBackPressed() {
        exitAppOnBack();
    }

    /**
     * بتتنده بعد ما المستخدم يرد على طلب إذن الإشعارات:
     * لو وافق نفعّل الإشعارات، ولو رفض نرجّع السويتش لوضع الإيقاف
     * وننبّهه إن الإذن لازم يتفعل من إعدادات الموبايل.
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_GREETING_PERMISSION && pendingGreeting) {
            pendingGreeting = false;
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                showGreeting();
            }
        }
    }

    /** ضغطة مطوّلة على صورة صاحب التطبيق: إشعار محلي صغير "أهلاً 👋" (مفاجأة مخفية). */
    private void onPhotoLongPress() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            pendingGreeting = true;
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    REQUEST_GREETING_PERMISSION);
            return;
        }
        showGreeting();
    }

    private void showGreeting() {
        NotificationManager manager =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(new NotificationChannel(
                    GREETING_CHANNEL_ID, "Hello", NotificationManager.IMPORTANCE_DEFAULT));
        }
        Notification.Builder builder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(this, GREETING_CHANNEL_ID)
                : new Notification.Builder(this);
        builder.setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("\u0623\u0647\u0644\u0627\u064b \uD83D\uDC4B")
                .setAutoCancel(true);
        manager.notify(GREETING_NOTIFICATION_ID, builder.build());
    }

    private void loadBranches() {
        runBg(() -> {
            List<Branch> loaded = db().branchDao().getAll();
            runOnUiThread(() -> {
                branches.clear();
                branches.addAll(loaded);
                adapter.setBranches(branches);
            });
        });
    }

    /**
     * يحدّث سطر "آخر نسخة احتياطية" تحت زرار التصدير: تاريخ آخر تصدير ناجح،
     * أو "لم يتم التصدير بعد" لو مفيش تصدير ناجح قبل كده.
     */
}
