package com.sidutech.express.design;

import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;

import com.sidutech.express.R;

/**
 * 设计系统预览页（仅 debug 构建，不进 release 包）。
 *
 * 用途：M1 验收时在一台真机上滚动查看全部 token 与组件，并用底部按钮切换浅色/深色对比。
 * 该页不参与业务，不引用任何业务类。
 */
public class DesignGalleryActivity extends AppCompatActivity {

    private LinearLayout root;
    private LayoutInflater inflater;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_design_gallery);
        this.root = findViewById(R.id.app_gallery_root);
        this.inflater = LayoutInflater.from(this);
        buildGallery();
    }

    private void buildGallery() {
        section("颜色 · 品牌色阶");
        addColorRow(R.color.brand_50, R.color.brand_100, R.color.brand_200, R.color.brand_500, R.color.brand_700);

        section("颜色 · 语义层");
        addColorRow(R.color.color_bg, R.color.color_surface, R.color.color_text_primary,
                R.color.color_text_secondary, R.color.color_divider);
        addColorRow(R.color.color_success, R.color.color_warning, R.color.color_danger, R.color.color_brand_tint);

        section("字号层级（7 级）");
        addText("Display 32sp · 3 件待取", R.style.TextAppearance_App_Display);
        addText("H1 24sp · 待取快递", R.style.TextAppearance_App_H1);
        addText("H2 20sp · 菜鸟驿站 · 3 号楼", R.style.TextAppearance_App_H2);
        addText("Body 16sp · 短信到达后自动出现在这里", R.style.TextAppearance_App_Body);
        addText("BodySecondary 14sp · 最近更新 2 分钟前", R.style.TextAppearance_App_BodySecondary);
        addText("Caption 12sp · 10:24", R.style.TextAppearance_App_Caption);
        addText("Code 20sp · 5-2-3046", R.style.TextAppearance_App_Code);

        section("按钮（真实样式）");
        root.addView(inflater.inflate(R.layout.gallery_buttons, root, false));

        section("取件码 · 数字展示组件");
        View code = AppComponents.inflateCodeDisplay(inflater, root);
        AppComponents.bindCodeDisplay(code, "取件码", "5-2-3046");
        root.addView(code);

        View codeLong = AppComponents.inflateCodeDisplay(inflater, root);
        AppComponents.bindCodeDisplay(codeLong, "多码 / 长码", "15-4-3407,16-4-3415");
        root.addView(codeLong, marginTop());

        section("数据卡 · 品牌渐变");
        View stat = AppComponents.inflateStatCard(inflater, root);
        AppComponents.bindStatCard(stat, "3", "件待取 · 最近更新 2 分钟前", "已取 12 件 →", null);
        root.addView(stat);

        section("标签");
        LinearLayout tagRow = new LinearLayout(this);
        tagRow.setOrientation(LinearLayout.HORIZONTAL);
        tagRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView tagBrand = AppComponents.inflateTag(inflater, tagRow);
        AppComponents.bindTag(tagBrand, "菜鸟驿站", false);
        TextView tagNeutral = AppComponents.inflateTag(inflater, tagRow);
        AppComponents.bindTag(tagNeutral, "丰巢", true);
        tagRow.addView(tagBrand);
        LinearLayout.LayoutParams gap = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        gap.setMarginStart(dp(R.dimen.space_2));
        tagRow.addView(tagNeutral, gap);
        root.addView(tagRow);

        section("列表项");
        View card = inflater.inflate(R.layout.comp_card, root, false);
        ViewGroup content = card.findViewById(R.id.app_card_content);
        View item1 = AppComponents.inflateListItem(inflater, content);
        AppComponents.bindListItem(item1, "短信权限", "未开启时无法自动识别", "去开启", true, v -> { });
        View item2 = AppComponents.inflateListItem(inflater, content);
        AppComponents.bindListItem(item2, "提醒时间", null, "20:00", true, v -> { });
        View item3 = AppComponents.inflateListItem(inflater, content);
        AppComponents.bindListItem(item3, "关于", "v3.1.4", null, true, v -> { });
        content.addView(item1);
        content.addView(item2);
        content.addView(item3);
        root.addView(card);

        section("空态");
        View empty = AppComponents.inflateEmptyState(inflater, root);
        AppComponents.bindEmptyState(empty, "暂无待取快递", "短信到达后会自动出现在这里", "去开启短信权限", v -> { });
        root.addView(empty);

        section("错误态");
        View error = AppComponents.inflateErrorState(inflater, root);
        AppComponents.bindErrorState(error, "网络异常，请检查网络后重试", "重试", v -> { });
        root.addView(error);

        section("加载态 · 骨架屏");
        root.addView(AppComponents.inflateSkeleton(inflater, root));

        section("对话框");
        com.google.android.material.button.MaterialButton dialogBtn =
                new com.google.android.material.button.MaterialButton(this, null, R.attr.materialButtonStyle);
        dialogBtn.setText("打开标准对话框");
        dialogBtn.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.color_brand)));
        dialogBtn.setTextColor(ContextCompat.getColor(this, R.color.color_on_brand));
        dialogBtn.setOnClickListener(v -> AppComponents.showDialog(this,
                "确认签收 2 件快递？", "签收后将计入本月额度，可在已取列表中撤销。",
                "确认签收", (d, w) -> { }, "再想想", null));
        root.addView(dialogBtn);

        section("主题");
        com.google.android.material.button.MaterialButton themeBtn =
                new com.google.android.material.button.MaterialButton(this, null, R.attr.materialButtonStyle);
        themeBtn.setText(isNight() ? "切换到浅色" : "切换到深色");
        themeBtn.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.color_brand)));
        themeBtn.setTextColor(ContextCompat.getColor(this, R.color.color_on_brand));
        themeBtn.setOnClickListener(v -> {
            AppCompatDelegate.setDefaultNightMode(isNight()
                    ? AppCompatDelegate.MODE_NIGHT_NO
                    : AppCompatDelegate.MODE_NIGHT_YES);
            recreate();
        });
        root.addView(themeBtn, marginTop());
    }

    // ================= 辅助 =================

    private boolean isNight() {
        int mode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    private void section(String title) {
        TextView tv = new TextView(this);
        tv.setText(title);
        tv.setTextAppearance(R.style.TextAppearance_App_Caption);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(R.dimen.space_6);
        lp.bottomMargin = dp(R.dimen.space_2);
        root.addView(tv, lp);
    }

    private void addText(String text, int textAppearance) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextAppearance(textAppearance);
        tv.setLayoutParams(marginTop());
        root.addView(tv);
    }

    private void addColorRow(int... colorRes) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(R.dimen.space_8));
        rowLp.bottomMargin = dp(R.dimen.space_2);
        for (int res : colorRes) {
            View swatch = new View(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            lp.setMarginEnd(dp(R.dimen.space_1));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(ContextCompat.getColor(this, res));
            bg.setCornerRadius(dp(R.dimen.radius_chip));
            swatch.setBackground(bg);
            row.addView(swatch, lp);
        }
        root.addView(row, rowLp);
    }

    @NonNull
    private LinearLayout.LayoutParams marginTop() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(R.dimen.space_2);
        return lp;
    }

    private int dp(int dimenRes) {
        return getResources().getDimensionPixelSize(dimenRes);
    }
}
