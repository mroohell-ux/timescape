package com.sonyericsson.timescape.ui.util;

import android.content.res.Configuration;
import java.util.HashMap;

/* loaded from: classes.dex */
public class BackgroundResourcesManager {
    public static final int BG_ID_DEFAULT = 0;
    public static final String THEME_APP = "com.sonyericsson.defaultruntimethemes";
    public static final String THEME_NAME_BLACK = "com.sonyericsson.defaultruntimethemes.BlackThemeService";
    public static final String THEME_NAME_BLUE = "com.sonyericsson.defaultruntimethemes.BlueThemeService";
    public static final String THEME_NAME_GREEN = "com.sonyericsson.defaultruntimethemes.GreenThemeService";
    public static final String THEME_NAME_ORANGE = "com.sonyericsson.defaultruntimethemes.OrangeThemeService";
    public static final String THEME_NAME_PINK = "com.sonyericsson.defaultruntimethemes.PinkThemeService";
    public static final String THEME_NAME_PREFIX = "com.sonyericsson.defaultruntimethemes/";
    public static final String THEME_NAME_PURPLE = "com.sonyericsson.defaultruntimethemes.PurpleThemeService";
    public static final String THEME_NAME_RAINBOW = "com.sonyericsson.defaultruntimethemes.RainbowThemeService";
    public static final String THEME_NAME_RED = "com.sonyericsson.defaultruntimethemes.RedThemeService";
    public static final String THEME_NAME_YELLOW = "com.sonyericsson.defaultruntimethemes.YellowThemeService";
    public static final String THEME_PACKAGE = "com.sonyericsson.defaultruntimethemes";
    private static HashMap<String, Integer> mThemeBackgroundTable = new HashMap<>();

    public int getBackgroundResourceId(Configuration configuration) {
        return 0;
    }
}
