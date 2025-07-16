package com.egrand.sweetapi.plugin.excel.module;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.enums.CellExtraTypeEnum;
import com.alibaba.excel.metadata.CellExtra;
import com.alibaba.excel.read.metadata.holder.ReadSheetHolder;
import com.egrand.sweetapi.starter.excel.listener.EgdAnalysisEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Excel分析时间监听器
 */
public abstract class ExcelAnalysisEventListener extends EgdAnalysisEventListener<Map<Integer, String>> {

    /**
     * 是否有错误
     */
    private boolean isError = false;

    /**
     * 是否只读取头数据
     */
    private boolean isReadHeadOnly = false;

    /**
     * 合并信息
     */
    private final List<CellExtra> cellExtraList = new ArrayList<>();

    /**
     * 表头列表(多行表头)
     */
    private final List<ExcelHead> headerList = new ArrayList<>();

    /**
     * 头Map
     */
    private final Map<Integer, Map<Integer, ExcelHead>> headMap = new HashMap<>();

    /**
     * 数据Map
     */
    private List<Map<Integer, String>> dataMap = new ArrayList<>();

    /**
     * 每隔100条存储数据库，实际使用中可以3000条，然后清理list ,方便内存回收
     */
    private int BATCH_COUNT = 100;

    @Override
    public void invokeHeadMap(Map<Integer,String> headMap, AnalysisContext context) {
        ReadSheetHolder readSheetHolder = ((ReadSheetHolder) context.currentReadHolder());
        Integer rowIndex = readSheetHolder.getRowIndex();
        Map<Integer, ExcelHead> excelHeadMap = new HashMap<>();
        headMap.forEach((colNo, value) -> excelHeadMap.put(colNo, ExcelHead.builder().value(value).build()));
        this.headMap.put(rowIndex, excelHeadMap);
    }

    @Override
    public void invoke(Map<Integer, String> data, AnalysisContext analysisContext) {
        if (this.isReadHeadOnly()) {
            return;
        }
        this.dataMap.add(data);
        if (this.dataMap.size() >= BATCH_COUNT) {
            this.process(this.dataMap);
            this.dataMap.clear();
        }
    }

    /**
     * 额外信息（合并单元格）
     *
     * @param extra 额外信息
     * @param context 分析上下文
     */
    @Override
    public void extra(CellExtra extra, AnalysisContext context) {
        if (extra.getType() == CellExtraTypeEnum.MERGE) {
            cellExtraList.add(extra);
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        // 处理多行表头
        invokeHeaderHandler();
        if (this.isReadHeadOnly()) {
            return;
        }
        if (!this.dataMap.isEmpty()) {
            this.process(this.dataMap);
            this.dataMap.clear();
        }
    }

    /**
     * 处理数据
     * @param dataMap 数据
     * @return 返回处理成功条数
     */
    protected abstract Integer process(List<Map<Integer, String>> dataMap);

    /**
     * 获取头
     * @return
     */
    public Map<Integer, Map<Integer, ExcelHead>> getHeadMap() {
        return this.headMap;
    }

    public boolean isError() {
        return isError;
    }

    public void setError(boolean error) {
        isError = error;
    }

    public boolean isReadHeadOnly() {
        return isReadHeadOnly;
    }

    public void setReadHeadOnly(boolean readHeadOnly) {
        isReadHeadOnly = readHeadOnly;
    }

    public void setBatchCount(int batchCount) {
        if (batchCount > 0) {
            BATCH_COUNT = batchCount;
        }
    }

    public List<ExcelHead> getHeaderList() {
        return headerList;
    }

    /**
     * 处理多行表头数据
     */
    private void invokeHeaderHandler() {
        List<ExcelHead> headList = new ArrayList<>();
        // 处理行
        for (Integer rowIndex : this.headMap.keySet()) {
            Map<Integer, ExcelHead> headRow = this.headMap.get(rowIndex);
            // 处理列
            for (Integer colIndex : headRow.keySet()) {
                ExcelHead excelHead = headRow.get(colIndex);
                if (excelHead == null || StrUtil.isAllBlank(excelHead.getField(), excelHead.getValue())) {
                    // 如果没有字段名，则跳过
                    continue;
                }
                // 检查是否是合并单元格
                CellExtra mergeInfo = null;
                for (CellExtra extra : cellExtraList) {
                    if (rowIndex >= extra.getFirstRowIndex() && rowIndex <= extra.getLastRowIndex() &&
                            colIndex >= extra.getFirstColumnIndex() && colIndex <= extra.getLastColumnIndex()) {
                        mergeInfo = extra;
                        break;
                    }
                }
                if (mergeInfo != null) {
                    String mergeKey = mergeInfo.getFirstRowIndex() + "_" + mergeInfo.getFirstColumnIndex() + "_" +
                            mergeInfo.getLastRowIndex() + "_" + mergeInfo.getLastColumnIndex();
                    if (rowIndex.equals(mergeInfo.getFirstRowIndex()) && colIndex.equals(mergeInfo.getFirstColumnIndex())) {
                        for (int i = mergeInfo.getLastRowIndex(); i >= mergeInfo.getFirstRowIndex(); i--) {
                            for (int j = mergeInfo.getLastColumnIndex(); j >= mergeInfo.getFirstColumnIndex(); j--) {
                                ExcelHead childNode = ExcelHead.builder()
                                        .field(excelHead.getField())
                                        .value(excelHead.getValue())
                                        .rowIndex(i)
                                        .colIndex(j)
                                        .mergeKey(mergeKey)
                                        .mergeFirstRowIndex(mergeInfo.getFirstRowIndex())
                                        .mergeLastRowIndex(mergeInfo.getLastRowIndex())
                                        .mergeFirstColumnIndex(mergeInfo.getFirstColumnIndex())
                                        .mergeLastColumnIndex(mergeInfo.getLastColumnIndex())
                                        .build();
                                headList.add(childNode);
                            }
                        }
                    }
                } else {
                    excelHead.setRowIndex(rowIndex);
                    excelHead.setColIndex(colIndex);
                    headList.add(excelHead);
                }
            }
        }
        this.headerList.addAll(headList);
    }
}
