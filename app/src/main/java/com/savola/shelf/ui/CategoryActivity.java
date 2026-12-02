/*
 * CategoryActivity.java
 * الملف ده بيعمل إيه: شاشة الأصناف داخل فرع — قائمة الأصناف (زيت / سمنة /
 * زبدة / مكرونة) مع خانة البحث العام فوقها. الضغط على صنف ليه أنواع
 * (الزيت) بيفتح شاشة الأنواع، والصنف اللي ملهوش أنواع بيفتح شبكة
 * منتجاته مباشرة.
 * بيتكلم مع مين: مع CategoryDao و BranchDao، ومع TypeActivity و
 * ProductGridActivity (وجهات الضغط)، ومع SearchHelper (البحث العام).
 * أهم حاجة ممكن تتعدل فيه: مفيش حاجة، المنطق هنا ثابت حسب hasTypes.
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
import com.savola.shelf.data.Prefs;

import java.util.ArrayList;
import java.util.List;

/**
 * شاشة الأصناف داخل فرع.
 */
public class CategoryActivity extends BaseActivity {

    /** رقم الفرع الحالي (جاي من الـ Intent أو من Prefs). */
    private long branchId;

    /** قائمة الأصناف المعروضة حالياً. */
    private final List<Category> categories = new ArrayList<>();

    /** Adapter قائمة الأصناف. */
    private CategoryAdapter adapter;

    /** نص الـ breadcrumb (اسم الفرع). */
    private TextView breadcrumbText;

    /**
     * بتتنده أول ما الشاشة تتفتح: بناخد رقم الفرع من الـ Intent،
     * ونركّب القائمة والبحث، ونحمّل الأصناف.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        // زرار الرجوع (السهم) — بيرجع للفروع (شوف BaseActivity.setupBackButton).
        setupBackButton();

        // رقم الفرع: الأول من الـ Intent، ولو مش موجود ناخده من Prefs.
        branchId = getIntent().getLongExtra(EXTRA_BRANCH_ID, -1);
        if (branchId <= 0) {
            branchId = Prefs.getCurrentBranchId(this);
        }

        TextView titleText = findViewById(R.id.titleText);
        titleText.setText(R.string.categories);
        breadcrumbText = findViewById(R.id.breadcrumbText);

        // قائمة الأصناف.
        RecyclerView categoriesRecycler = findViewById(R.id.categoriesRecycler);
        categoriesRecycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CategoryAdapter(categories, category -> {
            if (category.hasTypes) {
                // الصنف ليه أنواع (الزيت): نفتح شاشة الأنواع الأول.
                Intent intent = new Intent(this, TypeActivity.class);
                intent.putExtra(EXTRA_BRANCH_ID, branchId);
                intent.putExtra(EXTRA_CATEGORY_ID, category.id);
                startActivity(intent);
            } else {
                // الصنف ملهوش أنواع: نفتح شبكة منتجاته مباشرة (typeId = صفر).
                Intent intent = new Intent(this, ProductGridActivity.class);
                intent.putExtra(EXTRA_BRANCH_ID, branchId);
                intent.putExtra(EXTRA_CATEGORY_ID, category.id);
                intent.putExtra(EXTRA_TYPE_ID, 0);
                startActivity(intent);
            }
        });
        categoriesRecycler.setAdapter(adapter);

        // البحث العام: خانة البحث + قائمة النتائج (بتتبدل مع قائمة الأصناف).
        EditText searchEdit = findViewById(R.id.searchEdit);
        RecyclerView resultsRecycler = findViewById(R.id.resultsRecycler);
        setupGlobalSearch(searchEdit, resultsRecycler, categoriesRecycler, branchId);

        loadData();
    }

    /**
     * يحمّل اسم الفرع (للـ breadcrumb) والأصناف مرتبة من قاعدة البيانات.
     */
    private void loadData() {
        runBg(() -> {
            Branch branch = db().branchDao().getById(branchId);
            List<Category> loaded = db().categoryDao().getAllOrdered();
            runOnUiThread(() -> {
                // الـ breadcrumb في الشاشة دي هو اسم الفرع بس.
                if (branch != null && branch.name != null) {
                    breadcrumbText.setText(branch.name);
                }
                categories.clear();
                categories.addAll(loaded);
                adapter.setCategories(categories);
            });
        });
    }
}
