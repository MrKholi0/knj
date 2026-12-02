/*
 * SettingsActivity.java
 * الملف ده بيعمل إيه: شاشة الإعدادات — إدارة الفروع (إضافة/تعديل/حذف)،
 * تفعيل إشعارات الصلاحية وطلب إذنها على Android 13+، زرار "جرّب
 * الإشعار الآن"، تصدير نسخة احتياطية من قاعدة البيانات، و"عن التطبيق"
 * (الكريديتس + رقم النسخة).
 * بيتكلم مع مين: مع BranchDao و ProductStateDao و PriceLogDao و Prefs،
 * ومع ExpiryWorker (الإشعار التجريبي)، ومع BuildConfig (رقم النسخة).
 * أهم حاجة ممكن تتعدل فيه: اسم ملف النسخة الاحتياطية واسم قاعدة البيانات.
 */
package com.savola.shelf.ui;

import android.Manifest;
import android.content.ActivityNotFoundException;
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
import com.savola.shelf.util.Fmt;
import com.savola.shelf.work.ExpiryWorker;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * شاشة الإعدادات (التاب التالت في الـ Bottom Navigation).
 */
public class SettingsActivity extends BaseActivity {

    /** رقم طلب إذن الإشعارات (عشان نعرفه في onRequestPermissionsResult). */
    private static final int REQUEST_NOTIFICATION_PERMISSION = 1001;

    /** قائمة الفروع المعروضة حالياً. */
    private final List<Branch> branches = new ArrayList<>();

    /** Adapter قائمة الفروع (مع زراري تعديل/حذف). */
    private BranchAdapter adapter;

    /** سويتش تفعيل الإشعارات. */
    private SwitchMaterial notificationSwitch;

    /**
     * علامة مؤقتة: لما نغيّر السويتش برمجياً (مثلاً بعد رفض الإذن)
     * مش عايزين الـ Listener بتاعه يشتغل ويعمل Toast زيادة.
     */
    private boolean suppressSwitchCallback = false;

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
        notificationSwitch = findViewById(R.id.notificationSwitch);
        notificationSwitch.setChecked(Prefs.notificationsEnabled(this));
        notificationSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (suppressSwitchCallback) {
                // تغيير برمجي (مش من المستخدم): نتجاهله.
                return;
            }
            if (isChecked) {
                // التفعيل على Android 13+ محتاج إذن POST_NOTIFICATIONS الأول.
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                        && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
                    // نطلب الإذن، والتفعيل الحقيقي بيحصل في
                    // onRequestPermissionsResult لو المستخدم وافق.
                    ActivityCompat.requestPermissions(this,
                            new String[]{Manifest.permission.POST_NOTIFICATIONS},
                            REQUEST_NOTIFICATION_PERMISSION);
                } else {
                    // الإذن موجود أصلاً (أو أندرويد أقدم من 13): نفعّل على طول.
                    Prefs.setNotificationsEnabled(this, true);
                    showToast(R.string.notification_on);
                }
            } else {
                // الإيقاف: نطفي التفضيل على طول.
                Prefs.setNotificationsEnabled(this, false);
                showToast(R.string.notification_off);
            }
        });

        // زرار تجربة الإشعار: بيبعت إشعار تجريبي فوراً عشان نتأكد إنه شغال.
        Button testNotificationButton = findViewById(R.id.testNotificationButton);
        testNotificationButton.setOnClickListener(v -> {
            ExpiryWorker.sendTestNotification(this);
            showToast(R.string.notification_test_sent);
        });

        // عن التطبيق: رقم النسخة من BuildConfig، والكريديتس من strings.xml.
        TextView versionText = findViewById(R.id.versionText);
        versionText.setText(getString(R.string.app_version, BuildConfig.VERSION_NAME));
        TextView aboutText = findViewById(R.id.aboutText);
        aboutText.setText(R.string.credits);

        // زرار تصدير نسخة احتياطية من قاعدة البيانات.
        Button exportButton = findViewById(R.id.exportButton);
        exportButton.setOnClickListener(v -> exportDatabase());
        // سطر آخر نسخة احتياطية (أو "لم يتم التصدير بعد").
        updateLastBackupText();

        // الـ Bottom Navigation (Pill العائم): التاب الحالي هو "الإعدادات".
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
        if (requestCode != REQUEST_NOTIFICATION_PERMISSION) {
            return;
        }
        boolean granted = grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED;
        if (granted) {
            Prefs.setNotificationsEnabled(this, true);
            showToast(R.string.notification_on);
        } else {
            // الإذن اترفض: نرجّع السويتش للإيقاف (من غير ما الـ Listener يشتغل).
            suppressSwitchCallback = true;
            notificationSwitch.setChecked(false);
            suppressSwitchCallback = false;
            Prefs.setNotificationsEnabled(this, false);
            showToast(R.string.notification_permission_needed);
        }
    }

    /**
     * يحمّل الفروع من قاعدة البيانات ويحدّث القائمة.
     */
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
    private void updateLastBackupText() {
        TextView lastBackupText = findViewById(R.id.lastBackupText);
        long lastBackup = Prefs.getLastBackupTime(this);
        if (lastBackup <= 0) {
            lastBackupText.setText(R.string.no_backup_yet);
        } else {
            lastBackupText.setText(getString(R.string.last_backup, Fmt.formatDate(lastBackup)));
        }
    }

    /**
     * ينسخ ملف قاعدة البيانات كنسخة احتياطية لمجلد ملفات التطبيق الخارجي.
     * <p>
     * النسخة بتتسمى price-tracker-backup.db، والمستخدم يقدر يوصلها
     * من مدير الملفات أو ينقلها لجهاز تاني. العملية على Background Thread
     * عشان نسخ الملف ممكن ياخد وقت.
     * </p>
     */
    private void exportDatabase() {
        runBg(() -> {
            boolean ok = false;
            try {
                // ✏️ هنا تغيّر اسم قاعدة البيانات لو اتغير في AppDatabase.
                // ⚠️ اسم ملف قاعدة البيانات لازم يطابق DATABASE_NAME في AppDatabase.
                File dbFile = getDatabasePath("price_tracker.db");
                File outDir = getExternalFilesDir(null);
                if (dbFile.exists() && outDir != null) {
                    // ✏️ هنا تغيّر اسم ملف النسخة الاحتياطية.
                    File outFile = new File(outDir, "price-tracker-backup.db");
                    // نسخ بايت بايت (buffer 8KB) لحد ما الملف يخلص.
                    try (FileInputStream in = new FileInputStream(dbFile);
                         FileOutputStream out = new FileOutputStream(outFile)) {
                        byte[] buffer = new byte[8192];
                        int read;
                        while ((read = in.read(buffer)) != -1) {
                            out.write(buffer, 0, read);
                        }
                    }
                    ok = true;
                }
            } catch (Exception e) {
                // أي مشكلة في النسخ (ملف مش موجود، مساحة، صلاحيات) → فشل.
                ok = false;
            }
            final boolean done = ok;
            runOnUiThread(() -> {
                if (done) {
                    // تصدير ناجح: نسجّل وقته عشان سطر "آخر نسخة احتياطية" يتحدّث.
                    Prefs.setLastBackupTime(SettingsActivity.this, System.currentTimeMillis());
                    updateLastBackupText();
                }
                showToast(done ? R.string.export_done : R.string.export_failed);
            });
        });
    }
}
