/*
 * ProductGridActivity.java
 * الملف ده بيعمل إيه: شاشة شبكة المنتجات — بتعرض منتجات صنف (ونوع زيت
 * لو فيه) في شبكة عمودين، كل كارت فيه صورة واسم وحجم وسعر حالي.
 * فوق الشبكة: Segmented Control للتبديل بين منتجات الشركة ومنتجات المنافسين،
 * وخانة البحث العام، وسطر عدد النتائج وآخر تحديث. النوع (ذرة / عباد / خليط)
 * بيتختار من شاشة الأنواع قبل الدخول هنا — مفيش Chips للأنواع في الشاشة دي
 * (اتشالت حسب الطلب)، والشبكة بتعرض منتجات النوع المختار بس.
 * بيتكلم مع مين: مع ProductDao و ProductStateDao و ProductTypeDao و PriceLogDao،
 * ومع ProductDetailActivity (وجهة الضغط)، ومع SearchHelper (البحث).
 * أهم حاجة ممكن تتعدل فيه: رقم الصنف بتاع الزيت (OIL_CATEGORY_ID = 1)
 * — لو ترتيب الأصناف في PresetData اتغير، غيّر الرقم ده.
 */
package com.savola.shelf.ui;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.savola.shelf.R;
import com.savola.shelf.data.Branch;
import com.savola.shelf.data.Category;
import com.savola.shelf.data.Prefs;
import com.savola.shelf.data.PriceLog;
import com.savola.shelf.data.Product;
import com.savola.shelf.data.ProductState;
import com.savola.shelf.data.ProductType;
import com.savola.shelf.util.Fmt;
import com.savola.shelf.util.Pricing;
import com.savola.shelf.util.ShelfLife;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * شاشة شبكة المنتجات (عمودين) داخل صنف / نوع زيت.
 */
public class ProductGridActivity extends BaseActivity {

    // ✏️ هنا تغيّر رقم الصنف بتاع الزيت: الـ Chips بتاعة الأنواع بتظهر
    // بس لما categoryId يساوي الرقم ده. لازم يطابق ترتيب الأصناف في PresetData.
    /** رقم صنف الزيت في قاعدة البيانات (أول صنف في PresetData). */
    private static final long OIL_CATEGORY_ID = 1;

    /** رقم الفرع الحالي. */
    private long branchId;
    /** رقم الصنف الحالي. */
    private long categoryId;
    /** رقم نوع الزيت الحالي (صفر لو الصنف ملهوش أنواع). */
    private long typeId;

    /** هل نعرض منتجات الشركة (true) ولا منتجات المنافسين (false). */
    private boolean showCompany = true;

    /** كل منتجات الصنف/النوع الحالي (قبل فلترة الشركة/المنافسين). */
    private List<Product> allProducts = new ArrayList<>();
    /** خريطة السعر الحالي: رقم المنتج ← سعره في الفرع الحالي. */
    private Map<Long, Integer> prices = new HashMap<>();

    /** الأيام المتبقية للصلاحية لكل منتج له تاريخ إنتاج مسجّل (للـ Label فوق الكارت). */
    private Map<Long, Integer> expiryDays = new HashMap<>();

    /** اليوم اللي اتحسبت عليه الأسعار/الصلاحية — لو اتغير نعيد التحميل. */
    private long loadedDay = 0;
    /** أنواع الزيت (لاسم النوع في الـ breadcrumb) — فاضية لو الصنف مش الزيت. */
    private List<ProductType> oilTypes = new ArrayList<>();

    /** اسم الفرع والصنف (للـ breadcrumb والتسمية الصغيرة فوق العنوان). */
    private String branchName = "";
    private String categoryName = "";

    /** وقت آخر تسجيل سعر في الفرع (0 لو مفيش) — لسطر "آخر تحديث". */
    private long latestLogTimestamp = 0;

    /** Adapter شبكة المنتجات. */
    private ProductAdapter adapter;

    /** Views بتاعة الشاشة. */
    private TextView eyebrowText;
    private TextView breadcrumbText;
    private TextView resultsText;
    /** خيارا التبديل (Segmented Control) بين منتجات الشركة والمنافسين. */
    private TextView companyToggle;
    private TextView competitorToggle;
    private RecyclerView productsRecycler;

    /**
     * بتتنده أول ما الشاشة تتفتح: بناخد الأرقام من الـ Intent،
     * ونركّب الشبكة والتبديل والبحث، ونحمّل البيانات.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_grid);

        // زرار الرجوع (السهم) — بيرجع للأنواع أو الأصناف (شوف BaseActivity.setupBackButton).
        setupBackButton();

        branchId = getIntent().getLongExtra(EXTRA_BRANCH_ID, -1);
        categoryId = getIntent().getLongExtra(EXTRA_CATEGORY_ID, -1);
        typeId = getIntent().getLongExtra(EXTRA_TYPE_ID, 0);

        TextView titleText = findViewById(R.id.titleText);
        titleText.setText(R.string.products);
        eyebrowText = findViewById(R.id.eyebrowText);
        breadcrumbText = findViewById(R.id.breadcrumbText);
        resultsText = findViewById(R.id.resultsText);
        companyToggle = findViewById(R.id.companyToggle);
        competitorToggle = findViewById(R.id.competitorToggle);

        // الشبكة: عمودين، والضغط على كارت بيفتح تفاصيل المنتج.
        productsRecycler = findViewById(R.id.productsRecycler);
        productsRecycler.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new ProductAdapter(new ArrayList<>(), prices, product -> {
            Intent intent = new Intent(this, ProductDetailActivity.class);
            intent.putExtra(EXTRA_BRANCH_ID, branchId);
            intent.putExtra(EXTRA_PRODUCT_ID, product.id);
            startActivity(intent);
        });
        productsRecycler.setAdapter(adapter);

        // الـ Segmented Control للتبديل بين منتجات الشركة والمنافسين (الافتراضي: الشركة).
        // الضغط على خيار بيختاره ويلغي التاني — المنطق في applyFilter().
        companyToggle.setOnClickListener(v -> {
            showCompany = true;
            applyFilter();
        });
        competitorToggle.setOnClickListener(v -> {
            showCompany = false;
            applyFilter();
        });

        // البحث العام: خانة البحث + قائمة النتائج (بتتبدل مع الشبكة).
        // أثناء البحث بنخفي التبديل وسطر النتائج عشان نتائج البحث تاخد الشاشة.
        EditText searchEdit = findViewById(R.id.searchEdit);
        RecyclerView resultsRecycler = findViewById(R.id.resultsRecycler);
        setupGlobalSearch(searchEdit, resultsRecycler, productsRecycler, branchId,
                findViewById(R.id.toggleContainer), resultsText);

        loadData();
        // التحميل اللي في onCreate بيجيب أحدث الأسعار، فالعلامة (لو كانت
        // متسابة من جلسة قديمة) بتتلغي عشان onResume ميعيدش التحميل فوراً.
        Prefs.setPricesChanged(this, false);
    }

    /**
     * لما نرجع للشاشة دي من تفاصيل منتج نحدّث المنتجات والأسعار
     * بس لو اتسجّل سعر جديد فعلاً — الرجوع من غير تسجيل مبيعملش
     * استعلام قاعدة بيانات من جديد.
     */
    @Override
    protected void onResume() {
        super.onResume();
        // نعيد التحميل لو سعر اتغير، أو لو اليوم اتغير (عرض خلص / صلاحية قربت)
        // — الحساب بتاريخ الموبايل وقت العرض، من غير Timer.
        boolean dayChanged = loadedDay != 0
                && loadedDay != Fmt.startOfDay(System.currentTimeMillis());
        if (Prefs.isPricesChanged(this) || dayChanged) {
            Prefs.setPricesChanged(this, false);
            loadProducts();
        }
    }

    /**
     * يحمّل الأسماء (للـ breadcrumb) وأنواع الزيت (لاسمه في الـ breadcrumb)،
     * وبعدين يحمّل المنتجات.
     * <p>
     * ملحوظة: النوع بييجي من شاشة الأنواع (TypeActivity) في الـ Intent.
     * لو دخلنا على صنف الزيت من غير نوع محدد (حالة نادرة)، بنختار أول نوع
     * تلقائياً عشان الشبكة متبقاش فاضية — بس مفيش Chips للتبديل بين الأنواع
     * في الشاشة دي، التبديل بيتم من شاشة الأنواع.
     * </p>
     */
    private void loadData() {
        runBg(() -> {
            Branch branch = db().branchDao().getById(branchId);
            Category category = db().categoryDao().getById(categoryId);
            // أنواع الزيت: بنحتاجها بس عشان اسم النوع في الـ breadcrumb.
            List<ProductType> types = new ArrayList<>();
            if (categoryId == OIL_CATEGORY_ID) {
                types = db().productTypeDao().getByCategory(categoryId);
            }
            final List<ProductType> loadedTypes = types;
            runOnUiThread(() -> {
                if (branch != null && branch.name != null) {
                    branchName = branch.name;
                }
                if (category != null && category.name != null) {
                    categoryName = category.name;
                }
                oilTypes = loadedTypes;
                // التسمية الصغيرة فوق العنوان = اسم الفرع.
                eyebrowText.setText(branchName);
                // لو دخلنا على صنف الزيت من غير نوع محدد، نختار أول نوع تلقائياً.
                if (categoryId == OIL_CATEGORY_ID && typeId == 0 && !oilTypes.isEmpty()) {
                    typeId = oilTypes.get(0).id;
                }
                updateBreadcrumb();
                loadProducts();
            });
        });
    }

    /**
     * يحمّل منتجات الصنف/النوع الحالي وأسعارها في الفرع الحالي،
     * وبعدين يطبّق فلتر الشركة/المنافسين.
     */
    private void loadProducts() {
        runBg(() -> {
            // لو فيه نوع محدد نجيب منتجات النوع ده، وإلا منتجات الصنف كله.
            List<Product> loaded;
            if (typeId != 0) {
                loaded = db().productDao().getByCategoryAndType(categoryId, typeId);
            } else {
                loaded = db().productDao().getByCategory(categoryId);
            }
            // خريطة الأسعار الحالية في الفرع: بنبنيها من حالات المنتجات.
            Map<Long, Integer> priceMap = new HashMap<>();
            Map<Long, Integer> expiryMap = new HashMap<>();
            Map<Long, Product> byId = new HashMap<>();
            for (Product product : loaded) {
                byId.put(product.id, product);
            }
            List<ProductState> states = db().productStateDao().getForBranch(branchId);
            for (ProductState state : states) {
                Product product = byId.get(state.productId);
                // السعر الفعّال: عرض ساري أو الأساسي (بتاريخ الموبايل دلوقتي).
                priceMap.put(state.productId, Pricing.effectivePrice(state,
                        product != null ? product.defaultPrice : state.currentPrice));
                if (product != null && state.productionDate > 0) {
                    long expiry = ShelfLife.expiryMillis(state.productionDate, product);
                    if (expiry > 0) {
                        expiryMap.put(state.productId, Fmt.daysUntil(expiry));
                    }
                }
            }
            final long day = Fmt.startOfDay(System.currentTimeMillis());
            // أحدث تسجيل سعر في الفرع (لسطر "آخر تحديث" — ممكن يبقى null).
            PriceLog latestLog = db().priceLogDao().getLatestForBranch(branchId);
            final long latestTimestamp = latestLog != null ? latestLog.timestamp : 0;
            runOnUiThread(() -> {
                allProducts = loaded;
                prices = priceMap;
                expiryDays = expiryMap;
                loadedDay = day;
                latestLogTimestamp = latestTimestamp;
                applyFilter();
            });
        });
    }

    /**
     * يحدّث نص الـ breadcrumb: "نوع > صنف > فرع" لو فيه نوع،
     * وإلا "صنف > فرع".
     */
    private void updateBreadcrumb() {
        String typeName = "";
        // ندوّر على اسم النوع الحالي في قائمة الأنواع.
        for (ProductType type : oilTypes) {
            if (type.id == typeId) {
                typeName = type.name;
                break;
            }
        }
        String breadcrumb;
        if (!typeName.isEmpty()) {
            breadcrumb = typeName + " > " + categoryName + " > " + branchName;
        } else if (!categoryName.isEmpty() && !branchName.isEmpty()) {
            breadcrumb = categoryName + " > " + branchName;
        } else {
            breadcrumb = categoryName + branchName;
        }
        breadcrumbText.setText(breadcrumb);
    }

    /**
     * يطبّق فلتر الشركة/المنافسين على المنتجات المحمّلة ويحدّث
     * الشبكة وشكل خياري التبديل وسطر عدد النتائج وآخر تحديث.
     */
    private void applyFilter() {
        // نفلتر في الذاكرة من غير ما نرجع لقاعدة البيانات تاني.
        List<Product> filtered = new ArrayList<>();
        for (Product product : allProducts) {
            if (product.isCompany == showCompany) {
                filtered.add(product);
            }
        }
        adapter.setProducts(filtered, prices, expiryDays);
        // لو الفلتر الحالي مفيهوش منتجات نعرض نص الحالة الفارغة.
        showEmpty(findViewById(R.id.emptyText), productsRecycler, filtered.isEmpty());
        styleToggleOption(companyToggle, showCompany);
        styleToggleOption(competitorToggle, !showCompany);
        updateResultsLine(filtered.size());
    }

    /**
     * يحدّث سطر عدد النتائج وآخر تحديث (مثال: "4 منتجات • آخر تحديث اليوم").
     * @param count عدد المنتجات المعروضة بعد الفلتر.
     */
    private void updateResultsLine(int count) {
        String text = formatResultsCount(count);
        String lastUpdate = lastUpdateLabel();
        if (!lastUpdate.isEmpty()) {
            text += " • " + lastUpdate;
        }
        resultsText.setText(text);
    }

    /**
     * يصيغ عدد المنتجات بصيغة عربية صحيحة.
     * @param count عدد المنتجات.
     * @return النص (مثلاً "منتج واحد" أو "4 منتجات").
     */
    private String formatResultsCount(int count) {
        if (count == 1) {
            return getString(R.string.results_count_one);
        } else if (count == 2) {
            return getString(R.string.results_count_two);
        } else {
            return getString(R.string.results_count_many, count);
        }
    }

    /**
     * يرجع تسمية آخر تحديث لأسعار الفرع: "اليوم" أو "أمس" أو التاريخ،
     * أو نص فاضي لو مفيش أي تسجيل سعر في الفرع لسه.
     * @return التسمية، أو "" لو مفيش تسجيلات.
     */
    private String lastUpdateLabel() {
        if (latestLogTimestamp <= 0) {
            return "";
        }
        long todayStart = Fmt.startOfDay(System.currentTimeMillis());
        if (latestLogTimestamp >= todayStart) {
            return getString(R.string.last_update_today);
        }
        long yesterdayStart = todayStart - 24L * 60 * 60 * 1000;
        if (latestLogTimestamp >= yesterdayStart) {
            return getString(R.string.last_update_yesterday);
        }
        return getString(R.string.last_update_date, Fmt.formatDate(latestLogTimestamp));
    }

    /**
     * يظبط شكل خيار تبديل (مختار / مش مختار) في الـ Segmented Control:
     * المختار خلفيته أخضر مزرق ونصه أبيض Bold، والمش مختار شفاف ونصه رمادي.
     * @param toggle الخيار (TextView).
     * @param selected هل الخيار ده هو المختار حالياً.
     */
    private void styleToggleOption(TextView toggle, boolean selected) {
        if (toggle == null) {
            return;
        }
        toggle.setBackgroundResource(selected ? R.drawable.bg_segmented_selected : 0);
        toggle.setTextColor(ContextCompat.getColor(this,
                selected ? R.color.white : R.color.on_surface_variant));
        toggle.setTypeface(null, selected ? Typeface.BOLD : Typeface.NORMAL);
    }
}
