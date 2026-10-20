package com.sidutech.express.util;

import android.content.Context;
import android.graphics.PorterDuff;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import com.sidutech.express.R;

/* JADX INFO: loaded from: classes2.dex */
public class CompanyStyleUtil {
    public static void setCompanyStyle(TextView tvCompany, String companyName) {
        int i;
        Context context = tvCompany.getContext();
        boolean zContains = companyName.contains("顺丰");
        int i2 = R.color.express_text_light;
        if (zContains) {
            i = R.color.sf_express;
        } else if (companyName.contains("中通")) {
            i = R.color.zt_express;
        } else if (companyName.contains("圆通")) {
            i = R.color.yt_express;
        } else {
            if (companyName.contains("申通")) {
                i = R.color.st_express;
            } else if (companyName.contains("京东")) {
                i = R.color.jd_express;
            } else if (companyName.contains("极兔")) {
                i = R.color.jt_express;
            } else if (companyName.contains("邮政")) {
                i = R.color.yz_express;
            } else {
                i = companyName.contains("韵达") ? R.color.yd_express : R.color.default_express_bg;
            }
            i2 = R.color.express_text_dark;
        }
        tvCompany.setBackgroundResource(R.drawable.bg_company_tag);
        tvCompany.getBackground().setColorFilter(ContextCompat.getColor(context, i), PorterDuff.Mode.SRC_IN);
        tvCompany.setTextColor(ContextCompat.getColor(context, i2));
        tvCompany.setTypeface(tvCompany.getTypeface(), 1);
    }
}
