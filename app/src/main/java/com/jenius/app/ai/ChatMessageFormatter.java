package com.jenius.app.ai;
import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.text.style.TypefaceSpan;
import androidx.core.content.ContextCompat;
import android.content.Context;
import android.graphics.Color;
public class ChatMessageFormatter {
    public static SpannableString formatMessage(String text, Context context) {
        SpannableString spannable = new SpannableString(text);
        int start = 0;
        while ((start = text.indexOf("**", start)) != -1) {
            int end = text.indexOf("**", start + 2);
            if (end != -1) {
                spannable.setSpan(new StyleSpan(Typeface.BOLD),
                        start, end + 2, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                start = end + 2;
            } else {
                break;
            }
        }
        start = 0;
        while ((start = text.indexOf("`", start)) != -1) {
            int end = text.indexOf("`", start + 1);
            if (end != -1 && end - start > 1) {
                if (start == 0 || text.charAt(start - 1) != '`') {
                    int color = Color.parseColor("#0066CC");
                    spannable.setSpan(new ForegroundColorSpan(color),
                            start, end + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    spannable.setSpan(new TypefaceSpan("monospace"),
                            start, end + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
                start = end + 1;
            } else {
                break;
            }
        }
        return spannable;
    }
}