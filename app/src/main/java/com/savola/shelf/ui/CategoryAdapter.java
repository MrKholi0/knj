/*
 * CategoryAdapter.java
 * الملف ده بيعمل إيه: Adapter قائمة الأصناف — بيحوّل كل صنف (Category)
 * لصف في الـ RecyclerView فيه اسم الصنف بس.
 * بيتكلم مع مين: مع CategoryActivity، ومع Layout بتاع item_category.xml.
 * أهم حاجة ممكن تتعدل فيه: شكل صف الصنف من item_category.xml، مش من هنا.
 * ملحوظة: نص categoryHint في الـ Layout بيتخبى عمداً من هنا، لأن النصين
 * المقترحين ليه مش موجودين في strings.xml، والقاعدة إن كل نص ظاهر
 * للمستخدم لازم ييجي من strings.xml.
 */
package com.savola.shelf.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.savola.shelf.R;
import com.savola.shelf.data.Category;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter لعرض قائمة الأصناف (زيت / سمنة / زبدة / مكرونة) في RecyclerView.
 */
public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    /**
     * واجهة حدث الضغط على صنف: الشاشة بتقرر تفتح أنواع الزيت
     * ولا شبكة المنتجات مباشرة حسب hasTypes.
     */
    public interface OnCategoryClick {
        /**
         * بتتنده لما المستخدم يدوس على صنف.
         * @param category الصنف اللي اتداس عليه.
         */
        void onCategoryClick(Category category);
    }

    /** قائمة الأصناف المعروضة حالياً. */
    private List<Category> categories = new ArrayList<>();

    /** مستمع حدث الضغط على صنف. */
    private final OnCategoryClick listener;

    /**
     * ينشئ الـ Adapter.
     * @param categories قائمة الأصناف الأولى.
     * @param listener مستمع حدث الضغط على صنف.
     */
    public CategoryAdapter(List<Category> categories, OnCategoryClick listener) {
        if (categories != null) {
            this.categories = categories;
        }
        this.listener = listener;
    }

    /**
     * يحدّث قائمة الأصناف المعروضة ويعيد رسم القائمة.
     * @param categories القائمة الجديدة.
     */
    public void setCategories(List<Category> categories) {
        this.categories = categories != null ? categories : new ArrayList<>();
        notifyDataSetChanged();
    }

    /**
     * ينشئ ViewHolder جديد (صف صنف فاضي) لما الـ RecyclerView يحتاجه.
     */
    private RecyclerView attachedRecycler;

    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
        attachedRecycler = recyclerView;
    }

    @Override
    public void onDetachedFromRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onDetachedFromRecyclerView(recyclerView);
        attachedRecycler = null;
    }

    /**
     * ارتفاع الكارت: المساحة المتاحة مقسومة بالتساوي على عدد الكروت (بحد أدنى 88dp
     * وأقصى 180dp)، عشان الكروت تملا الشاشة من غير فراغ ضايع تحتها.
     */
    private void fitCardHeight(View itemView) {
        if (attachedRecycler == null || getItemCount() == 0) {
            return;
        }
        int total = attachedRecycler.getHeight()
                - attachedRecycler.getPaddingTop() - attachedRecycler.getPaddingBottom();
        if (total <= 0) {
            return;
        }
        float density = itemView.getResources().getDisplayMetrics().density;
        int margins = (int) (16 * density);
        int each = total / getItemCount() - margins;
        int h = Math.max((int) (88 * density), Math.min(each, (int) (180 * density)));
        ViewGroup.LayoutParams lp = itemView.getLayoutParams();
        if (lp != null && lp.height != h) {
            lp.height = h;
            itemView.setLayoutParams(lp);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);
        return new ViewHolder(view);
    }

    /**
     * يملى صف صنف ببياناته: الاسم بس، ونخفي سطر التلميح (categoryHint)
     * عشان مفيش نص معتمد ليه في strings.xml.
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final Category category = categories.get(position);
        fitCardHeight(holder.itemView);
        holder.categoryName.setText(category.name);
        // التلميح بيتخبى عمداً: النصان المقترحان ("له أنواع" / "منتجات مباشرة")
        // مش موجودين في strings.xml، وممنوع نكتب نص عربي مباشرة في الكود.
        holder.categoryHint.setVisibility(View.GONE);
        // الضغط على الصف كله بيفتح الصنف.
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCategoryClick(category);
            }
        });
    }

    /**
     * @return عدد الأصناف المعروضة.
     */
    @Override
    public int getItemCount() {
        return categories.size();
    }

    /**
     * ViewHolder صف الصنف: بيمسك مراجع الـ Views من item_category.xml
     * مرة واحدة عشان الأداء.
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        /** نص اسم الصنف. */
        final TextView categoryName;
        /** سطر التلميح (بيتخبى من الـ Adapter، شوف onBindViewHolder). */
        final TextView categoryHint;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            categoryName = itemView.findViewById(R.id.categoryName);
            categoryHint = itemView.findViewById(R.id.categoryHint);
        }
    }
}
