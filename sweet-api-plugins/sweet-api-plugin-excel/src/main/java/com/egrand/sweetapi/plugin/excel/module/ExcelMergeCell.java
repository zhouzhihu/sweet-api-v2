package com.egrand.sweetapi.plugin.excel.module;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * 合并单元格
 */
@Data
@Builder
public class ExcelMergeCell implements Serializable {
    /**
     * 第一行索引值
     */
    private int firstRowIndex;

    /**
     * 最后一行索引值
     */
    private int lastRowIndex;

    /**
     * 第一列索引值
     */
    private int firstColumnIndex;

    /**
     * 最后一列索引值
     */
    private int lastColumnIndex;
}
