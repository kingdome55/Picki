package com.sidutech.express;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import cn.pickup.launcher.Destination;
import com.sidutech.express.util.IdentityCodeHelper;

/* JADX INFO: loaded from: classes2.dex */
public class IdentityCodeActivity extends AppCompatActivity {
    private static final Destination[] IDENTITY_DESTINATIONS = {Destination.PINDUODUO, Destination.TAOBAO, Destination.CAINIAO};
    private static final Destination[] PENDING_DESTINATIONS = {Destination.TAOBAO_PENDING, Destination.PINDUODUO_PENDING, Destination.JD, Destination.CAINIAO_PENDING, Destination.XHS};
    private IdentityCodeHelper identityCodeHelper;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.identityCodeHelper = new IdentityCodeHelper(this);
        String stringExtra = getIntent().getStringExtra("shortcut_id");
        if (stringExtra != null) {
            launchIdentityOrDestination(stringExtra);
            finish();
            return;
        }
        setContentView(R.layout.activity_identity_code);
        findViewById(R.id.btn_back).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.IdentityCodeActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                IdentityCodeActivity.this.m142lambda$onCreate$0$comsidutechexpressIdentityCodeActivity(view);
            }
        });
        LinearLayout linearLayout = (LinearLayout) findViewById(R.id.section_identity);
        LinearLayout linearLayout2 = (LinearLayout) findViewById(R.id.section_pending);
        for (Destination destination : IDENTITY_DESTINATIONS) {
            linearLayout.addView(createCard(destination, false));
        }
        for (Destination destination2 : PENDING_DESTINATIONS) {
            linearLayout2.addView(createCard(destination2, true));
        }
    }

    /* JADX INFO: renamed from: lambda$onCreate$0$com-sidutech-express-IdentityCodeActivity, reason: not valid java name */
    /* synthetic */ void m142lambda$onCreate$0$comsidutechexpressIdentityCodeActivity(View view) {
        finish();
    }

    private View createCard(final Destination d, boolean showSubtitle) {
        String strSubtitleFor;
        CardView cardView = new CardView(this);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.bottomMargin = dp(8);
        cardView.setLayoutParams(layoutParams);
        cardView.setRadius(dp(14));
        cardView.setCardBackgroundColor(-1);
        cardView.setCardElevation(dp(2));
        cardView.setUseCompatPadding(false);
        cardView.setClickable(true);
        cardView.setFocusable(true);
        cardView.setForeground(ContextCompat.getDrawable(this, R.drawable.scan_option_selector));
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        int iDp = dp(12);
        linearLayout.setPadding(iDp, iDp, iDp, iDp);
        cardView.addView(linearLayout);
        TextView textView = new TextView(this);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(dp(40), dp(40));
        layoutParams2.setMarginEnd(dp(12));
        textView.setLayoutParams(layoutParams2);
        textView.setGravity(17);
        textView.setText(d.mark);
        textView.setTextColor(-1);
        textView.setTextSize(18.0f);
        textView.setTypeface(textView.getTypeface(), 1);
        int[] iArrIconColors = iconColors(d);
        GradientDrawable gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{iArrIconColors[0], iArrIconColors[1]});
        gradientDrawable.setCornerRadius(dp(10));
        textView.setBackground(gradientDrawable);
        linearLayout.addView(textView);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textView2 = new TextView(this);
        textView2.setText(d.title);
        textView2.setTextColor(Color.parseColor("#1F2937"));
        textView2.setTextSize(15.0f);
        textView2.setTypeface(textView2.getTypeface(), 1);
        linearLayout2.addView(textView2);
        if (showSubtitle && (strSubtitleFor = subtitleFor(d)) != null) {
            TextView textView3 = new TextView(this);
            textView3.setText(strSubtitleFor);
            textView3.setTextColor(Color.parseColor("#6B7280"));
            textView3.setTextSize(12.0f);
            textView3.setSingleLine(true);
            textView3.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams3.topMargin = dp(2);
            textView3.setLayoutParams(layoutParams3);
            linearLayout2.addView(textView3);
        }
        linearLayout.addView(linearLayout2);
        TextView textView4 = new TextView(this);
        textView4.setText("›");
        textView4.setTextColor(Color.parseColor("#CBD5E1"));
        textView4.setTextSize(20.0f);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams4.setMarginStart(dp(8));
        textView4.setLayoutParams(layoutParams4);
        linearLayout.addView(textView4);
        cardView.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.IdentityCodeActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                IdentityCodeActivity.this.m141lambda$createCard$1$comsidutechexpressIdentityCodeActivity(d, view);
            }
        });
        return cardView;
    }

    /* JADX INFO: renamed from: lambda$createCard$1$com-sidutech-express-IdentityCodeActivity, reason: not valid java name */
    /* synthetic */ void m141lambda$createCard$1$comsidutechexpressIdentityCodeActivity(Destination destination, View view) {
        launchIdentityOrDestination(destination);
    }

    /* JADX INFO: renamed from: com.sidutech.express.IdentityCodeActivity$1, reason: invalid class name */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$cn$pickup$launcher$Destination;

        static {
            int[] iArr = new int[Destination.values().length];
            $SwitchMap$cn$pickup$launcher$Destination = iArr;
            try {
                iArr[Destination.PINDUODUO.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$cn$pickup$launcher$Destination[Destination.TAOBAO.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$cn$pickup$launcher$Destination[Destination.PINDUODUO_PENDING.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$cn$pickup$launcher$Destination[Destination.TAOBAO_PENDING.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$cn$pickup$launcher$Destination[Destination.CAINIAO.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$cn$pickup$launcher$Destination[Destination.CAINIAO_PENDING.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$cn$pickup$launcher$Destination[Destination.JD.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$cn$pickup$launcher$Destination[Destination.XHS.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
        }
    }

    private void launchIdentityOrDestination(Destination d) {
        int i = AnonymousClass1.$SwitchMap$cn$pickup$launcher$Destination[d.ordinal()];
        if (i == 1) {
            this.identityCodeHelper.openPddIdentity();
        } else if (i == 2) {
            this.identityCodeHelper.openTaobaoIdentity();
        } else {
            d.launch(this);
        }
    }

    private void launchIdentityOrDestination(String shortcutId) {
        Destination destinationFromKey = Destination.fromKey(shortcutId);
        if (destinationFromKey == null) {
            return;
        }
        launchIdentityOrDestination(destinationFromKey);
    }

    private int[] iconColors(Destination d) {
        switch (AnonymousClass1.$SwitchMap$cn$pickup$launcher$Destination[d.ordinal()]) {
            case 1:
            case 3:
                return new int[]{-45745, -2542018};
            case 2:
            case 4:
                return new int[]{-29696, -45056};
            case 5:
            case 6:
                return new int[]{-16730881, -16746281};
            case 7:
                return new int[]{-700079, -2022117};
            case 8:
                return new int[]{-38015, -119723};
            default:
                return new int[]{-6511697, -9735552};
        }
    }

    private String subtitleFor(Destination d) {
        int i = AnonymousClass1.$SwitchMap$cn$pickup$launcher$Destination[d.ordinal()];
        if (i == 3) {
            return "打开拼多多包裹待取列表";
        }
        if (i == 4) {
            return "打开淘宝待取列表";
        }
        if (i == 6) {
            return "打开菜鸟驿站待取列表";
        }
        if (i == 7) {
            return "打开京东订单列表";
        }
        if (i != 8) {
            return null;
        }
        return "打开小红书订单列表";
    }

    private int dp(int value) {
        return (int) ((value * getResources().getDisplayMetrics().density) + 0.5f);
    }
}
