package com.example.utils;

import org.apache.tika.Tika;
import java.io.File;

public class DocumentParserUtil {
    private static final Tika tika = new Tika();

    public static String extractText(String filePath) {
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                return null;
            }
            // Tika 自动识别格式并提取纯文本
            String text = tika.parseToString(file);
            // 清理多余的空白符和换行
            return text.replaceAll("(?m)^[ \t]*\r?\n", "");
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}