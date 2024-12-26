package com.pingo.partner.model;

import android.graphics.drawable.Drawable;

public class MenuModel {

    public String menuName;
    public Drawable icon;
    public boolean hasChildren, isGroup;

    public MenuModel(String menuName, Drawable icon, boolean isGroup, boolean hasChildren) {
        this.menuName = menuName;
        this.icon = icon;
        this.isGroup = isGroup;
        this.hasChildren = hasChildren;
    }
}
