package com.sidutech.express.util;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * 文件读写工具。
 *
 * M0 说明：反编译产物把 try-with-resources 还原成了嵌套 try/catch + 重复 close 的错误结构，
 * 且 catch 顺序不合法，无法直接编译。此处按语义重写为标准 try-with-resources，
 * 读写行为（文本逐行拼接、图片 JPEG 100% 质量）与原实现一致，异常仍向外抛出。
 */
public class FileUtil {
    public static void saveText(String path, String txt) throws IOException {
        BufferedWriter writer = new BufferedWriter(new FileWriter(path));
        try {
            writer.write(txt);
        } finally {
            writer.close();
        }
    }

    public static String openText(String path) throws IOException {
        StringBuilder sb = new StringBuilder();
        BufferedReader reader = new BufferedReader(new FileReader(path));
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        } finally {
            reader.close();
        }
        return sb.toString();
    }

    public static void saveImage(String path, Bitmap bitmap) throws IOException {
        FileOutputStream out = new FileOutputStream(path);
        try {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
        } finally {
            out.close();
        }
    }

    public static Bitmap openImage(String path) throws IOException {
        FileInputStream in = new FileInputStream(path);
        try {
            return BitmapFactory.decodeStream(in);
        } finally {
            in.close();
        }
    }
}
