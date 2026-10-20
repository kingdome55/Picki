package com.sidutech.express.util;

import android.content.Context;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Date;

/* JADX INFO: loaded from: classes2.dex */
public class OutPutUtil {
    private boolean isOpen = false;

    public static void writeLogToFile(Context context, String message) {
        try {
            FileWriter fileWriter = new FileWriter(new File(context.getExternalFilesDir(null), "app_debug.log"), true);
            fileWriter.append((CharSequence) (new Date() + ": " + message + "\n"));
            fileWriter.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
