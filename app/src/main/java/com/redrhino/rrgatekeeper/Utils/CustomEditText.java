package com.redrhino.rrgatekeeper.Utils;

import android.content.Context;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextUtils;
import android.util.AttributeSet;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import androidx.appcompat.widget.AppCompatEditText;

public class CustomEditText extends AppCompatEditText {
    private InputFilter unwantedCharacterFilter;

    public CustomEditText(Context context) {
        super(context);
    }

    public CustomEditText(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public CustomEditText(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    private void init() {
        setFilters(new InputFilter[]{});
    }

    private InputFilter getUnwantedCharacterFilter() {
        if (null == unwantedCharacterFilter) {
            unwantedCharacterFilter = new InputFilter() {
                @Override
                public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
                    if (!TextUtils.isEmpty(source)) {
                        for (int index = start; index < end; index++) {

                            int type = Character.getType(source.charAt(index));

                            if (type == Character.SURROGATE || type == Character.NON_SPACING_MARK
                                    || type == Character.OTHER_SYMBOL || type == Character.OTHER_LETTER) {
                                return "";
                            }

                        }
                    }
                    return null;
                }
            };
        }
        return unwantedCharacterFilter;
    }

    @Override
    public void setFilters(InputFilter[] filters) {
        List<InputFilter> filterList = new ArrayList<>(Arrays.asList(filters));
        filterList.add(getUnwantedCharacterFilter());
        InputFilter specifiedFilters[] = filterList.toArray(new InputFilter[]{});
        super.setFilters(specifiedFilters);
    }


}