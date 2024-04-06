package com.egrand.sweetapi.starter.poi.model;

public class BookmarkText {
    /**
     * 书签
     */
    private String bookmark;

    /**
     * 插入的内容
     */
    private String text;

    public BookmarkText() {}

    public BookmarkText(String bookmark, String text) {
        this.bookmark = bookmark;
        this.text = text;
    }

    public String getBookmark() {
        return bookmark;
    }

    public void setBookmark(String bookmark) {
        this.bookmark = bookmark;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
