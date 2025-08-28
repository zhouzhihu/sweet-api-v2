package com.egrand.sweetapi.plugin.excel.style;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.write.handler.SheetWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder;
import org.apache.poi.hssf.usermodel.HSSFDataValidation;
import org.apache.poi.ss.usermodel.DataValidation;
import org.apache.poi.ss.usermodel.DataValidationConstraint;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFDataValidation;

import java.util.Map;

/**
 * 自定义处理器设置下拉列表
 */
public class DropDownSheetWriteHandler implements SheetWriteHandler {

    /**
     * 下拉列表映射，key为列索引，value为下拉选项列表
     */
    private final Map<String, String> dropDownMap;

    /**
     * 设置下拉列表的行数范围 (从第1行到第100000行)
     */
    private static final int FIRST_ROW = 0;
    private static final int LAST_ROW = 100000;

    public DropDownSheetWriteHandler(Map<String, String> dropDownMap) {
        this.dropDownMap = dropDownMap;
    }

    @Override
    public void afterSheetCreate(WriteWorkbookHolder writeWorkbookHolder, WriteSheetHolder writeSheetHolder) {
        Sheet sheet = writeSheetHolder.getSheet();
        if (sheet == null) {
            return;
        }

        // 遍历下拉列表映射，为每个列设置下拉列表
        for (String columnIndex : dropDownMap.keySet()) {
            String options = dropDownMap.get(columnIndex);
            if (options == null || options.isEmpty()) {
                continue;
            }
            setDropDownList(sheet, StrUtil.split(options, "$$$"), Integer.parseInt(columnIndex));
        }
    }

    /**
     * 为指定列设置下拉列表
     * @param sheet 工作表
     * @param options 下拉选项数组
     * @param columnIndex 列索引 (0-based)
     */
    private void setDropDownList(Sheet sheet, String[] options, int columnIndex) {
        // 创建数据验证助手
        DataValidationHelper helper = sheet.getDataValidationHelper();

        // 创建下拉列表约束
        DataValidationConstraint constraint = helper.createExplicitListConstraint(options);

        // 设置数据验证的单元格范围
        CellRangeAddressList addressList = new CellRangeAddressList(
                FIRST_ROW, LAST_ROW,  // 行范围
                columnIndex, columnIndex  // 列范围（只设置指定列）
        );

        // 创建数据验证
        DataValidation dataValidation = helper.createValidation(constraint, addressList);

        // 设置验证失败时的提示信息
        if (dataValidation instanceof XSSFDataValidation) {
            // 兼容xlsx格式
            dataValidation.setShowErrorBox(true);
            dataValidation.setSuppressDropDownArrow(true);
        } else {
            // 兼容xls格式
            dataValidation.setShowErrorBox(true);
            ((HSSFDataValidation) dataValidation).setSuppressDropDownArrow(false);
        }

        // 将数据验证添加到sheet
        sheet.addValidationData(dataValidation);
    }
}
