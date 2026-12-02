/*
 * TypeAdapter.java
 * الملف ده بيعمل إيه: Adapter قائمة أنواع الزيت — بيحوّل كل نوع (ProductType)
 * لصف في الـ RecyclerView فيه اسم النوع بس.
 * بيتكلم مع مين: مع TypeActivity، ومع Layout بتاع item_type.xml.
 * أهم حاجة ممكن تتعدل فيه: شكل صف النوع من item_type.xml، مش من هنا.
 */
package com.savola.shelf.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.savola.shelf.R;
import com.savola.shelf.data.ProductType;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter لعرض قائمة أنواع الزيت (ذرة / عباد / خليط) في RecyclerView.
 */
public class TypeAdapter extends RecyclerView.Adapter<TypeAdapter.ViewHolder> {

    /**
     * واجهة حدث الضغط على نوع: الشاشة بتفتح شبكة منتجات النوع ده.
     */
    public interface OnTypeClick {
        /**
         * بتتنده لما المستخدم يدوس على نوع زيت.
         * @param type النوع اللي اتداس عليه.
         */
        void onTypeClick(ProductType type);
    }

    /** قائمة الأنواع المعروضة حالياً. */
    private List<ProductType> types = new ArrayList<>();

    /** مستمع حدث الضغط على نوع. */
    private final OnTypeClick listener;

    /**
     * ينشئ الـ Adapter.
     * @param types قائمة الأنواع الأولى.
     * @param listener مستمع حدث الضغط على نوع.
     */
    public TypeAdapter(List<ProductType> types, OnTypeClick listener) {
        if (types != null) {
            this.types = types;
        }
        this.listener = listener;
    }

    /**
     * يحدّث قائمة الأنواع المعروضة ويعيد رسم القائمة.
     * @param types القائمة الجديدة.
     */
    public void setTypes(List<ProductType> types) {
        this.types = types != null ? types : new ArrayList<>();
        notifyDataSetChanged();
    }

    /**
     * ينشئ ViewHolder جديد (صف نوع فاضي) لما الـ RecyclerView يحتاجه.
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
                .inflate(R.layout.item_type, parent, false);
        return new ViewHolder(view);
    }

    /**
     * يملى صف نوع ببياناته: اسم النوع، والضغط على الصف بيفتح شبكة منتجاته.
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final ProductType type = types.get(position);
        fitCardHeight(holder.itemView);
        holder.typeName.setText(type.name);
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTypeClick(type);
            }
        });
    }

    /**
     * @return عدد الأنواع المعروضة.
     */
    @Override
    public int getItemCount() {
        return types.size();
    }

    /**
     * ViewHolder صف النوع: بيمسك مرجع نص الاسم من item_type.xml
     * مرة واحدة عشان الأداء.
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        /** نص اسم النوع. */
        final TextView typeName;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            typeName = itemView.findViewById(R.id.typeName);
        }
    }
}
