package com.ashu.canteen.interfaces;

import com.ashu.canteen.model.Order;

public interface OnOrderClickListener {
    void onOrderClick(Order order);
    void onStatusChange(Order order, String newStatus);
} 