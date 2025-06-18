package com.egrand.sweetapi.plugin.excel.module;

import com.alibaba.excel.write.handler.SheetWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder;
import org.apache.poi.ss.usermodel.Sheet;

import java.util.List;

public class FixedColumnWidthHandler implements SheetWriteHandler {
    private final List<Integer> columnWidth;

    public FixedColumnWidthHandler(List<Integer> columnWidth) {
        this.columnWidth = columnWidth;
    }

    @Override
    public void beforeSheetCreate(WriteWorkbookHolder writeWorkbookHolder, WriteSheetHolder writeSheetHolder) {

    }

    @Override
    public void afterSheetCreate(WriteWorkbookHolder writeWorkbookHolder, WriteSheetHolder writeSheetHolder) {
        Sheet sheet = writeSheetHolder.getSheet();
        int columnCount = writeSheetHolder.getHead().size();

        for (int i = 0; i < columnCount; i++) {
            sheet.setColumnWidth(i, columnWidth.get(columnWidth.size() == 1 ? 0 : i) * 256);
        }
    }
}
