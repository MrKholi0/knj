/*
 * BranchAdapter.java
 * الملف ده بيعمل إيه: Adapter قائمة الفروع — بيحوّل كل فرع (Branch) لكارت
 * في الـ RecyclerView فيه: اسم الفرع (يمين) + سلسلته تحته + لوجو السلسلة
 * (يسار) + زرارا تعديل وحذف (مخفيين، بيظهروا بالضغط المطوّل على الكارت بس).
 * بيتكلم مع مين: مع MainActivity و BranchSetupActivity و SettingsActivity،
 * ومع Layout بتاع item_branch.xml، ومع ChainData (لوجو السلسلة ولونها).
 * أهم حاجة ممكن تتعدل فيه: شكل كارت الفرع من item_branch.xml،
 * ولون الـ Border بيتحسب هنا من لون السلسلة (تلميح فاتح جداً — شوف BORDER_LIGHTNESS تحت)،
 * واللوجوهات من ChainData.java.
 */
package com.savola.shelf.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;
import androidx.recyclerview.widget.RecyclerView;

import com.savola.shelf.R;
import com.savola.shelf.data.Branch;
import com.savola.shelf.data.ChainData;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter لعرض قائمة الفروع في RecyclerView.
 * <p>
 * زرارا التعديل والحذف مخفيين افتراضياً: بيظهروا بس لما المستخدم يعمل
 * ضغطة مطوّلة (Long Press) على كارت فرع، والضغطة على أي كارت تاني
 * بتخفيهم تاني. في شاشة الإعداد الأولى (BranchSetupActivity) الأزرار
 * مش بتظهر خالص لأن المستخدم هناك بيختار فرع بس.
 * </p>
 */
public class BranchAdapter extends RecyclerView.Adapter<BranchAdapter.ViewHolder> {

    // ✏️ درجة تفتيح الـ Border: 0.75 يعني الـ Border 75% أبيض و25% لون السلسلة
    // (تلميح فاتح جداً). قلّل الرقم (مثلاً 0.5) لو حبيت الـ Border أوضح،
    // وزوّده (مثلاً 0.9) لو حبيته أخف.
    /** نسبة الأبيض في لون الـ Border بتاع كارت الفرع. */
    private static final float BORDER_LIGHTNESS = 0.75f;

    /**
     * واجهة الأحداث بتاعة الفرع: الضغط على الكارت، أو زرار التعديل، أو زرار الحذف.
     * الشاشة اللي بتستخدم الـ Adapter بتنفذ الواجهة دي وتقرر تعمل إيه في كل حدث.
     */
    public interface OnBranchAction {
        /**
         * بتتنده لما المستخدم يدوس على كارت الفرع (اختيار الفرع الحالي).
         * @param branch الفرع اللي اتداس عليه.
         */
        void onBranchClick(Branch branch);

        /**
         * بتتنده لما المستخدم يدوس زرار التعديل بتاع فرع.
         * @param branch الفرع اللي هيتعدل.
         */
        void onEdit(Branch branch);

        /**
         * بتتنده لما المستخدم يدوس زرار الحذف بتاع فرع.
         * @param branch الفرع اللي هيتحذف.
         */
        void onDelete(Branch branch);
    }

    /** قائمة الفروع المعروضة حالياً. */
    private List<Branch> branches = new ArrayList<>();

    /** مستمع الأحداث (ممكن يبقى null لو الشاشة مش عايزة أحداث). */
    private final OnBranchAction listener;

    /** هل زرارا التعديل والحذف مسموح يظهروا (بالضغط المطوّل) ولا لأ. */
    private final boolean showActions;

    /**
     * رقم الفرع اللي زرارا التعديل والحذف ظاهرين عليه دلوقتي (-1 = مفيش).
     * الضغطة المطوّلة على كارت بتثبّت الرقم ده، وأي ضغطة تانية بتصفّره.
     */
    private int actionsVisiblePosition = -1;

    /**
     * ينشئ الـ Adapter مع مستمع أحداث، وزرارا التعديل والحذف بيظهروا
     * تلقائياً لو فيه مستمع.
     * @param branches قائمة الفروع الأولى.
     * @param listener مستمع الأحداث، أو null.
     */
    public BranchAdapter(List<Branch> branches, OnBranchAction listener) {
        this(branches, listener, listener != null);
    }

    /**
     * ينشئ الـ Adapter مع تحكم صريح في ظهور زراري التعديل والحذف.
     * @param branches قائمة الفروع الأولى.
     * @param listener مستمع الأحداث، أو null.
     * @param showActions true عشان زرارا التعديل والحذف يظهروا (بالضغط المطوّل).
     */
    public BranchAdapter(List<Branch> branches, OnBranchAction listener, boolean showActions) {
        if (branches != null) {
            this.branches = branches;
        }
        this.listener = listener;
        this.showActions = showActions;
    }

    /**
     * يحدّث قائمة الفروع المعروضة ويعيد رسم القائمة.
     * @param branches القائمة الجديدة.
     */
    public void setBranches(List<Branch> branches) {
        this.branches = branches != null ? branches : new ArrayList<>();
        actionsVisiblePosition = -1;
        notifyDataSetChanged();
    }

    /**
     * ينشئ ViewHolder جديد (كارت فرع فاضي) لما الـ RecyclerView يحتاجه.
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_branch, parent, false);
        return new ViewHolder(view);
    }

    /**
     * يملى كارت فرع ببياناته: الاسم والسلسلة واللوجو، وإظهار/إخفاء
     * زراري التعديل والحذف، وتركيب الضغطات (العادية والمطوّلة).
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final Branch branch = branches.get(position);
        holder.branchName.setText(branch.name);

        // السلسلة: الاسم المتخزن في Branch.chain، ولو null أو فاضي يبقى "تجزئة".
        String chain = ChainData.normalize(branch.chain);
        holder.chainText.setText(chain);
        // اللوجو: من ChainData حسب السلسلة (ملفات res/drawable/chain_*.xml).
        holder.chainLogo.setImageResource(ChainData.getLogoRes(chain));
        // الـ Border: تلميح فاتح جداً من لون السلسلة (لون اللوجو مفتّح للأبيض)،
        // فكل فرع حدوده بلون سلسلته من غير ما اللون يبقى صارخ.
        int chainColor = ContextCompat.getColor(holder.itemView.getContext(),
                ChainData.getColorRes(chain));

        // الكارت بياخد لونه الأساسي من لون لوجو السلسلة، واللون ده بيتحط خلفية للكارت.
        holder.card.setCardBackgroundColor(chainColor);
        holder.card.setStrokeColor(chainColor);

        // لون النص والأيقونات: الأبيض أو الغامق حسب الأوضح (أعلى تباين) على لون الكارت.
        int darkText = 0xFF101828;
        int onCard = ColorUtils.calculateContrast(android.graphics.Color.WHITE, chainColor)
                >= ColorUtils.calculateContrast(darkText, chainColor)
                ? android.graphics.Color.WHITE : darkText;
        holder.branchName.setTextColor(onCard);
        holder.chainText.setTextColor(onCard);
        android.content.res.ColorStateList tint = android.content.res.ColorStateList.valueOf(onCard);
        holder.editButton.setImageTintList(tint);
        holder.deleteButton.setImageTintList(tint);
        holder.chevron.setImageTintList(tint);

        // اللوجو جوه مربع بخلفية واضحة التباين: أبيض، أو غامق للوجو الأبيض.
        android.graphics.drawable.GradientDrawable tile = new android.graphics.drawable.GradientDrawable();
        tile.setColor(ChainData.needsDarkLogoTile(chain) ? 0xFF263238 : android.graphics.Color.WHITE);
        tile.setCornerRadius(holder.itemView.getResources().getDisplayMetrics().density * 14f);
        holder.chainLogo.setBackground(tile);

        boolean actionsVisible = showActions && actionsVisiblePosition == position;
        holder.editButton.setVisibility(actionsVisible ? View.VISIBLE : View.GONE);
        holder.deleteButton.setVisibility(actionsVisible ? View.VISIBLE : View.GONE);

        // الضغطة المطوّلة على الكارت: تُظهر/تخفي زراري التعديل والحذف للكارت ده.
        holder.itemView.setOnLongClickListener(v -> {
            if (!showActions) {
                // الشاشة دي مش سامحة بالأزرار (مثلاً شاشة الإعداد الأولى).
                return false;
            }
            // لو الأزرار ظاهرة على الكارت ده نخفيها، وإلا نظهرها ونخفي أي كارت تاني.
            actionsVisiblePosition = (actionsVisiblePosition == position) ? -1 : position;
            notifyDataSetChanged();
            return true;
        });

        // الضغط العادي على الكارت = اختيار الفرع (وبيخفي الأزرار لو كانت ظاهرة).
        holder.itemView.setOnClickListener(v -> {
            if (actionsVisiblePosition != -1) {
                actionsVisiblePosition = -1;
                notifyDataSetChanged();
            }
            if (listener != null) {
                listener.onBranchClick(branch);
            }
        });
        // زرار التعديل.
        holder.editButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEdit(branch);
            }
        });
        // زرار الحذف.
        holder.deleteButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDelete(branch);
            }
        });
    }

    /**
     * @return عدد الفروع المعروضة.
     */
    @Override
    public int getItemCount() {
        return branches.size();
    }

    /**
     * ViewHolder كارت الفرع: بيمسك مراجع الـ Views من item_branch.xml
     * مرة واحدة عشان الأداء (من غير findViewById مع كل رسمة).
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        /** الكارت نفسه (عشان نغيّر لون الـ Border حسب السلسلة). */
        final MaterialCardView card;
        /** نص اسم الفرع. */
        final TextView branchName;
        /** نص سلسلة المتاجر بتاعة الفرع. */
        final TextView chainText;
        /** صورة لوجو سلسلة المتاجر. */
        final ImageView chainLogo;
        final ImageView chevron;
        /** زرار تعديل الفرع (مخفي، بيظهر بالضغط المطوّل). */
        final ImageButton editButton;
        /** زرار حذف الفرع (مخفي، بيظهر بالضغط المطوّل). */
        final ImageButton deleteButton;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            card = (MaterialCardView) itemView;
            branchName = itemView.findViewById(R.id.branchName);
            chainText = itemView.findViewById(R.id.chainText);
            chainLogo = itemView.findViewById(R.id.chainLogo);
            chevron = itemView.findViewById(R.id.chevron);
            editButton = itemView.findViewById(R.id.editButton);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }
}
