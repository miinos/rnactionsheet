package com.miinosoft.rnactionsheet;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.facebook.react.bridge.Callback;
import com.facebook.react.bridge.ReactApplicationContext;
import com.facebook.react.bridge.ReactContextBaseJavaModule;
import com.facebook.react.bridge.ReactMethod;
import com.facebook.react.bridge.ReadableArray;
import com.facebook.react.bridge.ReadableMap;
import com.facebook.react.bridge.ReadableType;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.concurrent.atomic.AtomicBoolean;

public class RNActionSheetModule extends ReactContextBaseJavaModule {
    private final ReactApplicationContext reactContext;

    public RNActionSheetModule(ReactApplicationContext reactContext) {
        super(reactContext);
        this.reactContext = reactContext;
    }

    @NonNull
    @Override
    public String getName() {
        return "RNActionSheet";
    }

    @ReactMethod
    public void showActionSheetWithOptions(ReadableMap options, final Callback onItemSelected) {
        if (options == null) {
            onItemSelected.invoke(-1);
            return;
        }

        final int cancelButtonIndex = (options.hasKey("cancelButtonIndex")
                && !options.isNull("cancelButtonIndex")
                && options.getType("cancelButtonIndex") == ReadableType.Number)
                ? options.getInt("cancelButtonIndex")
                : -1;

        final Activity activity = getCurrentActivity();

        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            onItemSelected.invoke(cancelButtonIndex);
            return;
        }

        final AtomicBoolean callbackInvoked = new AtomicBoolean(false);

        // Determine Dark / Light mode (respect explicit userInterfaceStyle, else follow OS theme)
        boolean systemDark = (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        boolean hasExplicitStyle = false;
        boolean isDark = systemDark;
        if (options.hasKey("userInterfaceStyle") && !options.isNull("userInterfaceStyle")) {
            String style = options.getString("userInterfaceStyle");
            if ("dark".equalsIgnoreCase(style)) {
                isDark = true;
                hasExplicitStyle = true;
            } else if ("light".equalsIgnoreCase(style)) {
                isDark = false;
                hasExplicitStyle = true;
            }
        }

        // Resolve default theme text & surface colors for Dark / Light mode compatibility
        int defaultTextColor;
        int secondaryTextColor;
        int destructiveColor;
        final int overrideBackgroundColor = isDark ? Color.parseColor("#1E1E1E") : Color.WHITE;

        if (hasExplicitStyle) {
            defaultTextColor = isDark ? Color.parseColor("#F5F5F5") : Color.parseColor("#1C1B1F");
            secondaryTextColor = isDark ? Color.parseColor("#B0B0B0") : Color.parseColor("#5F6368");
            destructiveColor = isDark ? Color.parseColor("#F2B8B5") : Color.parseColor("#B3261E");
        } else {
            defaultTextColor = resolveColorAttr(activity, android.R.attr.textColorPrimary);
            if (defaultTextColor == 0) {
                defaultTextColor = isDark ? Color.WHITE : Color.BLACK;
            }
            secondaryTextColor = resolveColorAttr(activity, android.R.attr.textColorSecondary);
            if (secondaryTextColor == 0) {
                secondaryTextColor = isDark ? Color.parseColor("#B0B0B0") : Color.parseColor("#5F6368");
            }
            // Destructive color: prefer ?attr/colorError from the Material/AppCompat theme
            // using dynamic lookup to stay compatible with AGP non-transitive R classes.
            int colorErrorAttr = activity.getResources().getIdentifier("colorError", "attr", activity.getPackageName());
            destructiveColor = colorErrorAttr != 0 ? resolveColorAttr(activity, colorErrorAttr) : 0;
            if (destructiveColor == 0) {
                destructiveColor = isDark ? Color.parseColor("#F2B8B5") : Color.parseColor("#B3261E");
            }
        }

        // Tint color if specified
        int tintColor = defaultTextColor;
        if (options.hasKey("tintColor") && !options.isNull("tintColor")) {
            try {
                String tintStr = options.getString("tintColor");
                if (tintStr != null) {
                    tintColor = Color.parseColor(tintStr);
                }
            } catch (Exception ignored) {
                tintColor = defaultTextColor;
            }
        }

        // Cancel button tint color if specified
        Integer cancelTintColor = null;
        if (options.hasKey("cancelButtonTintColor") && !options.isNull("cancelButtonTintColor")) {
            try {
                String cancelTintStr = options.getString("cancelButtonTintColor");
                if (cancelTintStr != null) {
                    cancelTintColor = Color.parseColor(cancelTintStr);
                }
            } catch (Exception ignored) {
                cancelTintColor = null;
            }
        }

        // Ripple selectable background resource ID
        TypedValue rippleValue = new TypedValue();
        int selectableBackgroundResId = 0;
        if (activity.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, rippleValue, true)) {
            selectableBackgroundResId = rippleValue.resourceId;
        }

        final boolean applyExplicitTheme = hasExplicitStyle;
        final int resolvedSelectableBackgroundResId = selectableBackgroundResId;
        final int resolvedTitleColor = defaultTextColor;
        final int resolvedMessageColor = secondaryTextColor;
        final int resolvedTextColor = tintColor;
        final Integer resolvedCancelTintColor = cancelTintColor;
        final int resolvedDestructiveColor = destructiveColor;
        final int dividerColor = (defaultTextColor & 0x00FFFFFF) | 0x1F000000;

        activity.runOnUiThread(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                if (callbackInvoked.compareAndSet(false, true)) {
                    onItemSelected.invoke(cancelButtonIndex);
                }
                return;
            }

            BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(activity);
            View bottomSheetView = LayoutInflater.from(activity).inflate(R.layout.bottom_sheet_layout, null);

            // Title
            TextView titleView = bottomSheetView.findViewById(R.id.bottom_sheet_title);
            titleView.setTextColor(resolvedTitleColor);
            if (options.hasKey("title") && !options.isNull("title") && options.getString("title") != null) {
                titleView.setText(options.getString("title"));
                titleView.setVisibility(View.VISIBLE);
            } else {
                titleView.setVisibility(View.GONE);
            }

            // Message
            TextView messageView = bottomSheetView.findViewById(R.id.bottom_sheet_message);
            messageView.setTextColor(resolvedMessageColor);
            if (options.hasKey("message") && !options.isNull("message") && options.getString("message") != null) {
                messageView.setText(options.getString("message"));
                messageView.setVisibility(View.VISIBLE);
            } else {
                messageView.setVisibility(View.GONE);
            }

            // Options list
            LinearLayout itemsContainer = bottomSheetView.findViewById(R.id.items_container);
            if (options.hasKey("options") && !options.isNull("options") && options.getArray("options") != null) {
                ReadableArray optionsArray = options.getArray("options");
                int size = optionsArray.size();

                for (int i = 0; i < size; i++) {
                    String optionText = optionsArray.isNull(i) ? "" : optionsArray.getString(i);
                    final int index = i;

                    boolean isDisabled = isDisabledIndex(options, i);
                    boolean isCancel = (i == cancelButtonIndex);

                    LinearLayout optionLayout = new LinearLayout(activity);
                    optionLayout.setOrientation(LinearLayout.HORIZONTAL);
                    optionLayout.setGravity(Gravity.CENTER_VERTICAL);
                    optionLayout.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));
                    optionLayout.setClickable(!isDisabled);
                    optionLayout.setFocusable(!isDisabled);
                    if (!isDisabled && resolvedSelectableBackgroundResId != 0) {
                        optionLayout.setBackgroundResource(resolvedSelectableBackgroundResId);
                    }

                    TextView textView = new TextView(activity);
                    textView.setText(optionText);
                    textView.setTextSize(16);

                    if (isDisabled) {
                        // Disabled items: 38% opacity on the text color
                        int disabledColor = (resolvedTextColor & 0x00FFFFFF) | 0x61000000;
                        textView.setTextColor(disabledColor);
                    } else if (isDestructiveIndex(options, i)) {
                        textView.setTextColor(resolvedDestructiveColor);
                    } else if (isCancel) {
                        // Cancel button: explicit tint if provided, else slightly dimmed
                        int cancelColor = resolvedCancelTintColor != null
                                ? resolvedCancelTintColor
                                : (resolvedTextColor & 0x00FFFFFF) | 0xB3000000;
                        textView.setTextColor(cancelColor);
                    } else {
                        textView.setTextColor(resolvedTextColor);
                    }

                    LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );
                    textView.setLayoutParams(textParams);
                    optionLayout.addView(textView);

                    if (!isDisabled) {
                        optionLayout.setOnClickListener(v -> {
                            if (callbackInvoked.compareAndSet(false, true)) {
                                onItemSelected.invoke(index);
                            }
                            bottomSheetDialog.dismiss();
                        });
                    }

                    itemsContainer.addView(optionLayout);

                    // Add divider if not last item — use dpToPx(1) not a raw pixel
                    if (i < size - 1) {
                        View divider = new View(activity);
                        LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                dpToPx(1)
                        );
                        dividerParams.setMargins(dpToPx(16), 0, dpToPx(16), 0);
                        divider.setLayoutParams(dividerParams);
                        divider.setBackgroundColor(dividerColor);
                        itemsContainer.addView(divider);
                    }
                }
            }

            // Handle cancellation (tap outside, back button, swipe down)
            bottomSheetDialog.setOnCancelListener(dialog -> {
                if (callbackInvoked.compareAndSet(false, true)) {
                    onItemSelected.invoke(cancelButtonIndex);
                }
            });

            bottomSheetDialog.setOnDismissListener(dialog -> {
                if (callbackInvoked.compareAndSet(false, true)) {
                    onItemSelected.invoke(cancelButtonIndex);
                }
            });

            bottomSheetDialog.setContentView(bottomSheetView);
            if (applyExplicitTheme) {
                bottomSheetDialog.setOnShowListener(dialog -> {
                    int sheetId = activity.getResources().getIdentifier(
                            "design_bottom_sheet", "id", activity.getPackageName());
                    View sheet = sheetId != 0 ? bottomSheetDialog.findViewById(sheetId) : null;
                    if (sheet != null && sheet.getBackground() != null) {
                        sheet.setBackgroundTintList(ColorStateList.valueOf(overrideBackgroundColor));
                    } else {
                        bottomSheetView.setBackgroundColor(overrideBackgroundColor);
                    }
                });
            }
            bottomSheetDialog.show();
        });
    }

    private boolean isDestructiveIndex(ReadableMap options, int index) {
        if (!options.hasKey("destructiveButtonIndex") || options.isNull("destructiveButtonIndex")) {
            return false;
        }
        ReadableType type = options.getType("destructiveButtonIndex");
        if (type == ReadableType.Number) {
            return options.getInt("destructiveButtonIndex") == index;
        } else if (type == ReadableType.Array) {
            ReadableArray array = options.getArray("destructiveButtonIndex");
            if (array != null) {
                for (int i = 0; i < array.size(); i++) {
                    if (array.getType(i) == ReadableType.Number && array.getInt(i) == index) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean isDisabledIndex(ReadableMap options, int index) {
        if (!options.hasKey("disabledButtonIndices") || options.isNull("disabledButtonIndices")) {
            return false;
        }
        ReadableArray array = options.getArray("disabledButtonIndices");
        if (array != null) {
            for (int i = 0; i < array.size(); i++) {
                if (array.getType(i) == ReadableType.Number && array.getInt(i) == index) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Resolves a color from the host Activity's theme by attribute ID.
     * Returns 0 if the attribute is not defined in the theme.
     */
    private int resolveColorAttr(Activity activity, int attrId) {
        TypedValue tv = new TypedValue();
        if (activity.getTheme().resolveAttribute(attrId, tv, true)) {
            if (tv.type >= TypedValue.TYPE_FIRST_COLOR_INT
                    && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                return tv.data;
            }
            // The attribute points to a color or ColorStateList resource reference
            if (tv.resourceId != 0) {
                try {
                    ColorStateList csl = ContextCompat.getColorStateList(activity, tv.resourceId);
                    if (csl != null) {
                        return csl.getDefaultColor();
                    }
                    return ContextCompat.getColor(activity, tv.resourceId);
                } catch (Exception ignored) {
                    return 0;
                }
            }
        }
        return 0;
    }

    private int dpToPx(int dp) {
        float density = reactContext.getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
}