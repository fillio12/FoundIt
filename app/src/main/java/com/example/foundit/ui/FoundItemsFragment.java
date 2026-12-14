package com.example.foundit.ui;

import com.example.foundit.model.Item;

public class FoundItemsFragment extends BaseItemsFragment {
    @Override
    protected String getStatusFilter() {
        return Item.STATUS_RETURNED;
    }
}
