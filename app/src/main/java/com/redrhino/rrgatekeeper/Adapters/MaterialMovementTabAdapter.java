package com.redrhino.rrgatekeeper.Adapters;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;

import com.redrhino.rrgatekeeper.Fragments.MaterialInListFragment;
import com.redrhino.rrgatekeeper.Fragments.MaterialOutListFragment;

public class MaterialMovementTabAdapter extends FragmentStatePagerAdapter {
    int tabcount;
    public MaterialMovementTabAdapter(FragmentManager SupportFragmentManager, int tabcount) {
        super(SupportFragmentManager, tabcount);
        this.tabcount = tabcount;
    }
    @Override
    public Fragment getItem(int position) {
        switch (position) {
            case 0:
                MaterialInListFragment materialInFragment = new MaterialInListFragment();
                return materialInFragment;
            case 1:
                MaterialOutListFragment materialOutFragment = new MaterialOutListFragment();
                return materialOutFragment;
        }
        return null;
    }
    @Override
    public int getCount() {
        return tabcount;
    }
}


