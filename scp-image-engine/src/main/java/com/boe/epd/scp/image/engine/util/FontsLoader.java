package com.boe.epd.scp.image.engine.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.io.File;
import java.io.FileInputStream;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Component
@Slf4j
public class FontsLoader {
    public static final String FONT_REG_EX = ".+-([IB]).ttf$";
    public static final Pattern FONT_PATTREN = Pattern.compile(FONT_REG_EX, Pattern.CASE_INSENSITIVE);
    public static final String TEXT_BOLD = "B";
    public static final String TEXT_ITALIC = "I";
    public static ConcurrentHashMap<String, Font> FONTS_CACHE = new ConcurrentHashMap<>();
    @Value("${application.ttf-zh-path}")
    private String ttfZhPath;

    public Font getFont(String fontName, int fontSize) {
        int style = Font.PLAIN;
        Matcher matcher = FONT_PATTREN.matcher(fontName);
        if (matcher.matches()) {
            if (matcher.group(1).equals(TEXT_BOLD)) {
                style = Font.BOLD;
            } else if (matcher.group(1).equals(TEXT_ITALIC)) {
                style = Font.ITALIC;
            }
            fontName = fontName.replaceAll("-([IB])", "");
        }
        Font rawFont = FONTS_CACHE.containsKey(fontName) ? FONTS_CACHE.get(fontName) : loadFont(fontName);
        return rawFont != null ? rawFont.deriveFont(style, fontSize) : new Font(null, style, fontSize);
    }

    public Font loadFont(String fontName) {
        File file = new File(ttfZhPath + File.separator + fontName);
        Font font = null;
        if (!file.exists()) {
            log.warn("Font not exsits : " + fontName);
            return font;
        }
        try (FileInputStream fis = new FileInputStream(file)) {
            font = Font.createFont(Font.TRUETYPE_FONT, fis);
            if (font != null) {
                FONTS_CACHE.put(fontName, font);
            }
        } catch (Exception ex) {
            log.error("Load font error : " + fontName, ex);
        }
        return font;
    }
}
