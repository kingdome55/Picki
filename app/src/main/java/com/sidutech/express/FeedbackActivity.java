package com.sidutech.express;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.sidutech.express.enmus.AppCodeType;
import com.sidutech.express.serverenity.FeedbackReq;
import com.sidutech.express.serverenity.FeedbackRes;
import com.sidutech.express.util.HttpUtils;
import com.sidutech.express.util.JsonUtil;
import com.sidutech.express.util.ToastUtil;
import com.sidutech.express.util.URL;
import java.io.IOException;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

/* JADX INFO: loaded from: classes2.dex */
public class FeedbackActivity extends AppCompatActivity {
    private Button btnSubmit;
    private EditText etContact;
    private EditText etFeedbackContent;
    private SharedPreferences preferences;
    private ProgressBar progressBar;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.feedback);
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.FeedbackActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                FeedbackActivity.this.m138lambda$onCreate$0$comsidutechexpressFeedbackActivity(view);
            }
        });
        this.etFeedbackContent = (EditText) findViewById(R.id.et_feedback_content);
        this.etContact = (EditText) findViewById(R.id.et_contact);
        this.btnSubmit = (Button) findViewById(R.id.btn_submit);
        this.progressBar = (ProgressBar) findViewById(R.id.progress_bar);
        this.btnSubmit.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.FeedbackActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                FeedbackActivity.this.submitFeedback();
            }
        });
    }

    /* JADX INFO: renamed from: lambda$onCreate$0$com-sidutech-express-FeedbackActivity, reason: not valid java name */
    /* synthetic */ void m138lambda$onCreate$0$comsidutechexpressFeedbackActivity(View view) {
        finish();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void submitFeedback() {
        String strTrim = this.etFeedbackContent.getText().toString().trim();
        this.etContact.getText().toString().trim();
        if (strTrim.isEmpty()) {
            Toast.makeText(this, "反馈内容不能为空", 0).show();
        } else {
            this.btnSubmit.setEnabled(false);
            addFeedBack();
        }
    }

    private void addFeedBack() {
        FeedbackReq feedbackReq = new FeedbackReq();
        String strTrim = this.etFeedbackContent.getText().toString().trim();
        String strTrim2 = this.etContact.getText().toString().trim();
        feedbackReq.setAppCode(AppCodeType.RENAME.getCode());
        feedbackReq.setContact(strTrim2);
        feedbackReq.setContent(strTrim);
        HttpUtils.asyncPost(URL.FEEDBACK, JsonUtil.toJson(feedbackReq), new AnonymousClass2());
    }

    /* JADX INFO: renamed from: com.sidutech.express.FeedbackActivity$2, reason: invalid class name */
    class AnonymousClass2 implements Callback {
        AnonymousClass2() {
        }

        @Override // okhttp3.Callback
        public void onFailure(Call call, IOException e) {
            Log.i("addCar", "反馈失败", e);
        }

        @Override // okhttp3.Callback
        public void onResponse(Call call, Response response) throws IOException {
            if (response.isSuccessful()) {
                String strString = response.body().string();
                Log.i("反馈成功", strString);
                final FeedbackRes feedbackRes = (FeedbackRes) JsonUtil.fromJson(strString, FeedbackRes.class);
                if (feedbackRes.isSuccess()) {
                    FeedbackActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.FeedbackActivity$2$$ExternalSyntheticLambda0
                        @Override // java.lang.Runnable
                        public final void run() {
                            AnonymousClass2.this.m139lambda$onResponse$0$comsidutechexpressFeedbackActivity$2();
                        }
                    });
                    FeedbackActivity.this.etFeedbackContent.setText("");
                    FeedbackActivity.this.etContact.setText("");
                    FeedbackActivity.this.finish();
                    return;
                }
                FeedbackActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.FeedbackActivity$2$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        AnonymousClass2.this.m140lambda$onResponse$1$comsidutechexpressFeedbackActivity$2(feedbackRes);
                    }
                });
            }
        }

        /* JADX INFO: renamed from: lambda$onResponse$0$com-sidutech-express-FeedbackActivity$2, reason: not valid java name */
        /* synthetic */ void m139lambda$onResponse$0$comsidutechexpressFeedbackActivity$2() {
            ToastUtil.show(FeedbackActivity.this, "反馈提交成功，感谢您的建议！");
        }

        /* JADX INFO: renamed from: lambda$onResponse$1$com-sidutech-express-FeedbackActivity$2, reason: not valid java name */
        /* synthetic */ void m140lambda$onResponse$1$comsidutechexpressFeedbackActivity$2(FeedbackRes feedbackRes) {
            ToastUtil.show(FeedbackActivity.this, feedbackRes.getMsg());
        }
    }
}
