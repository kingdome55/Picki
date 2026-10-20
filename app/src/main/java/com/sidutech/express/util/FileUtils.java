package com.sidutech.express.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * 文件工具。
 *
 * M0 说明：原反编译产物把 try-with-resources 还原成了嵌套 try/catch + 重复 close 的错误结构，
 * 此处按语义重写为标准 try-with-resources，行为（1024 字节分块拷贝）完全一致。
 */
public class FileUtils {
    public static void copy(File src, File dest) throws IOException {
        try (FileInputStream in = new FileInputStream(src);
             FileOutputStream out = new FileOutputStream(dest)) {
            byte[] buffer = new byte[1024];
            int read;
            while ((read = in.read(buffer)) > 0) {
                out.write(buffer, 0, read);
            }
        }
    }
}
