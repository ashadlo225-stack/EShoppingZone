package com.eshoppingzone.website.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Getter
@Setter
@Builder
public class NotificationItemDto {
    private String id;
    private String title;
    private String message;
    private String type; // ORDER, WALLET, STORE, SYSTEM
    private String icon; // 📦, 💳, 🚚, 🛍️, 🎉
    private String timeAgo;
    private String link;
    private boolean unread;
    private String createdAt;

    public NotificationItemDto() {}

    public NotificationItemDto(String id, String title, String message, String type, String icon, String timeAgo, String link, boolean unread, String createdAt) {
        this.id = id;
        this.title = title;
        this.message = message;
        this.type = type;
        this.icon = icon;
        this.timeAgo = timeAgo;
        this.link = link;
        this.unread = unread;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public String getTimeAgo() { return timeAgo; }
    public void setTimeAgo(String timeAgo) { this.timeAgo = timeAgo; }

    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }

    public boolean isUnread() { return unread; }
    public void setUnread(boolean unread) { this.unread = unread; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public static NotificationItemDtoBuilder builder() {
        return new NotificationItemDtoBuilder();
    }

    public static class NotificationItemDtoBuilder {
        private String id;
        private String title;
        private String message;
        private String type;
        private String icon;
        private String timeAgo;
        private String link;
        private boolean unread;
        private String createdAt;

        public NotificationItemDtoBuilder id(String id) { this.id = id; return this; }
        public NotificationItemDtoBuilder title(String title) { this.title = title; return this; }
        public NotificationItemDtoBuilder message(String message) { this.message = message; return this; }
        public NotificationItemDtoBuilder type(String type) { this.type = type; return this; }
        public NotificationItemDtoBuilder icon(String icon) { this.icon = icon; return this; }
        public NotificationItemDtoBuilder timeAgo(String timeAgo) { this.timeAgo = timeAgo; return this; }
        public NotificationItemDtoBuilder link(String link) { this.link = link; return this; }
        public NotificationItemDtoBuilder unread(boolean unread) { this.unread = unread; return this; }
        public NotificationItemDtoBuilder createdAt(String createdAt) { this.createdAt = createdAt; return this; }

        public NotificationItemDto build() {
            return new NotificationItemDto(id, title, message, type, icon, timeAgo, link, unread, createdAt);
        }
    }
}
