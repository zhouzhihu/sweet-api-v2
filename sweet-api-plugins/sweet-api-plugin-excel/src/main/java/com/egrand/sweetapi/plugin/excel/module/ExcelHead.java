package com.egrand.sweetapi.plugin.excel.module;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

@Data
@Builder
public class ExcelHead implements Serializable {
    // TODO 待完善字段类型设置，还有字段校验

    /**
     * 字段名
     */
    private String field;

    /**
     * 中文描述
     */
    private String value;

    /**
     * 行索引
     */
    private Integer rowIndex;

    /**
     * 列索引
     */
    private Integer colIndex;

    /**
     * 合并信息的唯一标识
     */
    private String mergeKey;

    /**
     * 合并单元格起始行索引
     */
    private Integer mergeFirstRowIndex;

    /**
     * 合并单元格结束行索引
     */
    private Integer mergeLastRowIndex;

    /**
     * 合并单元格起始列索引
     */
    private Integer mergeFirstColumnIndex;

    /**
     * 合并单元格结束列索引
     */
    private Integer mergeLastColumnIndex;

}
