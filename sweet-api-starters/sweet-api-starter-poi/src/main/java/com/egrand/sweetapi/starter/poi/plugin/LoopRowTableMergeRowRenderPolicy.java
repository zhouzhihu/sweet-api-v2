package com.egrand.sweetapi.starter.poi.plugin;

import com.deepoove.poi.util.Preconditions;
import com.deepoove.poi.util.TableTools;
import com.egrand.sweetapi.starter.poi.model.XWPFTableContext;
import org.apache.poi.xwpf.usermodel.*;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTcPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTVMerge;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STMerge;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class LoopRowTableMergeRowRenderPolicy extends LoopRowTableRenderPolicy {

    /**
     * 回调函数
     */
    private Function<XWPFTableContext, Object> callback;

    /**
     * 合并字段
     */
    private String mergeField;

    /**
     * 合并字段列
     */
    private int mergeCol;

    public LoopRowTableMergeRowRenderPolicy() {
        super();
    }

    public LoopRowTableMergeRowRenderPolicy(boolean onSameLine, String mergeField, int mergeCol) {
        super(onSameLine);
        this.mergeField = mergeField;
        this.mergeCol = mergeCol;
    }

    public LoopRowTableMergeRowRenderPolicy(String prefix, String suffix, String mergeField, int mergeCol) {
        super(prefix, suffix);
        this.mergeField = mergeField;
        this.mergeCol = mergeCol;
    }

    public LoopRowTableMergeRowRenderPolicy(String prefix, String suffix, boolean onSameLine, String mergeField, int mergeCol) {
        super(prefix, suffix, onSameLine);
        this.mergeField = mergeField;
        this.mergeCol = mergeCol;
    }

    @Override
    protected void afterloop(XWPFTable table, Object data, int templateRowIndex) {
        XWPFTableContext tableContext = new XWPFTableContext(table, (List<Map<String, String>>) data, templateRowIndex, this.mergeField, this.mergeCol);
        int mergeCol = tableContext.getMergeCol();
        int[] meregeRows = tableContext.getMergeRows();
        if (-1 != mergeCol) {
            if (null != meregeRows && meregeRows.length != 0) {
                int from = templateRowIndex;
                int to;
                for (int i = 0; i < meregeRows.length; i++) {
                    if (i == meregeRows.length - 1)
                        to = from + meregeRows[i] - 1;
                    else
                        to = from + meregeRows[i];
                    // TableTools.mergeCellsVertically(table, tableContext.getMergeCol(), from, to);
                    if (to < from) {
                        throw new IllegalStateException("To row to be merged must greater than or equal from row.");
                    }
                    for(int rowIndex = from; rowIndex <= to; ++rowIndex) {
                        XWPFTableCell cell = table.getRow(rowIndex).getCell(tableContext.getMergeCol());
                        CTTcPr tcPr = TableTools.getTcPr(cell);
                        CTVMerge vMerge = tcPr.addNewVMerge();
                        if (rowIndex == from) {
                            vMerge.setVal(STMerge.RESTART);
                        } else {
                            vMerge.setVal(STMerge.CONTINUE);
                        }
                    }
                    from = to;
                }
            }
        }
        if (null != this.callback)
            this.callback.apply(new XWPFTableContext(table, (List<Map<String, String>>) data, templateRowIndex, this.mergeField, this.mergeCol));
    }

    public LoopRowTableMergeRowRenderPolicy callback(Function<XWPFTableContext, Object> function) {
        this.callback = function;
        return this;
    }

    public String getMergeField() {
        return mergeField;
    }

    public void setMergeField(String mergeField) {
        this.mergeField = mergeField;
    }
}
