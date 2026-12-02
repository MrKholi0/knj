/*
 * BranchSetupActivity.java
 * الملف ده بيعمل إيه: شاشة إعداد الفروع في أول تشغيل — المستخدم بيضيف
 * فرع واحد على الأقل قبل ما يدخل التطبيق، والضغط على فرع بيختاره
 * فرع حالي ويفتح الأصناف جواه.
 * بيتكلم مع مين: مع BranchDao (قراءة وإضافة الفروع) و Prefs (الفرع الحالي)
 * ومع CategoryActivity و MainActivity (وجهات الانتقال).
 * أهم حاجة ممكن تتعدل فيه: مفيش حاجة، دي شاشة أول تشغيل بس.
 */
package com.savola.shelf.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.savola.shelf.R;
import com.savola.shelf.data.Branch;
import com.savola.shelf.data.Prefs;

import java.util.ArrayList;
import java.util.List;

/**
 * شاشة إعداد الفروع (أول تشغيل فقط، لو مفيش فروع).
 */
public class BranchSetupActivity extends BaseActivity {

    /** قائمة الفروع المعروضة حالياً. */
    private final List<Branch> branches = new ArrayList<>();

    /** Adapter قائمة الفروع (من غير زراري تعديل/حذف في الشاشة دي). */
    private BranchAdapter adapter;

    /** زرار "كمّل": مفعّل بس لو فيه فرع واحد على الأقل. */
    private Button continueButton;

    /**
     * بتتنده أول ما الشاشة تتفتح: بنركّب القائمة والأزرار ونحمّل الفروع.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_branch_setup);

        // الترويسة: نص تعريفي من strings.xml.
        TextView setupSubtitle = findViewById(R.id.setupSubtitle);
        setupSubtitle.setText(R.string.setup_subtitle);

        // قائمة الفروع: من غير زراري تعديل/حذف (showActions = false)،
        // والضغط على فرع بيختاره ويفتح الأصناف.
        RecyclerView branchesRecycler = findViewById(R.id.branchesRecycler);
        branchesRecycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BranchAdapter(branches, new BranchAdapter.OnBranchAction() {
            @Override
            public void onBranchClick(Branch branch) {
                // اختيار الفرع: نحفظه فرع حالي ونفتح الأصناف جواه.
                runBg(() -> {
                    Prefs.setCurrentBranchId(BranchSetupActivity.this, branch.id);
                    runOnUiThread(() -> openCategory(branch.id));
                });
            }

            @Override
            public void onEdit(Branch branch) {
                // مش مستخدمة في الشاشة دي (الزرار مخفي أصلاً).
            }

            @Override
            public void onDelete(Branch branch) {
                // مش مستخدمة في الشاشة دي (الزرار مخفي أصلاً).
            }
        }, false);
        branchesRecycler.setAdapter(adapter);

        // زرار إضافة فرع: بيفتح حوار الاسم ويحفظ الفرع الجديد.
        Button addBranchButton = findViewById(R.id.addBranchButton);
        addBranchButton.setOnClickListener(v ->
                showBranchDialog(null, (name, chain) -> saveNewBranch(name, chain, this::loadBranches)));

        // زرار كمّل: مينفعش يدخل من غير فرع واحد على الأقل.
        continueButton = findViewById(R.id.continueButton);
        continueButton.setOnClickListener(v -> {
            if (branches.isEmpty()) {
                showToast(R.string.branch_required);
                return;
            }
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });

        loadBranches();
    }

    /**
     * لما نرجع للشاشة دي نحدّث القائمة — عشان بيانات البداية (Seed)
     * بتتملا في الخلفية، والفروع الافتراضية ممكن تظهر بعد ما الشاشة
     * فتحت، فلازم نحدّث لما نرجع لها.
     */
    @Override
    protected void onResume() {
        super.onResume();
        loadBranches();
    }

    /**
     * يحمّل الفروع من قاعدة البيانات ويحدّث القائمة وزرار "كمّل"
     * (مفعّل بس لو فيه فرع واحد على الأقل).
     */
    private void loadBranches() {
        runBg(() -> {
            List<Branch> loaded = db().branchDao().getAll();
            runOnUiThread(() -> {
                branches.clear();
                branches.addAll(loaded);
                adapter.setBranches(branches);
                continueButton.setEnabled(!branches.isEmpty());
                // لو مفيش فروع لسه نعرض نص الحالة الفارغة بدل القائمة الفاضية.
                showEmpty(findViewById(R.id.emptyText), findViewById(R.id.branchesRecycler), branches.isEmpty());
            });
        });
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
