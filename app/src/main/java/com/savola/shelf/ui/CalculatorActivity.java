/*
 * CalculatorActivity.java
 * الملف ده بيعمل إيه: شاشة حاسبة المساحة — المستخدم بيدخل إجمالي عدد
 * الأزايز ونسبته من المساحة %، والزرار بيحسب عدد الأزايز =
 * round-down(الإجمالي × النسبة / 100) ويعرض النتيجة مع سطر شرح.
 * الحاسبة مبتحفظش نتائج، ومش معتمدة على فرع (العنوان الفرعي بيعرض
 * اسم الفرع الحالي بس كمعلومة).
 * بيتكلم مع مين: مع BranchDao و Prefs (لاسم الفرع الحالي)، ومع Fmt
 * (لتنسيق الأرقام).
 * أهم حاجة ممكن تتعدل فيه: مفيش حاجة — المعادلة ثابتة في المواصفات.
 * ✏️ هنا تغيّر معادلة الحاسبة لو عايز تقريب لأعلى (Math.ceil) بدل التقريب لتحت (floor).
 */
package com.savola.shelf.ui;

import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.savola.shelf.R;
import com.savola.shelf.data.Branch;
import com.savola.shelf.data.Prefs;
import com.savola.shelf.util.Fmt;

/**
 * شاشة حاسبة المساحة (التاب التاني في الـ Bottom Navigation).
 */
public class CalculatorActivity extends BaseActivity {

    /** حقل إجمالي عدد الأزايز. */
    private EditText totalEdit;
    /** حقل النسبة من المساحة %. */
    private EditText percentEdit;
    /** نص النتيجة الكبير (عدد الأزايز). */
    private TextView resultText;
    /** نص سطر الشرح تحت النتيجة. */
    private TextView explainText;
    /** نص الفرع الحالي. */
    private TextView branchText;

    /**
     * بتتنده أول ما الشاشة تتفتح: بنركّب الحقلين وزرار الاحسب
     * والـ Bottom Navigation، ونعرض اسم الفرع الحالي.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calculator);

        totalEdit = findViewById(R.id.totalEdit);
        percentEdit = findViewById(R.id.percentEdit);
        resultText = findViewById(R.id.resultText);
        explainText = findViewById(R.id.explainText);
        branchText = findViewById(R.id.branchText);

        // زرار احسب: بيقرا المدخلين ويتحقق منهم ويعرض النتيجة.
        Button calculateButton = findViewById(R.id.calculateButton);
        calculateButton.setOnClickListener(v -> onCalculateClicked());

        // الـ Bottom Navigation: التاب الحالي هو "الحاسبة".
        ViewGroup bottomNav = findViewById(R.id.bottomNav);
        setupBottomNav(bottomNav, R.id.nav_calculator);

        loadBranchText();
    }

    /**
     * زرار الرجوع من تاب الحاسبة بيخرج من التطبيق (شوف BaseActivity.exitAppOnBack).
     */
    @Override
    public void onBackPressed() {
        exitAppOnBack();
    }

    /**
     * يحوّل نص رقمي مكتوب بأرقام عربية (١٢٣) أو إنجليزية (123) لرقم صحيح.
     * (نفس الفكرة في ProductDetailActivity: الكيبورد ممكن يطلّع أرقام عربية
     * و Integer.parseInt مبيفهمهاش، فبنحوّلها الأول.)
     * @param raw النص اللي المستخدم كتبه.
     * @return الرقم، أو -1 لو النص مش رقم صحيح.
     */
    private int parseArabicInt(String raw) {
        if (raw == null) {
            return -1;
        }
        StringBuilder converted = new StringBuilder();
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c >= '٠' && c <= '٩') {
                converted.append((char) ('0' + (c - '٠')));
            } else if (c >= '۰' && c <= '۹') {
                converted.append((char) ('0' + (c - '۰')));
            } else {
                converted.append(c);
            }
        }
        try {
            return Integer.parseInt(converted.toString().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * بيتنفذ لما المستخدم يدوس "احسب": بيقرا المدخلين، يتحقق منهم
     * (فاضي / إجمالي صفر أو سالب / نسبة برّه 0–100 → رسالة خطأ)،
     * وبعدين يحسب النتيجة = round-down(الإجمالي × النسبة / 100)
     * ويعرضها مع سطر الشرح.
     */
    private void onCalculateClicked() {
        int total = parseArabicInt(totalEdit.getText().toString());
        int percent = parseArabicInt(percentEdit.getText().toString());

        // التحقق من المدخلات قبل أي حساب.
        if (total <= 0 || percent < 0 || percent > 100) {
            showToast(R.string.calc_invalid);
            return;
        }

        // المعادلة: عدد الأزايز = round-down(الإجمالي × النسبة / 100).
        // Math.floor عشان الكسر يترمي لتحت (مثلاً 33.7 → 33).
        int result = (int) Math.floor(total * percent / 100.0);

        // النتيجة بحروف كبيرة + سطر شرح: "٥٠٪ من ١٠٠ أزازة = ٥٠ أزازة".
        resultText.setText(getString(R.string.result_bottles, Fmt.formatNumber(result)));
        explainText.setText(getString(R.string.result_explain,
                Fmt.formatNumber(percent), Fmt.formatNumber(total), Fmt.formatNumber(result)));
    }

    /**
     * يعرض اسم الفرع الحالي في العنوان الفرعي (معلومة بس،
     * الحاسبة نفسها مش معتمدة على الفرع ومبتحفظش حاجة).
     */
    private void loadBranchText() {
        runBg(() -> {
            long branchId = Prefs.getCurrentBranchId(this);
            Branch branch = branchId > 0 ? db().branchDao().getById(branchId) : null;
            final String branchName = branch != null && branch.name != null
                    ? branch.name : getString(R.string.not_set);
            runOnUiThread(() ->
                    branchText.setText(getString(R.string.current_branch, branchName)));
        });
    }
}
