package vn.hunghd.flutter.plugins.imagecropper;

import android.content.Intent;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.yalantis.ucrop.UCropActivity;

public class ImageCropperActivity extends UCropActivity {
    static final String EXTRA_TITLE = "image_cropper.title";
    static final String EXTRA_SUBTITLE = "image_cropper.subtitle";
    static final String EXTRA_CONFIRM_BUTTON_COLOR = "image_cropper.confirm_button_color";
    static final String EXTRA_TITLE_STYLE_PREFIX = "image_cropper.title_style";
    static final String EXTRA_SUBTITLE_STYLE_PREFIX = "image_cropper.subtitle_style";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        applyToolbarTitleCustomization();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        boolean handled = super.onCreateOptionsMenu(menu);
        tintConfirmButton(menu);
        return handled;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        boolean handled = super.onPrepareOptionsMenu(menu);
        tintConfirmButton(menu);
        return handled;
    }

    private void applyToolbarTitleCustomization() {
        TextView originalTitle = findViewById(com.yalantis.ucrop.R.id.toolbar_title);
        if (originalTitle == null) {
            return;
        }

        Intent intent = getIntent();
        String title = intent.getStringExtra(EXTRA_TITLE);
        String subtitle = intent.getStringExtra(EXTRA_SUBTITLE);
        boolean hasTitleStyle = hasStyleExtra(EXTRA_TITLE_STYLE_PREFIX);
        boolean hasSubtitleStyle = hasStyleExtra(EXTRA_SUBTITLE_STYLE_PREFIX);
        boolean hasSubtitle = subtitle != null && !subtitle.isEmpty();

        if (title == null && !hasSubtitle && !hasTitleStyle && !hasSubtitleStyle) {
            return;
        }

        if (title == null) {
            title = originalTitle.getText().toString();
        }

        ViewParent parent = originalTitle.getParent();
        if (!(parent instanceof ViewGroup)) {
            originalTitle.setText(title);
            applyTextStyle(originalTitle, EXTRA_TITLE_STYLE_PREFIX);
            return;
        }

        ViewGroup parentView = (ViewGroup) parent;
        LinearLayout titleGroup = new LinearLayout(this);
        titleGroup.setOrientation(LinearLayout.VERTICAL);
        titleGroup.setGravity(Gravity.CENTER);
        titleGroup.setBaselineAligned(false);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setGravity(Gravity.CENTER);
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        titleView.setIncludeFontPadding(false);
        titleView.setTextColor(originalTitle.getCurrentTextColor());
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_PX, originalTitle.getTextSize());
        titleView.setTypeface(originalTitle.getTypeface());
        applyTextStyle(titleView, EXTRA_TITLE_STYLE_PREFIX);
        titleGroup.addView(titleView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        if (hasSubtitle) {
            TextView subtitleView = new TextView(this);
            subtitleView.setText(subtitle);
            subtitleView.setGravity(Gravity.CENTER);
            subtitleView.setSingleLine(true);
            subtitleView.setEllipsize(TextUtils.TruncateAt.END);
            subtitleView.setIncludeFontPadding(false);
            subtitleView.setTextColor(originalTitle.getCurrentTextColor());
            subtitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            applyTextStyle(subtitleView, EXTRA_SUBTITLE_STYLE_PREFIX);
            titleGroup.addView(subtitleView, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        int titleIndex = parentView.indexOfChild(originalTitle);
        ViewGroup.LayoutParams params = originalTitle.getLayoutParams();
        originalTitle.setVisibility(View.GONE);
        parentView.addView(titleGroup, Math.max(titleIndex, 0), params);
    }

    private boolean hasStyleExtra(String prefix) {
        Intent intent = getIntent();
        return intent.hasExtra(prefix + "_color")
                || intent.hasExtra(prefix + "_font_size")
                || intent.hasExtra(prefix + "_font_weight")
                || intent.hasExtra(prefix + "_font_family");
    }

    private void applyTextStyle(TextView view, String prefix) {
        Intent intent = getIntent();
        if (intent.hasExtra(prefix + "_color")) {
            view.setTextColor(intent.getIntExtra(prefix + "_color", view.getCurrentTextColor()));
        }
        if (intent.hasExtra(prefix + "_font_size")) {
            view.setTextSize(TypedValue.COMPLEX_UNIT_SP, intent.getFloatExtra(prefix + "_font_size", view.getTextSize()));
        }

        int weight = intent.getIntExtra(prefix + "_font_weight", -1);
        String fontFamily = intent.getStringExtra(prefix + "_font_family");
        if (weight > 0 || fontFamily != null) {
            Typeface baseTypeface = fontFamily != null
                    ? Typeface.create(fontFamily, Typeface.NORMAL)
                    : view.getTypeface();
            if (weight > 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                view.setTypeface(Typeface.create(baseTypeface, weight, false));
            } else {
                view.setTypeface(Typeface.create(baseTypeface, weight >= 700 ? Typeface.BOLD : Typeface.NORMAL));
            }
        }
    }

    private void tintConfirmButton(Menu menu) {
        Intent intent = getIntent();
        if (!intent.hasExtra(EXTRA_CONFIRM_BUTTON_COLOR)) {
            return;
        }

        MenuItem cropItem = menu.findItem(com.yalantis.ucrop.R.id.menu_crop);
        if (cropItem == null || cropItem.getIcon() == null) {
            return;
        }

        Drawable icon = cropItem.getIcon().mutate();
        icon.setColorFilter(intent.getIntExtra(EXTRA_CONFIRM_BUTTON_COLOR, 0), PorterDuff.Mode.SRC_ATOP);
        cropItem.setIcon(icon);
    }
}
