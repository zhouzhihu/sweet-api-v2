package com.egrand.sweetapi.plugin.excel.style;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.metadata.Head;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteTableHolder;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.poi.common.usermodel.HyperlinkType;
import org.apache.poi.ss.usermodel.*;

import java.util.List;

public class HyperLinkCellWriteHandler implements CellWriteHandler {
    @Override
    public void afterCellDispose(WriteSheetHolder writeSheetHolder, WriteTableHolder writeTableHolder,
                                 List<WriteCellData<?>> cellDataList, Cell cell, Head head, Integer relativeRowIndex,
                                 Boolean isHead) {
        String stringCellValue = cell.getCellType() == CellType.STRING
                ? cell.getStringCellValue()
                : null;
        JSONObject hyperLinkData = null;
        try {
            hyperLinkData = JSON.parseObject(stringCellValue);
        } catch (Exception e) {
        }
        if (StrUtil.isNotBlank(stringCellValue) && hyperLinkData != null) {
            // EasyExcel 默认使用WriteCellStyle管理样式，直接设置CellStyle会被覆盖。需通过StyleStrategy配置超链接样式
            // 将文件信息渲染成超链接格式 { "name“: "显示文本", "path": "文件路径(可以是相对路径，亦可以是绝对路径)" }
            Workbook workbook = writeSheetHolder.getSheet().getWorkbook();
            WriteCellData firstCellData = cellDataList.get(0);

            WriteCellStyle writeCellStyle = getWriteCellStyle(firstCellData);

            cell.setCellValue(hyperLinkData.getString("name"));

            CreationHelper creationHelper = workbook.getCreationHelper();
            Hyperlink hyperlink = creationHelper.createHyperlink(HyperlinkType.FILE);
            hyperlink.setAddress(hyperLinkData.getString("path"));
            cell.setHyperlink(hyperlink);// 添加超链接
            firstCellData.setWriteCellStyle(writeCellStyle);
        }
    }

    private static WriteCellStyle getWriteCellStyle(WriteCellData firstCellData) {
        WriteCellStyle writeCellStyle = firstCellData.getWriteCellStyle();
        if (writeCellStyle == null) {
            writeCellStyle = new WriteCellStyle();
        }
        WriteFont writeFont = new WriteFont();
        writeFont.setColor(IndexedColors.BLUE.getIndex()); // 蓝色字体
        writeFont.setUnderline(Font.U_SINGLE);             // 下划线
        writeFont.setFontName("宋体");
        // writeFont.setFontHeightInPoints((short) 12);    // 字体大小
        writeCellStyle.setWriteFont(writeFont);
        return writeCellStyle;
    }

}
