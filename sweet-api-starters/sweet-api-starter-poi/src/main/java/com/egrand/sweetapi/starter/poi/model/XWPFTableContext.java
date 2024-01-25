package com.egrand.sweetapi.starter.poi.model;

import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 表格操作上下文
 */
public class XWPFTableContext extends XWPFRunContext {

    /**
     * 操作表格
     */
    private XWPFTable table;

    /**
     * 数据
     */
    private List<Map<String, String>> data;

    /**
     * 模板所在行
     */
    private int templateRowIndex;

    /**
     * 合并字段
     */
    private String mergeField;

    /**
     * 合并列
     */
    private int mergeCol;

    /**
     * 合并行
     */
    private int[] mergeRows;

    public XWPFTableContext(XWPFRun run, XWPFTable table, List<Map<String, String>> data, int templateRowIndex, String mergeField, int mergeCol) {
        super(run);
        this.table = table;
        this.data = data;
        this.templateRowIndex = templateRowIndex;
        this.mergeField = mergeField;
        this.mergeCol = mergeCol;
        // 计算合并的行
        List<Integer> rowList = new ArrayList<>();
        if (null != data && data.size() > 0) {
            int row = 1;
            String value = "";
            for (int i = 0; i < data.size(); i++) {
                if (i == 0)
                    value = data.get(i).get(mergeField);
                else {
                    if (value.equals(data.get(i).get(mergeField)))
                        row++;
                    else {
                        rowList.add(row);
                        value = data.get(i).get(mergeField);
                        row = 1;
                    }
                }
            }
            rowList.add(row);
        }
        this.mergeRows = rowList.stream().mapToInt(i -> i).toArray();
    }

    public XWPFTable getTable() {
        return table;
    }

    public void setTable(XWPFTable table) {
        this.table = table;
    }

    public int getTemplateRowIndex() {
        return templateRowIndex;
    }

    public void setTemplateRowIndex(int templateRowIndex) {
        this.templateRowIndex = templateRowIndex;
    }

    public String getMergeField() {
        return mergeField;
    }

    public void setMergeField(String mergeField) {
        this.mergeField = mergeField;
    }

    public int getMergeCol() {
        return mergeCol;
    }

    public void setMergeCol(int mergeCol) {
        this.mergeCol = mergeCol;
    }

    public List<Map<String, String>> getData() {
        return data;
    }

    public void setData(List<Map<String, String>> data) {
        this.data = data;
    }

    public int[] getMergeRows() {
        return mergeRows;
    }

    public void setMergeRows(int[] mergeRows) {
        this.mergeRows = mergeRows;
    }
}
