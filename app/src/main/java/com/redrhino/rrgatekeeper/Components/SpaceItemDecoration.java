package com.redrhino.rrgatekeeper.Components;

import android.graphics.Rect;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class SpaceItemDecoration extends RecyclerView.ItemDecoration {

    private int itemspace = 0;

    public SpaceItemDecoration(int i) {

        itemspace = i;
    }

    @Override
    public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {

        super.getItemOffsets(outRect, view, parent, state);
        outRect.bottom = itemspace;
        outRect.left = itemspace;
        outRect.right = itemspace;

        if (parent.getLayoutManager() instanceof GridLayoutManager) {

            if (parent.getChildLayoutPosition(view) == 0 || parent.getChildLayoutPosition(view) == 1) {   // for two cards in first row

                outRect.top = 0;

            } else {

                outRect.top = itemspace;
            }

        } else {

            if (parent.getChildLayoutPosition(view) == 0) {

                outRect.top = 12;

            } else {

                outRect.top = itemspace;
            }
        }


    }
}
