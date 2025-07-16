package com.egrand.sweetapi.plugin.excel.module;

import com.alibaba.excel.metadata.Head;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteTableHolder;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;

import java.util.Base64;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ImageWriteHandler implements CellWriteHandler {

    private final Pattern base64Pattern; // Base64数据正则表达式

    public ImageWriteHandler() {
        this.base64Pattern = Pattern.compile("^data:image/(png|jpg|jpeg);base64,(.*)$");
    }

    @Override
    public void beforeCellCreate(WriteSheetHolder writeSheetHolder, WriteTableHolder writeTableHolder, Row row, Head head, Integer integer, Integer integer1, Boolean isHead) {

    }

    @Override
    public void afterCellCreate(WriteSheetHolder writeSheetHolder, WriteTableHolder writeTableHolder, Cell cell, Head head, Integer integer, Boolean isHead) {

    }

    @Override
    public void afterCellDataConverted(WriteSheetHolder writeSheetHolder, WriteTableHolder writeTableHolder, WriteCellData cellData, Cell cell, Head head, Integer integer, Boolean isHead) {

    }

    @Override
    public void afterCellDispose(WriteSheetHolder writeSheetHolder, WriteTableHolder writeTableHolder, List<WriteCellData<?>> list, Cell cell, Head head, Integer integer, Boolean isHead) {
        if (isHead) {
            return;
        }
        Sheet sheet = writeSheetHolder.getSheet();
        Workbook workbook = sheet.getWorkbook();

        int rowIndex = cell.getRowIndex();
        int colIndex = cell.getColumnIndex();
        try {// 获取单元格值
            String cellValue = getCellValue(cell);
            if (cellValue == null || cellValue.isEmpty()) {
                return;
            }

            // 检查是否为Base64图片格式
            Matcher matcher = base64Pattern.matcher(cellValue);
            if (matcher.matches()) {
                String format = matcher.group(1);
                String base64Data = matcher.group(2);

                // 解码Base64数据
                byte[] imageBytes = Base64.getDecoder().decode(base64Data);
                // 设置单元格宽度和高度
                // sheet.setColumnWidth(colIndex, 25 * 256);

                Row row = sheet.getRow(rowIndex);
                if (row == null) {
                    row = sheet.createRow(rowIndex);
                }
                row.setHeightInPoints(20);

                // 添加图片到工作簿
                int pictureIndex = workbook.addPicture(imageBytes, Workbook.PICTURE_TYPE_PNG);

                // 创建绘图 patriarch
                Drawing<?> drawing = sheet.createDrawingPatriarch();

                // 创建图片锚点（随单元格移动和调整大小）
                XSSFClientAnchor anchor = new XSSFClientAnchor(
                        0, 0, 0, 0,
                        (short) colIndex, rowIndex,
                        (short) (colIndex + 1), rowIndex + 1
                );
                anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_AND_RESIZE);

                // 创建图片并应用锚点
                drawing.createPicture(anchor, pictureIndex);
                cell.setCellValue("");
            }
        } catch (Exception e) {
            System.err.printf("处理图片失败 [行:%d,列:%d]: %s%n", rowIndex, colIndex, e.getMessage());
            e.printStackTrace();
        }
    }

    // 安全获取单元格值的辅助方法
    private String getCellValue(Cell cell) {
        try {
            CellType cellType = cell.getCellTypeEnum();
            if (cellType == CellType.STRING) {
                return cell.getStringCellValue();
            } else if (cellType == CellType.FORMULA) {
                return cell.getCellFormula();
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}
