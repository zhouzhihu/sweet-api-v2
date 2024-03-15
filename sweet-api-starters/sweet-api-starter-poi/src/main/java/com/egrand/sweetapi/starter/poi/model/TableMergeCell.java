package com.egrand.sweetapi.starter.poi.model;

import java.io.Serializable;

/**
 * 表格合并Model
 */
public class TableMergeCell implements Serializable {
    /**
     * 列坐标
     */
    private int col;
    /**
     * 起始行坐标
     */
    private int fromRow;
    /**
     * 截止行坐标
     */
    private int toRow;

    public int getCol() {
        return col;
    }

    public void setCol(int col) {
        this.col = col;
    }

    public int getFromRow() {
        return fromRow;
    }

    public void setFromRow(int fromRow) {
        this.fromRow = fromRow;
    }

    public int getToRow() {
        return toRow;
    }

    public void setToRow(int toRow) {
        this.toRow = toRow;
    }
}
