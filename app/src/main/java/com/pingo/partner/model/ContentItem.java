package com.pingo.partner.model;

public class ContentItem {
    String id, title, icon, banner, status, service_type_title, slug;
    boolean near_by = false;

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public boolean isNear_by() {
        return near_by;
    }

    public String getService_type_title() {
        return service_type_title;
    }

    public void setService_type_title(String service_type_title) {
        this.service_type_title = service_type_title;
    }

    public void setNear_by(boolean near_by) {
        this.near_by = near_by;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getBanner() {
        return banner;
    }

    public void setBanner(String banner) {
        this.banner = banner;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
