package com.ashu.canteen.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.ashu.canteen.fragments.OrderListFragment;

public class OrdersPagerAdapter extends FragmentStateAdapter {

    public OrdersPagerAdapter(@NonNull Fragment fragment) {
        super(fragment);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return OrderListFragment.newInstance("pending");
            case 1:
                return OrderListFragment.newInstance("ready");
            case 2:
                return OrderListFragment.newInstance("delivered");
            case 3:
                return OrderListFragment.newInstance("cancelled");
            default:
                return OrderListFragment.newInstance("pending");
        }
    }

    @Override
    public int getItemCount() {
        return 4; // Number of tabs (Pending, Ready, Delivered, Cancelled)
    }
} 