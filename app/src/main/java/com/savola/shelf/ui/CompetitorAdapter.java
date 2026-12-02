/*
 * CompetitorAdapter.java
 * الملف ده بيعمل إيه: Adapter شريط أسعار المنافسين — بيحوّل كل منتج منافس
 * لكارت صغير فيه نقطة لون واسم المنافس وسعره، للقراءة بس (مفيش ضغط
 * ومفيش أي مقارنة أو فرق أو نسبة).
 * بيتكلم مع مين: مع ProductDetailActivity، ومع Layout بتاع item_competitor.xml،
 * ومع Fmt (لتنسيق السعر).
 * أهم حاجة ممكن تتعدل فيه: ألوان النقط بتاعة المنافسين من المصفوفة تحت.
 */
package com.savola.shelf.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.savola.shelf.R;
import com.savola.shelf.data.Product;
import com.savola.shelf.util.Fmt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Adapter لعرض أسعار المنافسين (للقراءة فقط) في RecyclerView أفقي.
 * <p>
 * كل منافس بياخد لون نقطة ثابت من اسمه (نفس الاسم = نفس اللون دايماً)،
 * والسعر بييجي من خريطة الأسعار الحالية في الفرع (أو السعر الافتراضي
 * لو المنافس لسه متسعّرش في الفرع ده).
 * </p>
 */
public class CompetitorAdapter extends RecyclerView.Adapter<CompetitorAdapter.ViewHolder> {

    // ✏️ عدّل هنا لتغيير ألوان نقط المنافسين: كل لون بصيغة ARGB
    // (أول رقمين FF يعني اللون معتم تماماً). اللون بيتختار من اسم المنافس.
    /** ألوان نقط المنافسين (بتتختار حسب hash الاسم). */
    private static final int[] DOT_COLORS = {
            0xFF0F766E, // أخضر مزرق (لون التطبيق الأساسي)
            0xFFFFA000, // كهرماني
            0xFF7B1FA2, // بنفسجي
            0xFF1565C0, // أزرق
            0xFFC62828, // أحمر
            0xFF2E7D32  // أخضر
    };

    /** قائمة منتجات المنافسين المعروضة حالياً. */
    private List<Product> competitors = new ArrayList<>();

    /** خريطة السعر الحالي: رقم المنتج ← سعره في الفرع الحالي. */
    private Map<Long, Integer> prices = new HashMap<>();

    /**
     * ينشئ الـ Adapter.
     * @param competitors قائمة منتجات المنافسين الأولى.
     * @param prices خريطة الأسعار الحالية (ممكن تبقى فاضية).
     */
    public CompetitorAdapter(List<Product> competitors, Map<Long, Integer> prices) {
        if (competitors != null) {
            this.competitors = competitors;
        }
        if (prices != null) {
            this.prices = prices;
        }
    }

    /**
     * يحدّث قائمة المنافسين وخريطة الأسعار ويعيد رسم الشريط.
     * @param competitors القائمة الجديدة.
     * @param prices خريطة الأسعار الحالية الجديدة.
     */
    public void setCompetitors(List<Product> competitors, Map<Long, Integer> prices) {
        this.competitors = competitors != null ? competitors : new ArrayList<>();
        this.prices = prices != null ? prices : new HashMap<>();
        notifyDataSetChanged();
    }

    /**
     * ينشئ ViewHolder جديد (كارت منافس فاضي) لما الـ RecyclerView يحتاجه.
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_competitor, parent, false);
        return new ViewHolder(view);
    }

    /**
     * يملى كارت منافس ببياناته: نقطة بلون ثابت من اسم المنافس،
     * واسم المنافس، وسعره الحالي (أو الافتراضي).
     * <p>
     * ملحوظة مهمة: مفيش أي OnClickListener هنا عمداً — الشريط للقراءة
     * بس حسب المواصفات، والضغط عليه مبيعملش حاجة.
     * </p>
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product competitor = competitors.get(position);

        // لون النقطة: بنحسبه من اسم الشركة (hash) عشان نفس المنافس
        // ياخد نفس اللون في كل مرة وفي كل شاشة.
        int colorIndex = 0;
        if (competitor.company != null) {
            colorIndex = Math.abs(competitor.company.hashCode()) % DOT_COLORS.length;
        }
        holder.colorDot.setBackgroundColor(DOT_COLORS[colorIndex]);

        holder.competitorName.setText(competitor.company);
        // السعر الحالي من الخريطة، أو الافتراضي لو مش موجود.
        Integer currentPrice = prices.get(competitor.id);
        int price = currentPrice != null ? currentPrice : competitor.defaultPrice;
        holder.competitorPrice.setText(Fmt.formatPriceValue(price));
    }

    /**
     * @return عدد المنافسين المعروضين.
     */
    @Override
    public int getItemCount() {
        return competitors.size();
    }

    /**
     * ViewHolder كارت المنافس: بيمسك مراجع الـ Views من item_competitor.xml
     * مرة واحدة عشان الأداء.
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        /** نقطة اللون بتاعة المنافس. */
        final View colorDot;
        /** نص اسم المنافس. */
        final TextView competitorName;
        /** نص سعر المنافس. */
        final TextView competitorPrice;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            colorDot = itemView.findViewById(R.id.colorDot);
            competitorName = itemView.findViewById(R.id.competitorName);
            competitorPrice = itemView.findViewById(R.id.competitorPrice);
        }
    }
}
