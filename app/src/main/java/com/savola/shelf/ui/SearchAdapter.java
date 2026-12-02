/*
 * SearchAdapter.java
 * الملف ده بيعمل إيه: Adapter نتائج البحث العام — بيحوّل كل نتيجة (SearchResult)
 * لصف فيه نوع النتيجة (صنف/نوع/منتج) وعنوانها ومسارها، والضغط عليها
 * بيفتح الشاشة المناسبة لنوعها.
 * بيتكلم مع مين: مع BaseActivity.setupGlobalSearch (اللي بيركّبه)، ومع
 * SearchHelper (مصدر النتائج)، ومع CategoryActivity و TypeActivity
 * و ProductGridActivity و ProductDetailActivity (وجهات الضغط).
 * أهم حاجة ممكن تتعدل فيه: وجهة الضغط لكل نوع نتيجة.
 */
package com.savola.shelf.ui;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.savola.shelf.R;
import com.savola.shelf.data.AppDatabase;
import com.savola.shelf.data.Category;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter لعرض نتائج البحث العام في RecyclerView.
 */
public class SearchAdapter extends RecyclerView.Adapter<SearchAdapter.ViewHolder> {

    // كلمات نوع النتيجة ("صنف" / "نوع" / "منتج"): دي كلمات واجهة قصيرة
    // وثابتة، ومحطوطة كثوابت في الكود حسب العقد (مش نصوص من strings.xml).
    /** تسمية نتيجة الصنف. */
    private static final String TYPE_LABEL_CATEGORY = "صنف";
    /** تسمية نتيجة النوع. */
    private static final String TYPE_LABEL_TYPE = "نوع";
    /** تسمية نتيجة المنتج. */
    private static final String TYPE_LABEL_PRODUCT = "منتج";

    /** السياق (عشان نفتح الشاشات منه). */
    private final Context context;

    /** نسخة قاعدة البيانات (عشان نعرف الصنف ليه أنواع ولا لأ عند الضغط عليه). */
    private final AppDatabase db;

    /** نتائج البحث المعروضة حالياً. */
    private List<SearchResult> results = new ArrayList<>();

    /**
     * الفرع الحالي (سياق فتح النتائج): الأسعار بتختلف من فرع لفرع،
     * فلما المستخدم يدوس على منتج من نتائج البحث بنفتح تفاصيله بأسعار
     * الفرع اللي هو واقف فيه دلوقتي — البحث نفسه عام ومش مقيّد بفرع.
     * بيتحدد من BaseActivity.setupGlobalSearch.
     */
    private long contextBranchId = 0;

    /**
     * ينشئ الـ Adapter.
     * @param context السياق.
     * @param db نسخة قاعدة البيانات.
     */
    public SearchAdapter(Context context, AppDatabase db) {
        this.context = context;
        this.db = db;
    }

    /**
     * يحدد الفرع الحالي اللي نتائج البحث هتتفتح جواه (سياق الأسعار).
     * @param branchId رقم الفرع الحالي.
     */
    public void setContextBranchId(long branchId) {
        this.contextBranchId = branchId;
    }

    /**
     * يرجع رقم الفرع اللي نتيجة معينة تتفتح جواه: الفرع الحالي
     * (السياق) لو متحدد، وإلا رقم الفرع المتخزن في النتيجة نفسها.
     * @param result النتيجة.
     * @return رقم الفرع.
     */
    private long branchForResult(SearchResult result) {
        return contextBranchId > 0 ? contextBranchId : result.branchId;
    }

    /**
     * يحدّث نتائج البحث المعروضة ويعيد رسم القائمة.
     * @param results القائمة الجديدة.
     */
    public void setResults(List<SearchResult> results) {
        this.results = results != null ? results : new ArrayList<>();
        notifyDataSetChanged();
    }

    /**
     * ينشئ ViewHolder جديد (صف نتيجة فاضي) لما الـ RecyclerView يحتاجه.
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_search_result, parent, false);
        return new ViewHolder(view);
    }

    /**
     * يملى صف نتيجة ببياناتها: نوع النتيجة وعنوانها ومسارها،
     * والضغط على الصف بيفتح الشاشة المناسبة لنوع النتيجة.
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final SearchResult result = results.get(position);

        // تسمية نوع النتيجة حسب نوعها.
        String typeLabel;
        if (result.kind == SearchResult.Kind.CATEGORY) {
            typeLabel = TYPE_LABEL_CATEGORY;
        } else if (result.kind == SearchResult.Kind.TYPE) {
            typeLabel = TYPE_LABEL_TYPE;
        } else {
            typeLabel = TYPE_LABEL_PRODUCT;
        }
        holder.resultType.setText(typeLabel);
        holder.resultTitle.setText(result.title);
        holder.resultPath.setText(result.path);

        holder.itemView.setOnClickListener(v -> onResultClicked(result));
    }

    /**
     * يفتح الشاشة المناسبة لنتيجة بحث حسب نوعها:
     * منتج → تفاصيل المنتج، نوع → شبكة منتجات النوع،
     * صنف → شاشة الأنواع لو ليه أنواع وإلا شبكة منتجاته مباشرة.
     * @param result النتيجة اللي اتداس عليها.
     */
    private void onResultClicked(final SearchResult result) {
        // النتائج بتتفتح في الفرع الحالي (سياق الأسعار) — شوف branchForResult.
        final long branchId = branchForResult(result);
        if (result.kind == SearchResult.Kind.PRODUCT) {
            // منتج: نفتح تفاصيله مباشرة في الفرع الحالي — سعره وحالته
            // بيتعرضوا من الفرع ده، ولو لسه متسعّرش فيه بيظهر سعره الافتراضي.
            Intent intent = new Intent(context, ProductDetailActivity.class);
            intent.putExtra(BaseActivity.EXTRA_BRANCH_ID, branchId);
            intent.putExtra(BaseActivity.EXTRA_PRODUCT_ID, result.productId);
            context.startActivity(intent);
        } else if (result.kind == SearchResult.Kind.TYPE) {
            // نوع زيت: نفتح شبكة منتجات النوع ده.
            Intent intent = new Intent(context, ProductGridActivity.class);
            intent.putExtra(BaseActivity.EXTRA_BRANCH_ID, branchId);
            intent.putExtra(BaseActivity.EXTRA_CATEGORY_ID, result.categoryId);
            intent.putExtra(BaseActivity.EXTRA_TYPE_ID, result.typeId);
            context.startActivity(intent);
        } else {
            // صنف: لازم نعرف الأول ليه أنواع ولا لأ، وده استعلام قاعدة
            // بيانات فلازم يتنفذ على Background Thread.
            AppDatabase.databaseWriteExecutor.execute(() -> {
                Category category = db.categoryDao().getById(result.categoryId);
                // لو الصنف اتمسح مثلاً ومبقاش موجود، منعملش حاجة.
                if (category == null) {
                    return;
                }
                Intent intent;
                if (category.hasTypes) {
                    // ليه أنواع: نفتح شاشة الأنواع.
                    intent = new Intent(context, TypeActivity.class);
                } else {
                    // ملهوش أنواع: نفتح شبكة منتجاته مباشرة (typeId = صفر).
                    intent = new Intent(context, ProductGridActivity.class);
                    intent.putExtra(BaseActivity.EXTRA_TYPE_ID, 0);
                }
                intent.putExtra(BaseActivity.EXTRA_BRANCH_ID, branchId);
                intent.putExtra(BaseActivity.EXTRA_CATEGORY_ID, result.categoryId);
                context.startActivity(intent);
            });
        }
    }

    /**
     * @return عدد نتائج البحث المعروضة.
     */
    @Override
    public int getItemCount() {
        return results.size();
    }

    /**
     * ViewHolder صف نتيجة البحث: بيمسك مراجع الـ Views من
     * item_search_result.xml مرة واحدة عشان الأداء.
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        /** نص نوع النتيجة (صنف / نوع / منتج). */
        final TextView resultType;
        /** نص عنوان النتيجة. */
        final TextView resultTitle;
        /** نص مسار النتيجة في الهرم. */
        final TextView resultPath;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            resultType = itemView.findViewById(R.id.resultType);
            resultTitle = itemView.findViewById(R.id.resultTitle);
            resultPath = itemView.findViewById(R.id.resultPath);
        }
    }
}
