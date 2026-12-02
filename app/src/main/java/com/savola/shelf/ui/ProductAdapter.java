/*
 * ProductAdapter.java
 * الملف ده بيعمل إيه: Adapter شبكة المنتجات — بيحوّل كل منتج (Product)
 * لكارت فيه 4 حاجات بس: صورة، اسم، حجم، سعر حالي (ولا حاجة تانية).
 * بيتكلم مع مين: مع ProductGridActivity، ومع Layout بتاع item_product.xml،
 * ومع PhotoLoader (لتحميل صورة المنتج) و Fmt (لتنسيق السعر).
 * أهم حاجة ممكن تتعدل فيه: شكل كارت المنتج من item_product.xml، مش من هنا.
 */
package com.savola.shelf.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.savola.shelf.R;
import com.savola.shelf.data.Product;
import com.savola.shelf.util.Fmt;
import com.savola.shelf.util.PhotoLoader;
import com.savola.shelf.util.ShelfLife;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Adapter لعرض شبكة المنتجات (عمودين) في RecyclerView.
 * <p>
 * السعر الحالي مش متخزن في المنتج نفسه (لأن السعر مختلف من فرع لفرع)،
 * فالشاشة بتبعت خريطة (productId ← السعر الحالي في الفرع)، والـ Adapter
 * بياخد منها السعر، ولو المنتج مش في الخريطة بيستخدم السعر الافتراضي
 * بتاع المنتج (defaultPrice).
 * </p>
 */
public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    /**
     * واجهة حدث الضغط على منتج: الشاشة بتفتح تفاصيل المنتج ده.
     */
    public interface OnProductClick {
        /**
         * بتتنده لما المستخدم يدوس على كارت منتج.
         * @param product المنتج اللي اتداس عليه.
         */
        void onProductClick(Product product);
    }

    /** قائمة المنتجات المعروضة حالياً. */
    private List<Product> products = new ArrayList<>();

    /** خريطة السعر الحالي: رقم المنتج ← سعره في الفرع الحالي. */
    private Map<Long, Integer> prices = new HashMap<>();

    /** مستمع حدث الضغط على منتج. */
    private Map<Long, Integer> expiryDays = new HashMap<>();

    private boolean anyLabel = false;

    private final OnProductClick listener;

    /**
     * ينشئ الـ Adapter.
     * @param products قائمة المنتجات الأولى.
     * @param prices خريطة الأسعار الحالية (ممكن تبقى فاضية).
     * @param listener مستمع حدث الضغط على منتج.
     */
    public ProductAdapter(List<Product> products, Map<Long, Integer> prices,
                          OnProductClick listener) {
        if (products != null) {
            this.products = products;
        }
        if (prices != null) {
            this.prices = prices;
        }
        this.listener = listener;
    }

    /**
     * يحدّث قائمة المنتجات وخريطة الأسعار ويعيد رسم الشبكة.
     * @param products القائمة الجديدة.
     * @param prices خريطة الأسعار الحالية الجديدة.
     */
    public void setProducts(List<Product> products, Map<Long, Integer> prices) {
        setProducts(products, prices, null);
    }

    /**
     * يحدّث القائمة والأسعار (الفعّالة) وأيام الصلاحية المتبقية لكل منتج.
     * لو أي منتج في القائمة ليه Label، بنحجز مكان الـ Label لكل الكروت
     * (INVISIBLE) عشان الكروت اللي جنب بعض تفضل على نفس الخط.
     */
    public void setProducts(List<Product> products, Map<Long, Integer> prices,
                            Map<Long, Integer> expiryDays) {
        this.products = products != null ? products : new ArrayList<>();
        this.prices = prices != null ? prices : new HashMap<>();
        this.expiryDays = expiryDays != null ? expiryDays : new HashMap<>();
        anyLabel = false;
        for (Product p : this.products) {
            if (labelFor(p.id) != null) {
                anyLabel = true;
                break;
            }
        }
        notifyDataSetChanged();
    }

    /** نص الـ Label للمنتج، أو null لو الصلاحية مش قريبة / مش مسجّلة. */
    private String labelFor(Context context, long productId) {
        Integer days = expiryDays.get(productId);
        if (days == null || days > ShelfLife.NEAR_EXPIRY_DAYS) {
            return null;
        }
        if (days < 0) {
            return context.getString(R.string.label_expired);
        } else if (days == 0) {
            return context.getString(R.string.label_expires_today);
        }
        return context.getString(R.string.label_near_expiry, days);
    }

    private String labelFor(long productId) {
        Integer days = expiryDays.get(productId);
        return (days == null || days > ShelfLife.NEAR_EXPIRY_DAYS) ? null : "";
    }

    /**
     * ينشئ ViewHolder جديد (كارت منتج فاضي) لما الـ RecyclerView يحتاجه.
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ViewHolder(view);
    }

    /**
     * يملى كارت منتج ببياناته: الصورة والاسم والحجم والسعر الحالي.
     * <p>
     * السعر: بندوّر عليه في خريطة الأسعار الأول، ولو ملقيناهوش
     * (يعني المنتج لسه متسعّرش في الفرع ده) بنعرض السعر الافتراضي.
     * </p>
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final Product product = products.get(position);

        // الصورة من ProductPhotos عن طريق PhotoLoader (وفيه Placeholder لو مفيش صورة).
        PhotoLoader.loadProduct(holder.productImage, product);
        holder.productName.setText(product.name);
        holder.productSize.setText(product.size);

        // السعر الحالي من الخريطة، أو الافتراضي لو مش موجود.
        Integer currentPrice = prices.get(product.id);
        int price = currentPrice != null ? currentPrice : product.defaultPrice;
        holder.productPrice.setText(Fmt.formatPriceValue(price));

        // الضغط على الكارت كله بيفتح تفاصيل المنتج.
        // Label حالة الصلاحية فوق الكارت مباشرة (لو قربت أو انتهت).
        String label = labelFor(holder.itemView.getContext(), product.id);
        if (label != null) {
            Integer days = expiryDays.get(product.id);
            holder.expiryLabel.setText(label);
            holder.expiryLabel.setBackgroundResource(days != null && days < 0
                    ? R.drawable.bg_pill_red : R.drawable.bg_pill_amber);
            holder.expiryLabel.setTextColor(ContextCompat.getColor(holder.itemView.getContext(),
                    days != null && days < 0 ? R.color.error_text : R.color.label_warn_text));
            holder.expiryLabel.setVisibility(View.VISIBLE);
        } else {
            holder.expiryLabel.setVisibility(anyLabel ? View.INVISIBLE : View.GONE);
            holder.expiryLabel.setText(R.string.label_expired);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onProductClick(product);
            }
        });
    }

    /**
     * @return عدد المنتجات المعروضة.
     */
    @Override
    public int getItemCount() {
        return products.size();
    }

    /**
     * ViewHolder كارت المنتج: بيمسك مراجع الـ Views من item_product.xml
     * مرة واحدة عشان الأداء.
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        /** صورة المنتج. */
        final ImageView productImage;
        /** نص اسم المنتج. */
        final TextView productName;
        /** نص حجم المنتج (مثلاً "1 لتر"). */
        final TextView productSize;
        /** نص السعر الحالي. */
        final TextView productPrice;
        final TextView expiryLabel;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.productImage);
            productName = itemView.findViewById(R.id.productName);
            productSize = itemView.findViewById(R.id.productSize);
            productPrice = itemView.findViewById(R.id.productPrice);
            expiryLabel = itemView.findViewById(R.id.expiryLabel);
        }
    }
}
