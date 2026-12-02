/*
 * MainActivity.java
 * الملف ده بيعمل إيه: الشاشة الرئيسية (تاب الفروع) — قائمة كروت الفروع،
 * الضغط على فرع بيختاره فرع حالي ويفتح الأصناف جواه، والـ FAB بيضيف
 * فرع جديد، وزرارا التعديل والحذف لإدارة الفروع.
 * بيتكلم مع مين: مع BranchDao و Prefs، ومع CategoryActivity (وجهة الضغط)،
 * ومع BaseActivity (حوارات الفروع والـ Bottom Navigation).
 * أهم حاجة ممكن تتعدل فيه: مفيش حاجة، الشاشة دي مجرد قائمة وتنقّل.
 */
package com.savola.shelf.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.savola.shelf.R;
import com.savola.shelf.data.Branch;
import com.savola.shelf.data.Prefs;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

/**
 * الشاشة الرئيسية: قائمة الفروع (التاب الأول في الـ Bottom Navigation).
 */
public class MainActivity extends BaseActivity {

    /** قائمة الفروع المعروضة حالياً. */
    private final List<Branch> branches = new ArrayList<>();

    /** Adapter قائمة الفروع (مع زراري تعديل/حذف). */
    private BranchAdapter adapter;

    /** Views بتاعة الشاشة (متخزنة كحقول عشان loadBranches متدوّرش عليها كل مرة). */
    private RecyclerView branchesRecycler;
    private TextView subtitleText;
    private TextView emptyText;

    /**
     * بتتنده أول ما الشاشة تتفتح: بنركّب العنوان والقائمة والـ FAB
     * والـ Bottom Navigation، ونحمّل الفروع.
     * <p>
     * ملحوظة: MainActivity هي شاشة الإطلاق (Launcher) — مفيش SplashActivity
     * مخصصة (اتشالت عشان اللوجو كان بيظهر مرتين). لو مفيش فروع خالص
     * (أول تشغيل) بنحوّل لشاشة إعداد الفروع BranchSetupActivity من هنا.
     * </p>
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // أول تشغيل: لو مفيش فروع خالص، نحوّل لشاشة إعداد الفروع
        // ونقفل الرئيسية عشان زرار الرجوع ميرجّعش لشاشة فاضية.
        // الفحص على Background Thread (ممنوع استعلام Room على Main Thread).
        // ملحوظة: بنعيد العد بعد ثانية ونص قبل التحويل، عشان بيانات البداية
        // (Seed) بتتملا في الخلفية أول ما التطبيق يفتح، ولو فحصنا بدري
        // ممكن نلاقي صفر مؤقتاً رغم إن الفروع الافتراضية لسه بتتضاف.
        runBg(() -> {
            int count = db().branchDao().count();
            if (count == 0) {
                try {
                    Thread.sleep(1500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                count = db().branchDao().count();
            }
            if (count == 0) {
                runOnUiThread(() -> {
                    startActivity(new Intent(MainActivity.this, BranchSetupActivity.class));
                    finish();
                });
            }
        });

        TextView titleText = findViewById(R.id.titleText);
        titleText.setText(R.string.branches);

        // قائمة الفروع: الضغط يختار الفرع ويفتح الأصناف، والتعديل والحذف
        // شغالين من نفس الكارت.
        branchesRecycler = findViewById(R.id.branchesRecycler);
        subtitleText = findViewById(R.id.subtitleText);
        emptyText = findViewById(R.id.emptyText);
        branchesRecycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BranchAdapter(branches, new BranchAdapter.OnBranchAction() {
            @Override
            public void onBranchClick(Branch branch) {
                // اختيار الفرع: نحفظه فرع حالي ونفتح الأصناف جواه.
                runBg(() -> {
                    Prefs.setCurrentBranchId(MainActivity.this, branch.id);
                    runOnUiThread(() -> openCategory(branch.id));
                });
            }

            @Override
            public void onEdit(Branch branch) {
                // تعديل الاسم والسلسلة: حوار مملوء بالقيم الحالية، وبعد الحفظ نحدّث القائمة.
                showBranchDialog(branch, (name, chain) ->
                        updateBranch(branch, name, chain, MainActivity.this::loadBranches));
            }

            @Override
            public void onDelete(Branch branch) {
                // حذف الفرع: تأكيد الأول، وبعدين مسح شامل (حالات + سجل + فرع).
                showDeleteBranchConfirm(branch, () -> deleteBranchCompletely(branch, MainActivity.this::loadBranches));
            }
        });
        branchesRecycler.setAdapter(adapter);

        // زرار الـ FAB: إضافة فرع جديد بنفس الحوار.
        FloatingActionButton addBranchFab = findViewById(R.id.addBranchFab);
        addBranchFab.setOnClickListener(v ->
                showBranchDialog(null, (name, chain) -> saveNewBranch(name, chain, this::loadBranches)));

        // الـ Bottom Navigation (Pill العائم): التاب الحالي هو "الفروع".
        ViewGroup bottomNav = findViewById(R.id.bottomNav);
        setupBottomNav(bottomNav, R.id.nav_branches);

        loadBranches();
        // التحميل اللي في onCreate بيجيب أحدث بيانات، فالعلامة (لو كانت
        // متسابة من جلسة قديمة) بتتلغي عشان onResume ميعيدش التحميل فوراً.
        Prefs.setBranchesChanged(this, false);
    }

    /**
     * لما نرجع للشاشة دي (مثلاً من شاشة الأصناف) نحدّث القائمة
     * بس لو الفروع اتغيّرت فعلاً (إضافة/تعديل/حذف من مكان تاني) —
     * الرجوع العادي من غير تغيير مبيعملش استعلام قاعدة بيانات من جديد.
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
     * زرار الرجوع من تاب الفروع بيخرج من التطبيق (الـ Stack مبيكدّسش
     * تابات ورا بعض — شوف BaseActivity.exitAppOnBack).
     */
    @Override
    public void onBackPressed() {
        exitAppOnBack();
    }

    /**
     * يحمّل الفروع من قاعدة البيانات ويحدّث القائمة وعدد الفروع في العنوان.
     */
    private void loadBranches() {
        runBg(() -> {
            List<Branch> loaded = db().branchDao().getAll();
            runOnUiThread(() -> {
                branches.clear();
                branches.addAll(loaded);
                adapter.setBranches(branches);
                // عدد الفروع في العنوان (بصيغة عربية صحيحة: فرع واحد / فرعان / N فروع).
                subtitleText.setText(formatBranchesCount(branches.size()));
                // لو مفيش فروع خالص نعرض نص الحالة الفارغة بدل القائمة الفاضية.
                showEmpty(emptyText, branchesRecycler, branches.isEmpty());
            });
        });
    }

    /**
     * يصيغ عدد الفروع بصيغة عربية صحيحة.
     * @param count عدد الفروع.
     * @return النص (مثلاً "فرع واحد مسجل" أو "4 فروع مسجلة").
     */
    private String formatBranchesCount(int count) {
        if (count == 1) {
            return getString(R.string.branches_count_one);
        } else if (count == 2) {
            return getString(R.string.branches_count_two);
        } else {
            return getString(R.string.branches_count_many, count);
        }
    }

    /**
     * يفتح شاشة الأصناف جوه فرع معين.
     * @param branchId رقم الفرع اللي هيتفتح.
     */
    private void openCategory(long branchId) {
        Intent intent = new Intent(this, CategoryActivity.class);
        intent.putExtra(EXTRA_BRANCH_ID, branchId);
        startActivity(intent);
    }
}
