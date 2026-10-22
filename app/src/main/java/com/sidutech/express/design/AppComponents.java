package com.sidutech.express.design;

import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.sidutech.express.R;

/**
 * 基础组件的极薄绑定层（M1）。
 *
 * 设计约束：
 * 1. 只做「找到子 View + 赋值 + 显隐」，不含任何业务判断、不发网络请求、不碰数据库。
 * 2. 每个方法对应一个 {@code res/layout/comp_*.xml}，id 统一 {@code app_} 前缀。
 * 3. 所有颜色/字号/间距来自 XML 样式与 token，这里不出现任何色值或尺寸。
 *
 * 用法（视图侧）：
 * <pre>
 * View empty = AppComponents.inflateEmptyState(container);
 * AppComponents.bindEmptyState(empty, "暂无待取快递", "短信到达后会自动出现在这里", "去开启短信权限", v -> ...);
 * </pre>
 */
public final class AppComponents {

    private AppComponents() {
    }

    // ================= 卡片 =================

    /** 填充一张空卡片，返回其内容容器，调用方往里塞视图。 */
    @NonNull
    public static ViewGroup inflateCard(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent) {
        View card = inflater.inflate(R.layout.comp_card, parent, false);
        return card.findViewById(R.id.app_card_content);
    }

    // ================= 列表项 =================

    @NonNull
    public static View inflateListItem(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent) {
        return inflater.inflate(R.layout.comp_list_item, parent, false);
    }

    public static void bindListItem(@NonNull View item,
                                    @NonNull CharSequence title,
                                    @Nullable CharSequence subtitle,
                                    @Nullable CharSequence value,
                                    boolean showArrow,
                                    @Nullable View.OnClickListener onClick) {
        TextView tvTitle = item.findViewById(R.id.app_item_title);
        TextView tvSubtitle = item.findViewById(R.id.app_item_subtitle);
        TextView tvValue = item.findViewById(R.id.app_item_value);
        ImageView ivArrow = item.findViewById(R.id.app_item_arrow);

        tvTitle.setText(title);

        if (subtitle == null || subtitle.length() == 0) {
            tvSubtitle.setVisibility(View.GONE);
        } else {
            tvSubtitle.setText(subtitle);
            tvSubtitle.setVisibility(View.VISIBLE);
        }

        if (value == null || value.length() == 0) {
            tvValue.setVisibility(View.GONE);
        } else {
            tvValue.setText(value);
            tvValue.setVisibility(View.VISIBLE);
        }

        ivArrow.setVisibility(showArrow ? View.VISIBLE : View.GONE);
        item.setOnClickListener(onClick);
        item.setClickable(onClick != null);
    }

    // ================= 标签 =================

    @NonNull
    public static TextView inflateTag(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent) {
        return (TextView) inflater.inflate(R.layout.comp_tag, parent, false);
    }

    public static void bindTag(@NonNull TextView tag, @NonNull CharSequence text, boolean neutral) {
        tag.setText(text);
        tag.setBackgroundResource(neutral ? R.drawable.bg_tag_neutral : R.drawable.bg_tag);
        Context ctx = tag.getContext();
        int color = ctx.getColor(neutral ? R.color.color_text_secondary : R.color.color_brand_strong);
        tag.setTextColor(color);
    }

    // ================= 取件码 =================

    @NonNull
    public static View inflateCodeDisplay(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent) {
        return inflater.inflate(R.layout.comp_code_display, parent, false);
    }

    public static void bindCodeDisplay(@NonNull View view, @Nullable CharSequence label, @NonNull CharSequence code) {
        TextView tvLabel = view.findViewById(R.id.app_code_label);
        TextView tvCode = view.findViewById(R.id.app_code_text);

        if (label == null || label.length() == 0) {
            tvLabel.setVisibility(View.GONE);
        } else {
            tvLabel.setText(label);
            tvLabel.setVisibility(View.VISIBLE);
        }
        tvCode.setText(code);
    }

    // ================= 数据卡 =================

    @NonNull
    public static View inflateStatCard(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent) {
        return inflater.inflate(R.layout.comp_stat_card, parent, false);
    }

    public static void bindStatCard(@NonNull View view,
                                    @NonNull CharSequence value,
                                    @NonNull CharSequence caption,
                                    @Nullable CharSequence trailing,
                                    @Nullable View.OnClickListener onClick) {
        ((TextView) view.findViewById(R.id.app_stat_value)).setText(value);
        ((TextView) view.findViewById(R.id.app_stat_caption)).setText(caption);
        TextView tvTrailing = view.findViewById(R.id.app_stat_trailing);
        if (trailing == null || trailing.length() == 0) {
            tvTrailing.setVisibility(View.GONE);
        } else {
            tvTrailing.setText(trailing);
            tvTrailing.setVisibility(View.VISIBLE);
        }
        view.setOnClickListener(onClick);
        view.setClickable(onClick != null);
    }

    // ================= 空态 =================

    @NonNull
    public static View inflateEmptyState(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent) {
        return inflater.inflate(R.layout.comp_empty_state, parent, false);
    }

    public static void bindEmptyState(@NonNull View view,
                                      @NonNull CharSequence title,
                                      @Nullable CharSequence subtitle,
                                      @Nullable CharSequence actionText,
                                      @Nullable View.OnClickListener action) {
        ((TextView) view.findViewById(R.id.app_empty_title)).setText(title);

        TextView tvSubtitle = view.findViewById(R.id.app_empty_subtitle);
        if (subtitle == null || subtitle.length() == 0) {
            tvSubtitle.setVisibility(View.GONE);
        } else {
            tvSubtitle.setText(subtitle);
            tvSubtitle.setVisibility(View.VISIBLE);
        }

        View btn = view.findViewById(R.id.app_empty_action);
        if (actionText == null || actionText.length() == 0) {
            btn.setVisibility(View.GONE);
        } else {
            ((TextView) btn).setText(actionText);
            btn.setOnClickListener(action);
            btn.setVisibility(View.VISIBLE);
        }
    }

    // ================= 错误态 =================

    @NonNull
    public static View inflateErrorState(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent) {
        return inflater.inflate(R.layout.comp_error_state, parent, false);
    }

    public static void bindErrorState(@NonNull View view,
                                      @NonNull CharSequence message,
                                      @Nullable CharSequence retryText,
                                      @Nullable View.OnClickListener retry) {
        ((TextView) view.findViewById(R.id.app_error_message)).setText(message);
        View btn = view.findViewById(R.id.app_error_retry);
        if (retryText == null || retryText.length() == 0) {
            btn.setVisibility(View.GONE);
        } else {
            ((TextView) btn).setText(retryText);
            btn.setOnClickListener(retry);
            btn.setVisibility(View.VISIBLE);
        }
    }

    // ================= 加载态 =================

    @NonNull
    public static View inflateSkeleton(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent) {
        return inflater.inflate(R.layout.comp_skeleton_list, parent, false);
    }

    // ================= 对话框 =================

    /**
     * 统一对话框入口。样式由 {@code AppTheme.Dialog} 决定（圆角、表面色、按钮色）。
     *
     * <p>兼容性：MaterialAlertDialogBuilder 要求 MaterialComponents 主题。旧页面用的是
     * {@code Theme.MyApplication}（AppCompat），直接调用会抛异常，因此这里检测
     * {@code isMaterialTheme}，非 Material 主题自动降级为 AppCompat AlertDialog，
     * 保证"新组件可以被旧页面安全引用"。</p>
     */
    public static void showDialog(@NonNull Context context,
                                 @NonNull CharSequence title,
                                 @Nullable CharSequence message,
                                 @NonNull CharSequence positiveText,
                                 @Nullable DialogInterface.OnClickListener onPositive,
                                 @Nullable CharSequence negativeText,
                                 @Nullable DialogInterface.OnClickListener onNegative) {
        if (isMaterialTheme(context)) {
            MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(context)
                    .setTitle(title)
                    .setPositiveButton(positiveText, onPositive);
            if (message != null && message.length() > 0) {
                builder.setMessage(message);
            }
            if (negativeText != null && negativeText.length() > 0) {
                builder.setNegativeButton(negativeText, onNegative);
            }
            builder.show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(context)
                .setTitle(title)
                .setPositiveButton(positiveText, onPositive);
        if (message != null && message.length() > 0) {
            builder.setMessage(message);
        }
        if (negativeText != null && negativeText.length() > 0) {
            builder.setNegativeButton(negativeText, onNegative);
        }
        builder.show();
    }

    /** 当前主题是否为 MaterialComponents 系（决定能否使用 Material 组件）。 */
    public static boolean isMaterialTheme(@NonNull Context context) {
        android.util.TypedValue value = new android.util.TypedValue();
        boolean resolved = context.getTheme().resolveAttribute(
                com.google.android.material.R.attr.isMaterialTheme, value, true);
        return resolved && value.data != 0;
    }
}
