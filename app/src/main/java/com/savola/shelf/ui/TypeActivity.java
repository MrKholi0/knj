/*
 * TypeActivity.java
 * الملف ده بيعمل إيه: شاشة أنواع الزيت — قائمة الأنواع (ذرة / عباد / خليط)
 * جوه صنف الزيت، مع خانة البحث العام فوقها. الضغط على نوع بيفتح
 * شبكة منتجات النوع ده.
 * بيتكلم مع مين: مع ProductTypeDao و CategoryDao و BranchDao، ومع
 * ProductGridActivity (وجهة الضغط)، ومع SearchHelper (البحث العام).
 * أهم حاجة ممكن تتعدل فيه: لو حبيت تضيف أنواع لصنف تاني غير الزيت،
 * شوف التعليق اللي في PresetData و Category.hasTypes — الشاشة دي
 * بتشتغل لأي صنف hasTypes بتاعته true.
 */
package com.savola.shelf.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.savola.shelf.R;
import com.savola.shelf.data.Branch;
import com.savola.shelf.data.Category;
import com.savola.shelf.data.ProductType;

import java.util.ArrayList;
import java.util.List;

/**
 * شاشة أنواع الزيت داخل صنف (حالياً الزيت بس).
 */
public class TypeActivity extends BaseActivity {

    /** رقم الفرع الحالي. */
    private long branchId;

    /** رقم الصنف الحالي (الزيت). */
    private long categoryId;

    /** قائمة الأنواع المعروضة حالياً. */
    private final List<ProductType> types = new ArrayList<>();

    /** Adapter قائمة الأنواع. */
    private TypeAdapter adapter;

    /** نص الـ breadcrumb (صنف > فرع). */
    private TextView breadcrumbText;

    /**
     * بتتنده أول ما الشاشة تتفتح: بناخد رقم الفرع والصنف من الـ Intent،
     * ونركّب القائمة والبحث، ونحمّل الأنواع.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_type);

        // زرار الرجوع (السهم) — بيرجع للأصناف (شوف BaseActivity.setupBackButton).
        setupBackButton();

        branchId = getIntent().getLongExtra(EXTRA_BRANCH_ID, -1);
        categoryId = getIntent().getLongExtra(EXTRA_CATEGORY_ID, -1);

        TextView titleText = findViewById(R.id.titleText);
        titleText.setText(R.string.types);
        breadcrumbText = findViewById(R.id.breadcrumbText);

        // قائمة الأنواع: الضغط على نوع بيفتح شبكة منتجاته.
        RecyclerView typesRecycler = findViewById(R.id.typesRecycler);
        typesRecycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TypeAdapter(types, type -> {
            Intent intent = new Intent(this, ProductGridActivity.class);
            intent.putExtra(EXTRA_BRANCH_ID, branchId);
            intent.putExtra(EXTRA_CATEGORY_ID, categoryId);
            intent.putExtra(EXTRA_TYPE_ID, type.id);
            startActivity(intent);
        });
        typesRecycler.setAdapter(adapter);

        // البحث العام: خانة البحث + قائمة النتائج (بتتبدل مع قائمة الأنواع).
        EditText searchEdit = findViewById(R.id.searchEdit);
        RecyclerView resultsRecycler = findViewById(R.id.resultsRecycler);
        setupGlobalSearch(searchEdit, resultsRecycler, typesRecycler, branchId);

        loadData();
    }

    /**
     * يحمّل اسم الفرع واسم الصنف (للـ breadcrumb) وأنواع الصنف مرتبة.
     */
    private void loadData() {
        runBg(() -> {
            Branch branch = db().branchDao().getById(branchId);
            Category category = db().categoryDao().getById(categoryId);
            List<ProductType> loaded = db().productTypeDao().getByCategory(categoryId);
            runOnUiThread(() -> {
                // الـ breadcrumb: "صنف > فرع" (مثلاً "زيت > فرع المعادي").
                String categoryName = category != null && category.name != null ? category.name : "";
                String branchName = branch != null && branch.name != null ? branch.name : "";
                if (!categoryName.isEmpty() && !branchName.isEmpty()) {
                    breadcrumbText.setText(categoryName + " > " + branchName);
                } else if (!categoryName.isEmpty()) {
                    breadcrumbText.setText(categoryName);
                } else {
                    breadcrumbText.setText(branchName);
                }
                types.clear();
                types.addAll(loaded);
                adapter.setTypes(types);
            });
        });
    }
}
