package com.example.foundit.ui;

import com.example.foundit.model.Item;

public class LostItemsFragment extends BaseItemsFragment {
    @Override
    protected String getStatusFilter() {
        return Item.STATUS_ACTIVE;
    }
}

