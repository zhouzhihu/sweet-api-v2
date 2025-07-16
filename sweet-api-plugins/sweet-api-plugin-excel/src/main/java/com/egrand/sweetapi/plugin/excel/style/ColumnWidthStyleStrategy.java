package com.egrand.sweetapi.plugin.excel.style;

import com.alibaba.excel.metadata.Head;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.style.column.AbstractColumnWidthStyleStrategy;
import org.apache.poi.hssf.util.CellReference;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Sheet;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 自定义列宽策略 - 可以根据表头或内容自动调整列宽
 */
public class ColumnWidthStyleStrategy extends AbstractColumnWidthStyleStrategy {

    // 存储固定列宽配置（列名 -> 宽度）
    private final Map<String, Integer> columnWidthMap = new HashMap<>();

    // 是否根据内容自动调整列宽
    private final boolean autoSize;

    // 最大列宽限制
    private static final int MAX_COLUMN_WIDTH = 50;

    // 最小列宽限制
    private static final int MIN_COLUMN_WIDTH = 10;

    /**
     * 构造函数 - 指定固定列宽
     */
    public ColumnWidthStyleStrategy(Map<String, Integer> columnWidthMap) {
        this.columnWidthMap.putAll(columnWidthMap);
        this.autoSize = false;
    }

    /**
     * 构造函数 - 启用自动列宽
     */
    public ColumnWidthStyleStrategy(boolean autoSize) {
        this.autoSize = autoSize;
    }

    /**
     * 构造函数 - 混合模式（固定列宽 + 自动列宽）
     */
    public ColumnWidthStyleStrategy(Map<String, Integer> columnWidthMap, boolean autoSize) {
        this.columnWidthMap.putAll(columnWidthMap);
        this.autoSize = autoSize;
    }

    @Override
    protected void setColumnWidth(WriteSheetHolder writeSheetHolder, List<WriteCellData<?>> cellDataList, Cell cell,
                                  Head head, Integer relativeRowIndex, Boolean isHead) {
        Sheet sheet = writeSheetHolder.getSheet();
        int columnIndex = cell.getColumnIndex();
        String columnName = CellReference.convertNumToColString(columnIndex);

        // 1. 优先使用固定列宽配置
        if (columnWidthMap.containsKey(columnName)) {
            sheet.setColumnWidth(columnIndex, columnWidthMap.get(columnName) * 256);
            return;
        }

        // 2. 自动计算列宽（如果启用）
        if (autoSize) {
            String content;
            if (isHead && head != null && head.getHeadNameList() != null && !head.getHeadNameList().isEmpty()) {
                // 表头内容
                content = head.getHeadNameList().get(0);
            } else if (cellDataList != null && !cellDataList.isEmpty()) {
                // 单元格内容
                content = cellDataList.get(0).getStringValue();
            } else {
                return;
            }

            if (content != null) {
                // 计算内容长度
                int width = calculateColumnWidth(content);

                // 限制最大和最小宽度
                width = Math.max(MIN_COLUMN_WIDTH, Math.min(width, MAX_COLUMN_WIDTH));

                // 设置列宽（POI单位：1个字符宽度=256）
                sheet.setColumnWidth(columnIndex, width * 256);
            }
        }
    }

    /**
     * 计算字符串的实际显示宽度（考虑中英文混合）
     */
    private int calculateColumnWidth(String content) {
        if (content == null || content.isEmpty()) {
            return MIN_COLUMN_WIDTH;
        }

        int width = 0;
        for (char c : content.toCharArray()) {
            // 中文字符宽度算2，其他算1
            width += Character.UnicodeBlock.of(c) == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS ? 2 : 1;
        }

        // 添加一点余量
        return width + 2;
    }
}
