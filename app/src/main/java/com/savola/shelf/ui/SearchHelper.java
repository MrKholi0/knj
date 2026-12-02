/*
 * SearchHelper.java
 * الملف ده بيعمل إيه: البحث العام — بيدوّر في الأصناف والأنواع والمنتجات
 * مرة واحدة بكلمة واحدة، ويرجّع النتائج مجمّعة ومرتبة (أصناف ثم أنواع ثم منتجات).
 * بيتكلم مع مين: مع AppDatabase (بيقرا منه) و Fmt.normalizeArabic (لتطبيع النص العربي).
 * أهم حاجة ممكن تتعدل فيه: ترتيب النتائج، أو إضافة مستوى بحث جديد.
 */
package com.savola.shelf.ui;

import com.savola.shelf.data.AppDatabase;
import com.savola.shelf.data.Category;
import com.savola.shelf.data.Product;
import com.savola.shelf.data.ProductType;
import com.savola.shelf.util.Fmt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * مساعد البحث العام (كلاس ساكن، مفيش منه نسخ).
 * <p>
 * الدوال هنا بتتنده على Background Thread بس (من BaseActivity.setupGlobalSearch)،
 * لأنها بتقرا من قاعدة البيانات وممنوع ده على Main Thread.
 * </p>
 */
public final class SearchHelper {

    /** كونستركتور خاص: الكلاس ده أدوات ساكنة بس، مينفعش يتعمل منه نسخة. */
    private SearchHelper() {
    }

    /**
     * يطبّع نص عربي للمقارنة (بيشيل التشكيل ويوحّد الحروف) من غير ما يكراش
     * لو النص بـ null.
     * @param text النص الأصلي.
     * @return النص بعد التطبيع، أو نص فاضي لو الأصلي بـ null.
     */
    private static String norm(String text) {
        if (text == null) {
            return "";
        }
        String normalized = Fmt.normalizeArabic(text);
        return normalized == null ? "" : normalized;
    }

    /**
     * يدور بكلمة بحث في كل المستويات مرة واحدة — بحث عام على مستوى
     * البرنامج كله، مش مقيّد بالفرع أو الصنف أو النوع الحالي:
     * بيدوّر في كل الأصناف وكل أنواع الزيت وكل المنتجات (شركة ومنافسين)
     * في قاعدة البيانات كلها، مهما كان المستخدم واقف فين.
     * <p>
     * خطوات البحث بالترتيب:
     * 1) الأصناف: لو اسم الصنف فيه كلمة البحث (بعد التطبيع).
     * 2) الأنواع: لو اسم النوع فيه كلمة البحث، والمسار بيكون "نوع > صنف".
     * 3) المنتجات (شركة ومنافسين): لو الاسم أو الحجم أو اسم الشركة فيه
     * كلمة البحث، والمسار بيكون "نوع > صنف" (مكان المنتج في الهرم —
     * من غير اسم فرع، لأن المنتج موجود في كل الفروع والبحث عام).
     * النتائج بترجع مجمّعة ومرتبة: أصناف أولاً، وبعدين أنواع، وبعدين منتجات.
     * <p>
     * ملحوظة: الدالة دي مبتاخدش رقم فرع أصلاً — الفرع الحالي بيستخدم
     * بس عند الضغط على نتيجة (عشان تفاصيل المنتج تتفتح بأسعار الفرع
     * اللي المستخدم واقف فيه)، والسياق ده بيتحدد في SearchAdapter
     * (setContextBranchId)، مش في البحث نفسه.
     * </p>
     * @param db نسخة قاعدة البيانات (للقراءة منها).
     * @param query كلمة البحث اللي المستخدم كتبها.
     * @return قائمة نتائج البحث، فاضية لو مفيش حاجة مطابقة.
     */
    public static List<SearchResult> search(AppDatabase db, String query) {
        List<SearchResult> results = new ArrayList<>();
        if (query == null) {
            return results;
        }
        // نطبّع كلمة البحث مرة واحدة ونقارن بيها كل حاجة بعد كده.
        String normalizedQuery = norm(query.trim());
        if (normalizedQuery.isEmpty()) {
            return results;
        }

        // خريطتين صغيرين: رقم الصنف ← اسمه، ورقم النوع ← اسمه، عشان نبني
        // مسار المنتج من غير ما نسأل قاعدة البيانات تاني لكل منتج.
        Map<Long, String> categoryNames = new HashMap<>();
        Map<Long, String> typeNames = new HashMap<>();

        List<Category> categories = db.categoryDao().getAllOrdered();

        // المرحلة 1: البحث في الأصناف.
        for (Category category : categories) {
            categoryNames.put(category.id, category.name);
            // path الصنف هو اسمه نفسه (هو أعلى مستوى في الهرم).
            if (norm(category.name).contains(normalizedQuery)) {
                results.add(new SearchResult(SearchResult.Kind.CATEGORY,
                        category.name, category.name,
                        0, category.id, 0, 0));
            }
        }

        // المرحلة 2: البحث في أنواع الزيت (لكل صنف أنواعه).
        for (Category category : categories) {
            List<ProductType> types = db.productTypeDao().getByCategory(category.id);
            for (ProductType type : types) {
                typeNames.put(type.id, type.name);
                if (norm(type.name).contains(normalizedQuery)) {
                    // مسار النوع: "ذرة > زيت" (النوع ثم الصنف).
                    results.add(new SearchResult(SearchResult.Kind.TYPE,
                            type.name, type.name + " > " + category.name,
                            0, category.id, type.id, 0));
                }
            }
        }

        // المرحلة 3: البحث في كل المنتجات (شركة ومنافسين).
        List<Product> products = db.productDao().getAll();
        for (Product product : products) {
            // بندوّر في الاسم + الحجم + اسم الشركة مع بعض.
            String haystack = norm(product.name + " " + product.size + " " + product.company);
            if (!haystack.contains(normalizedQuery)) {
                continue;
            }
            // مسار المنتج: أقرب مستوى ليه (النوع لو فيه، وإلا الصنف) —
            // من غير اسم فرع، لأن البحث عام والمنتج موجود في كل الفروع.
            String where = "";
            if (product.typeId != 0 && typeNames.containsKey(product.typeId)) {
                where = typeNames.get(product.typeId);
            } else if (categoryNames.containsKey(product.categoryId)) {
                where = categoryNames.get(product.categoryId);
            }
            if (!where.isEmpty() && categoryNames.containsKey(product.categoryId)) {
                String categoryName = categoryNames.get(product.categoryId);
                if (!where.equals(categoryName)) {
                    where = where + " > " + categoryName;
                }
            }
            // العنوان فيه الاسم والحجم مع بعض عشان المنتجات اللي بنفس الاسم
            // وبأحجام مختلفة تبقى مميزة في النتائج.
            String title = product.name + (product.size != null ? " " + product.size : "");
            results.add(new SearchResult(SearchResult.Kind.PRODUCT,
                    title, where,
                    0, product.categoryId, product.typeId, product.id));
        }

        return results;
    }
}
