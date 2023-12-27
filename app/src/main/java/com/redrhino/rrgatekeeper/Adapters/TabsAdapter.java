package com.redrhino.rrgatekeeper.Adapters;

import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.content.res.AppCompatResources;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import com.redrhino.rrgatekeeper.Activities.HomepageActivity;
import com.redrhino.rrgatekeeper.R;

import java.util.ArrayList;
import java.util.List;

public class TabsAdapter extends FragmentPagerAdapter {

    private final List<Fragment> mFragmentList = new ArrayList<>();
    HomepageActivity homepageActivity;
//    String[] tabstitles=new String[]{"Entry","Exit","Alerts","Profile","Search"};
    String[] tabstitles=new String[]{"Entry","Exit","Alerts","Noti..","Search"};

    public TabsAdapter(HomepageActivity homepageActivity, FragmentManager fm) {
        super(fm);
        this.homepageActivity = homepageActivity;
    }

    @Override
    public Fragment getItem(int i) {
        return mFragmentList.get(i);
    }

    public void addFragment(Fragment fragment) {
        mFragmentList.add(fragment);

    }

    @Override
    public int getCount() {
        return mFragmentList.size();
    }


    public View getTabView(int position) {

        View view = LayoutInflater.from(homepageActivity).inflate(R.layout.customtab, null);
        ImageView iv_customtab = view.findViewById(R.id.iv_customtab);
        TextView tv_customtab = view.findViewById(R.id.tv_customtab);
        tv_customtab.setText(tabstitles[position]);

        Drawable drawable = null;
        switch (position) {
            case 0:
                drawable = AppCompatResources.getDrawable(homepageActivity, R.drawable.ic_barrier_colored);
                tv_customtab.setTextColor(homepageActivity.getResources().getColor(R.color.colorAccent));
                break;
            case 1:
                drawable = AppCompatResources.getDrawable(homepageActivity, R.drawable.ic_exit_default);
                tv_customtab.setTextColor(homepageActivity.getResources().getColor(R.color.tab_default));

                break;
            case 2:
                drawable = AppCompatResources.getDrawable(homepageActivity, R.drawable.ic_bell_default);
                tv_customtab.setTextColor(homepageActivity.getResources().getColor(R.color.tab_default));
                break;
            case 3:
                drawable = AppCompatResources.getDrawable(homepageActivity, R.drawable.ic_profile_default);
                tv_customtab.setTextColor(homepageActivity.getResources().getColor(R.color.tab_default));
                break;
            case 4:
                drawable = AppCompatResources.getDrawable(homepageActivity, R.drawable.ic_search_default);
                tv_customtab.setTextColor(homepageActivity.getResources().getColor(R.color.tab_default));
                break;
            default:
                drawable = AppCompatResources.getDrawable(homepageActivity, R.drawable.ic_barrier_colored);
                tv_customtab.setTextColor(homepageActivity.getResources().getColor(R.color.colorAccent));
                break;
        }

        iv_customtab.setImageDrawable(drawable);

        return view;

    }
}
