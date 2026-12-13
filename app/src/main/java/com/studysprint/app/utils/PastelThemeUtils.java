package com.studysprint.app.utils;

import android.content.Context;
import androidx.core.content.ContextCompat;
import com.studysprint.app.R;

/**
 * Provides consistent pastel card themes matching the StudySprint design system.
 */
public final class PastelThemeUtils {
    public static final int THEME_PINK = 0;
    public static final int THEME_MINT = 1;
    public static final int THEME_INDIGO = 2;
    public static final int THEME_BLUE = 3;
    public static final int THEME_YELLOW = 4;

    private PastelThemeUtils() {}

    public static int getCardBackgroundColor(Context context, int themeIndex) {
        switch (Math.abs(themeIndex) % 5) {
            case THEME_MINT:
                return ContextCompat.getColor(context, R.color.mint_primary);
            case THEME_INDIGO:
                return ContextCompat.getColor(context, R.color.pastel_indigo_card);
            case THEME_BLUE:
                return ContextCompat.getColor(context, R.color.pastel_blue_card);
            case THEME_YELLOW:
                return ContextCompat.getColor(context, R.color.pastel_yellow_card);
            case THEME_PINK:
            default:
                return ContextCompat.getColor(context, R.color.pastel_pink_card);
        }
    }

    public static boolean isDarkTextOnCard(int themeIndex) {
        int normalized = Math.abs(themeIndex) % 5;
        return normalized != THEME_MINT && normalized != THEME_INDIGO;
    }

    public static int getTimelineDotColor(Context context, int themeIndex) {
        switch (Math.abs(themeIndex) % 5) {
            case THEME_MINT:
                return ContextCompat.getColor(context, R.color.mint_primary);
            case THEME_INDIGO:
                return ContextCompat.getColor(context, R.color.pastel_indigo_card);
            case THEME_BLUE:
                return ContextCompat.getColor(context, R.color.pastel_blue_accent);
            case THEME_YELLOW:
                return ContextCompat.getColor(context, R.color.pastel_yellow_accent);
            case THEME_PINK:
            default:
                return ContextCompat.getColor(context, R.color.pastel_pink_accent);
        }
    }
}
