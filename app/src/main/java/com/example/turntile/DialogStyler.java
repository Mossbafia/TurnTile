package com.example.turntile;

import android.content.Context;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

/**
 * Styles AlertDialogs to match the dark navy TurnTile theme.
 */
public final class DialogStyler {

    private DialogStyler() {
    }

    public static void styleDestructive(Context context, AlertDialog dialog) {
        applyBase(context, dialog, R.color.danger);
    }

    public static void styleConfirm(Context context, AlertDialog dialog) {
        applyBase(context, dialog, R.color.play_gold);
    }

    private static void applyBase(Context context, AlertDialog dialog, int positiveColorRes) {
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(R.drawable.bg_settings_card);
        }
        TextView title = dialog.findViewById(androidx.appcompat.R.id.alertTitle);
        if (title != null) {
            title.setTextColor(ContextCompat.getColor(context, R.color.text_cream));
        }
        TextView message = dialog.findViewById(android.R.id.message);
        if (message != null) {
            message.setTextColor(ContextCompat.getColor(context, R.color.text_slate));
        }
        Button negative = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
        if (negative != null) {
            negative.setTextColor(ContextCompat.getColor(context, R.color.text_cream));
        }
        Button positive = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (positive != null) {
            positive.setTextColor(ContextCompat.getColor(context, positiveColorRes));
        }
    }
}
