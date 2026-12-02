/*
 * PriceLogAdapter.java
 * الملف ده بيعمل إيه: Adapter سجل الأسعار — بيحوّل كل سطر في السجل (PriceLog)
 * لصف فيه التاريخ والسعر و Badge التغيير (زاد / نزل / ثابت) مقارنة بالسطر
 * اللي قبله (الأقدم منه).
 * بيتكلم مع مين: مع ProductDetailActivity، ومع Layout بتاع item_price_log.xml،
 * ومع Fmt (لتنسيق التاريخ والسعر).
 * أهم حاجة ممكن تتعدل فيه: ألوان الـ Badge من colors.xml، مش من هنا
 * (الألوان هنا بتتاخد من Resources مش من قيم ثابتة).
 */
package com.savola.shelf.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.savola.shelf.R;
import com.savola.shelf.data.PriceLog;
import com.savola.shelf.util.Fmt;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter لعرض سجل الأسعار من الأحدث للأقدم في RecyclerView.
 * <p>
 * القائمة لازم تيجي مرتبة من الأحدث للأقدم (ده ترتيب استعلام
 * PriceLogDao.getForProduct أصلاً)، لأن الـ Badge بتاع كل سطر بيتحسب
 * من الفرق بينه وبين السطر اللي بعده في القائمة (الأقدم منه).
 * </p>
 */
public class PriceLogAdapter extends RecyclerView.Adapter<PriceLogAdapter.ViewHolder> {

    /** سجل الأسعار المعروض حالياً (من الأحدث للأقدم). */
    private List<PriceLog> logs = new ArrayList<>();

    /**
     * ينشئ الـ Adapter.
     * @param logs سجل الأسعار الأول (من الأحدث للأقدم).
     */
    public PriceLogAdapter(List<PriceLog> logs) {
        if (logs != null) {
            this.logs = logs;
        }
    }

    /**
     * يحدّث سجل الأسعار المعروض ويعيد رسم القائمة.
     * @param logs القائمة الجديدة (من الأحدث للأقدم).
     */
    public void setLogs(List<PriceLog> logs) {
        this.logs = logs != null ? logs : new ArrayList<>();
        notifyDataSetChanged();
    }

    /**
     * يرجّع تسمية يوم التاريخ: "النهاردة" لو النهاردة، "أمس" لو أمس،
     * وإلا التاريخ المختصر (مثلاً "٢٥ نوفمبر").
     * <p>
     * الدالة دي Public و Static عشان شاشة التفاصيل بتستخدمها برضه
     * في سطر "آخر تسجيل"، فمفيش داعي نكرر نفس المنطق في مكانين.
     * </p>
     * @param context السياق (عشان نجيب نص "النهاردة"/"أمس" من strings.xml).
     * @param timestamp وقت السطر بالميللي ثانية.
     * @return تسمية اليوم بالعربي.
     */
    public static String dayLabel(Context context, long timestamp) {
        long todayStart = Fmt.startOfDay(System.currentTimeMillis());
        long dayStart = Fmt.startOfDay(timestamp);
        if (dayStart == todayStart) {
            return context.getString(R.string.today);
        }
        // أمس = بداية النهاردة ناقص يوم كامل بالميللي ثانية.
        if (dayStart == todayStart - 24L * 60 * 60 * 1000) {
            return context.getString(R.string.yesterday);
        }
        return Fmt.formatDateShort(timestamp);
    }

    /**
     * ينشئ ViewHolder جديد (صف سجل فاضي) لما الـ RecyclerView يحتاجه.
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_price_log, parent, false);
        return new ViewHolder(view);
    }

    /**
     * يملى صف سجل ببياناته: التاريخ + الوقت، والسعر، و Badge التغيير.
     * <p>
     * الـ Badge بيتحسب من الفرق مع السطر اللي بعده في القائمة (الأقدم):
     * زاد → أحمر مع الفرق، نزل → أخضر مع الفرق، ثابت → رمادي.
     * أقدم سطر في القائمة مفيش أقدم منه يتقارن بيه، فبياخد "ثابت".
     * </p>
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PriceLog log = logs.get(position);
        Context context = holder.itemView.getContext();

        // التاريخ: تسمية اليوم (النهاردة/أمس/التاريخ) + الوقت.
        holder.logDate.setText(dayLabel(context, log.timestamp) + " " + Fmt.formatTime(log.timestamp));
        holder.logPrice.setText(Fmt.formatPriceValue(log.price));

        // حساب الـ Badge من الفرق مع السطر الأقدم (اللي بعده في القائمة).
        if (position == logs.size() - 1) {
            // أقدم سطر: مفيش سطر أقدم منه، فمفيش تغيير محسوب.
            setBadge(holder, context.getString(R.string.price_same),
                    R.drawable.bg_badge_same, R.color.price_same_text);
        } else {
            PriceLog older = logs.get(position + 1);
            int diff = log.price - older.price;
            if (diff > 0) {
                // السعر زاد عن المرة اللي قبله: Badge أحمر بالفرق.
                setBadge(holder, context.getString(R.string.price_up, Fmt.formatPriceValue(diff)),
                        R.drawable.bg_badge_up, R.color.price_up_text);
            } else if (diff < 0) {
                // السعر نزل: Badge أخضر بالفرق (بالموجب عشان النص يبقى "نزل ٥ ج.م").
                setBadge(holder, context.getString(R.string.price_down, Fmt.formatPriceValue(-diff)),
                        R.drawable.bg_badge_down, R.color.price_down_text);
            } else {
                // نفس السعر بالظبط: ثابت.
                setBadge(holder, context.getString(R.string.price_same),
                        R.drawable.bg_badge_same, R.color.price_same_text);
            }
        }
    }

    /**
     * يظبط نص وألوان الـ Badge بتاع سطر سجل (الخلفية مستديرة 12dp).
     * @param holder الـ ViewHolder بتاع الصف.
     * @param text نص الـ Badge.
     * @param bgDrawableRes خلفية الـ Badge المستديرة (من res/drawable).
     * @param textColorRes لون نص الـ Badge (من colors.xml).
     */
    private void setBadge(ViewHolder holder, String text, int bgDrawableRes, int textColorRes) {
        Context context = holder.itemView.getContext();
        holder.changeBadge.setText(text);
        holder.changeBadge.setBackgroundResource(bgDrawableRes);
        holder.changeBadge.setTextColor(ContextCompat.getColor(context, textColorRes));
    }

    /**
     * @return عدد سطور السجل المعروضة.
     */
    @Override
    public int getItemCount() {
        return logs.size();
    }

    /**
     * ViewHolder صف السجل: بيمسك مراجع الـ Views من item_price_log.xml
     * مرة واحدة عشان الأداء.
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        /** نص التاريخ والوقت. */
        final TextView logDate;
        /** نص السعر. */
        final TextView logPrice;
        /** نص Badge التغيير (زاد / نزل / ثابت). */
        final TextView changeBadge;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            logDate = itemView.findViewById(R.id.logDate);
            logPrice = itemView.findViewById(R.id.logPrice);
            changeBadge = itemView.findViewById(R.id.changeBadge);
        }
    }
}
