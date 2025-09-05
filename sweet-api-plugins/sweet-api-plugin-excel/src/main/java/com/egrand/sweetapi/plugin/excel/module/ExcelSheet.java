package com.egrand.sweetapi.plugin.excel.module;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.poi.excel.ExcelReader;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.enums.CellExtraTypeEnum;
import com.alibaba.excel.read.metadata.holder.ReadSheetHolder;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.excel.write.builder.ExcelWriterBuilder;
import com.alibaba.excel.write.handler.AbstractSheetWriteHandler;
import com.alibaba.excel.write.handler.WriteHandler;
import com.alibaba.excel.write.merge.OnceAbsoluteMergeStrategy;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.metadata.fill.FillConfig;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.alibaba.excel.write.style.row.SimpleRowHeightStyleStrategy;
import com.egrand.sweetapi.core.IPageResult;
import com.egrand.sweetapi.core.LocalFileServiceFactory;
import com.egrand.sweetapi.plugin.excel.style.ColumnWidthStyleStrategy;
import com.egrand.sweetapi.plugin.excel.style.DropDownSheetWriteHandler;
import com.egrand.sweetapi.plugin.excel.style.HyperLinkCellWriteHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.SheetVisibility;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.ss.util.PaneInformation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
public class ExcelSheet {

    public static final Integer EXCEL_SHEET_ROW_MAX_SIZE = 1000001;

    /**
     * 页签名称
     */
    private String name;

    /**
     * 头行数
     */
    private Integer headRowNumber = 1;

    /**
     * 是否自动去除值的前后空格(默认true)
     */
    private boolean autoTrim = true;

    /**
     * excelModule
     */
    private ExcelModule excelModule;

    /**
     * Excel头
     */
    private final LinkedList<ExcelHead> headList = new LinkedList<>();

    /**
     * Excel 模板头
     */
    private final LinkedList<ExcelHead> tplHeadList = new LinkedList<>();

    /**
     * Excel 合并单元格
     */
    private final LinkedList<ExcelMergeCell> mergeCellList = new LinkedList<>();

    /**
     * Excel 冻结单元格
     */
    private PaneInformation paneInfo;

    /**
     * Excel 内容水平对齐方式(0: GENERAL, 1: LEFT, 2: CENTER, 3: RIGHT, 4: FILL, 5: JUSTIFY, 6: CENTER_CONTINUOUS, 7: DISTRIBUTED)
     * @see HorizontalAlignment#GENERAL
     */
    private Integer contentHorizontalAlignment = 1;

    /**
     * Excel 自定义写处理器
     */
    private final LinkedList<WriteHandler> customWriteHandlerList = new LinkedList<>();

    /**
     * Excel数据(key:行号;value:列(列号，列值))
     */
    Map<Integer, Map<Integer, Object>> rowMap = new HashMap<>();

    /**
     * 本地文件服务
     */
    private final LocalFileServiceFactory localFileServiceFactory;

    /**
     * 列宽
     */
    private List<Integer> columnWidthList = new LinkedList<>();

    /**
     * 模板文件路径
     */
    private String templateFilePath = "";

    public ExcelSheet(LocalFileServiceFactory localFileServiceFactory, String name, ExcelModule excelModule) {
        this.name = name;
        this.excelModule = excelModule;
        this.localFileServiceFactory = localFileServiceFactory;
    }

    /**
     * 生成模板文件
     * @param filePath 存储文件路径
     * @param data 行模板数据
     */
    public void generateTemplate(String filePath, List<List<String>> data) {
        ExcelWriterBuilder excelWriterBuilder = EasyExcel.write(filePath)
                .excelType(ExcelTypeEnum.XLSX)
                .autoCloseStream(true)
                .head(this.getHead());
        this.registerWriteHandler(excelWriterBuilder);
        excelWriterBuilder.sheet(this.name).doWrite(data);
    }

    /**
     * 导出模板文件
     * @param fileName 文件名
     * @param data 行模板数据
     */
    public ResponseEntity<?> executeTemplate(String fileName, List<List<String>> data) throws IOException {
        fileName = StrUtil.blankToDefault(fileName, "noName" + System.currentTimeMillis()) + ".xlsx";
        String tmpFilePath = this.localFileServiceFactory.getService().getTmpFilePath(fileName);
        this.generateTemplate(tmpFilePath, data);
        return this.excelModule.export(fileName, tmpFilePath);
    }

    /**
     * 导出Excel
     *
     * @param fileName 文件名
     * @return
     * @throws IOException
     */
    public ResponseEntity<?> execute(String fileName) throws IOException {
        fileName = StrUtil.blankToDefault(fileName, "noName" + System.currentTimeMillis()) + ".xlsx";
        String tmpFilePath = this.localFileServiceFactory.getService().getTmpFilePath(fileName);
        this.toFile(tmpFilePath);
        return this.excelModule.export(fileName, tmpFilePath);
    }

    /**
     * 分页导出Excel
     *
     * @param fileName 文件名
     * @return
     * @throws IOException
     */
    public ResponseEntity<?> execute(String fileName, Function<Consumer<IPageResult>, Integer> pageFun) throws IOException {
        fileName = StrUtil.blankToDefault(fileName, "noName" + System.currentTimeMillis()) + ".xlsx";
        String tmpFilePath = this.localFileServiceFactory.getService().getTmpFilePath(fileName);
        this.toFile(tmpFilePath, pageFun);
        return this.excelModule.export(fileName, tmpFilePath);
    }

    /**
     * 导出Excel
     *
     * @param filePath 文件路径
     * @return
     * @throws IOException
     */
    public void toFile(String filePath) throws IOException {
        ExcelWriterBuilder excelWriterBuilder = EasyExcel.write(filePath);
        if (StrUtil.isNotEmpty(this.templateFilePath)) {
            excelWriterBuilder.withTemplate(this.templateFilePath).head(this.getHead());
        } else {
            excelWriterBuilder.head(this.getHead());
            // Deprecated: 列宽不建议使用这种方式，请使用自定义列宽策略ColumnWidthStyleStrategy
            if(!columnWidthList.isEmpty()) {
                // 设置单元格宽度
                excelWriterBuilder.registerWriteHandler(new FixedColumnWidthHandler(columnWidthList));
            }
        }
        this.registerWriteHandler(excelWriterBuilder);
        ExcelWriter excelWriter = excelWriterBuilder.build();
        WriteSheet writeSheet = EasyExcel.writerSheet().build();
        writeSheet.setSheetName(this.name);
        excelWriter.write(this.getDataList(), writeSheet);
        excelWriter.finish();
    }

    /**
     * 分页生成Excel文件
     *
     * @param filePath 文件路径
     * @return
     * @throws IOException
     */
    public void toFile(String filePath, Function<Consumer<IPageResult>, Integer> pageFun) throws IOException {
        ExcelWriterBuilder excelWriterBuilder = EasyExcel.write(filePath);
        this.registerWriteHandler(excelWriterBuilder);
        ExcelWriter excelWriter;
        if (StrUtil.isNotEmpty(this.templateFilePath)) {
            excelWriterBuilder.withTemplate(this.templateFilePath);
            excelWriter = excelWriterBuilder.build();
            WriteSheet writeSheet = EasyExcel.writerSheet().build();
            pageFun.apply(page -> {
                excelWriter.fill(CollUtil.defaultIfEmpty(page.getRecords(), new ArrayList<>()), writeSheet);
                if (MapUtil.isNotEmpty(page.getExtra())) {
                    excelWriter.fill(page.getExtra(), writeSheet);
                }
            });
        } else {
            excelWriterBuilder.head(this.getHead());
            excelWriter = excelWriterBuilder.build();
            pageFun.apply(page -> {
                WriteSheet writeSheet = EasyExcel.writerSheet(1).build();
                writeSheet.setSheetNo((int) (page.getPage() * page.getLimit() / EXCEL_SHEET_ROW_MAX_SIZE + 1));
                writeSheet.setSheetName(this.name + writeSheet.getSheetNo());
                this.row(page.getRecords());
                excelWriter.write(this.getDataList(), writeSheet);
                this.rowMap.clear();
            });
        }
        excelWriter.finish();
    }

    /**
     * 分页导出Excel（带模板文件的支持包含非行数据，即复杂填充）
     *
     * @param fileName 文件名
     * @param pageFun  回调函数
     * @param dataMap  单个单元格填充对象
     * @return
     * @throws IOException
     */
    public ResponseEntity<?> execute2(String fileName, Function<Consumer<IPageResult>, Integer> pageFun,
                                      Map<String, Object> dataMap) throws IOException {
        fileName = StrUtil.blankToDefault(fileName, "noName" + System.currentTimeMillis()) + ".xlsx";
        String tmpFilePath = this.localFileServiceFactory.getService().getTmpFilePath(fileName);
        ExcelWriterBuilder excelWriterBuilder = EasyExcel.write(tmpFilePath);
        this.registerWriteHandler(excelWriterBuilder);
        ExcelWriter excelWriter;
        if (StrUtil.isNotEmpty(this.templateFilePath)) {
            excelWriterBuilder.withTemplate(this.templateFilePath);
            excelWriter = excelWriterBuilder.build();
            WriteSheet writeSheet = EasyExcel.writerSheet().build();
            pageFun.apply(page -> {
                if (dataMap != null) {
                    excelWriter.fill(dataMap, writeSheet);
                }
                if (CollUtil.isNotEmpty(page.getRecords())) {
                    excelWriter.fill(page.getRecords(), writeSheet);
                } else {
                    excelWriter.fill(new ArrayList<>(), writeSheet);
                }
            });
        } else {
            excelWriterBuilder.head(this.getHead());
            excelWriter = excelWriterBuilder.build();
            pageFun.apply(page -> {
                WriteSheet writeSheet = EasyExcel.writerSheet(1).build();
                writeSheet.setSheetNo((int) (page.getPage() * page.getLimit() / EXCEL_SHEET_ROW_MAX_SIZE + 1));
                writeSheet.setSheetName(this.name + writeSheet.getSheetNo());
                this.row(page.getRecords());
                excelWriter.write(this.getDataList(), writeSheet);
                this.rowMap.clear();
            });
        }
        excelWriter.finish();
        return this.excelModule.export(fileName, tmpFilePath);
    }

    /**
     * 不分页导出Excel(填充列表)
     *
     * @param fileName 文件名
     * @return
     * @throws IOException
     */
    public ResponseEntity<?> executeFill(String fileName, List<Map<String, Object>> dataList) throws IOException {
        fileName = StrUtil.blankToDefault(fileName, "noName" + System.currentTimeMillis()) + ".xlsx";
        String tmpFilePath = this.localFileServiceFactory.getService().getTmpFilePath(fileName);
        ExcelWriterBuilder excelWriterBuilder = EasyExcel.write(tmpFilePath);
        ExcelWriter excelWriter;
        if (StrUtil.isNotEmpty(this.templateFilePath)) {
            excelWriterBuilder.withTemplate(this.templateFilePath);
        } else {
            excelWriterBuilder.head(this.getHead());
        }
        this.registerWriteHandler(excelWriterBuilder);
        excelWriter = excelWriterBuilder.build();
        WriteSheet writeSheet = EasyExcel.writerSheet().build();
        if (CollUtil.isNotEmpty(dataList)) {
            excelWriter.fill(dataList, writeSheet);
        } else {
            excelWriter.fill(new ArrayList<>(), writeSheet);
        }
        excelWriter.finish();
        return this.excelModule.export(fileName, tmpFilePath);
    }

    /**
     * 不分页导出Excel(复杂的填充)
     *
     * @param fileName 文件名
     * @return
     * @throws IOException
     */
    public ResponseEntity<?> executeFill(String fileName, List<Map<String, Object>> dataList, Map<String, Object> map) throws IOException {
        fileName = StrUtil.blankToDefault(fileName, "noName" + System.currentTimeMillis()) + ".xlsx";
        String tmpFilePath = this.localFileServiceFactory.getService().getTmpFilePath(fileName);
        ExcelWriterBuilder excelWriterBuilder = EasyExcel.write(tmpFilePath);
        ExcelWriter excelWriter;
        if (StrUtil.isNotEmpty(this.templateFilePath)) {
            excelWriterBuilder.withTemplate(this.templateFilePath);
        } else {
            excelWriterBuilder.head(this.getHead());
        }
        this.registerWriteHandler(excelWriterBuilder);
        excelWriter = excelWriterBuilder.build();
        WriteSheet writeSheet = EasyExcel.writerSheet().build();
        FillConfig fillConfig = FillConfig.builder().forceNewRow(Boolean.TRUE).build();
        if (CollUtil.isNotEmpty(dataList)) {
            excelWriter.fill(dataList, fillConfig, writeSheet);
        } else {
            excelWriter.fill(new ArrayList<>(), fillConfig, writeSheet);
        }
        if (map != null && !map.isEmpty()) {
            excelWriter.fill(map, writeSheet);
        }
        excelWriter.finish();
        return this.excelModule.export(fileName, tmpFilePath);
    }

    /**
     * 导入Excel
     *
     * @param fun 回调函数
     */
    public void execute(Function<List<Map<String, Object>>, Integer> fun) {
        ExcelAnalysisEventListener listener = new ExcelAnalysisEventListener() {
            /**
             * 处理数据
             * @param dataMap
             * @return 是否成功
             */
            @Override
            protected Integer process(List<Map<Integer, String>> dataMap) {
                try {
                    List<Map<String, Object>> rowList = this.getRowList(dataMap);
                    if (null == rowList || rowList.size() == 0) {
                        return 0;
                    }
                    return fun.apply(rowList);
                } catch (Exception e) {
                    log.error(e.getMessage());
                    return 0;
                }
            }

            /**
             * 将Excel识别的行列数据转换为适合插入数据库的字段和值的数据结构
             * @param dataList
             * @return
             */
            public List<Map<String, Object>> getRowList(List<Map<Integer, String>> dataList) {
                if (null == dataList || dataList.size() == 0) {
                    return null;
                }
                setTplHeadFieldFromHead();
                List<Map<String, Object>> rowList = new ArrayList<>();
                dataList.forEach(dataMap -> {
                    // 构建行数据
                    Map<String, Object> rowMap = new HashMap<>();
                    dataMap.keySet().forEach(colNo -> {
                        // 构建列数据
                        // TODO 这里可以扩展一些在Excel模板中没有的，但是必须的数据。例如：创建人信息、UNID等，也可以考虑用方法扩展数据
                        // TODO 这里可以考虑字段类型转换
                        ExcelHead excelHead = getExcelHeadFromTplHead(colNo);
                        if (null != excelHead) {
                            rowMap.put(excelHead.getField(), dataMap.get(colNo));
                        }
                    });
                    rowList.add(rowMap);
                });
                return rowList;
            }
        };
        if (isExists()) {
            EasyExcel.read(this.templateFilePath, listener).autoTrim(this.autoTrim).autoCloseStream(true).headRowNumber(headRowNumber)
                    .sheet(name).doRead();
            return;
        }
        // 获取第一个非隐藏的sheet索引
        int firstSheetIndex = getFirstSheetIndex(this.templateFilePath);
        EasyExcel.read(this.templateFilePath, listener).autoTrim(this.autoTrim).autoCloseStream(true).headRowNumber(headRowNumber)
                .sheet(firstSheetIndex).doRead();
    }

    /**
     * 导入Excel
     *
     * @param fun 行数据的回调函数
     * @param validateFun 验证表头的回调函数
     */
    public void execute(Function<List<Map<String, Object>>, Integer> fun,
                        Function<Map<Integer, Map<Integer, ExcelHead>>, Integer> validateFun) {
        ExcelAnalysisEventListener listener = new ExcelAnalysisEventListener() {
            /**
             * 处理数据
             * @param dataMap
             * @return 是否成功
             */
            @Override
            protected Integer process(List<Map<Integer, String>> dataMap) {
                try {
                    List<Map<String, Object>> rowList = this.getRowList(dataMap);
                    if (null == rowList || rowList.size() == 0) {
                        return 0;
                    }
                    return fun.apply(rowList);
                } catch (Exception e) {
                    log.error(e.getMessage());
                    return 0;
                }
            }

            /**
             * 将Excel识别的行列数据转换为适合插入数据库的字段和值的数据结构
             * @param dataList
             * @return
             */
            public List<Map<String, Object>> getRowList(List<Map<Integer, String>> dataList) {
                if (null == dataList || dataList.size() == 0) {
                    return null;
                }
                setTplHeadFieldFromHead();
                List<Map<String, Object>> rowList = new ArrayList<>();
                dataList.forEach(dataMap -> {
                    // 构建行数据
                    Map<String, Object> rowMap = new HashMap<>();
                    dataMap.keySet().forEach(colNo -> {
                        // 构建列数据
                        // TODO 这里可以扩展一些在Excel模板中没有的，但是必须的数据。例如：创建人信息、UNID等，也可以考虑用方法扩展数据
                        // TODO 这里可以考虑字段类型转换
                        ExcelHead excelHead = getExcelHeadFromTplHead(colNo);
                        if (null != excelHead) {
                            rowMap.put(excelHead.getField(), dataMap.get(colNo));
                        }
                    });
                    rowList.add(rowMap);
                });
                return rowList;
            }

            @Override
            public boolean hasNext(AnalysisContext context) {
                ReadSheetHolder readSheetHolder = ((ReadSheetHolder) context.currentReadHolder());
                Integer rowIndex = readSheetHolder.getRowIndex();
                if (headRowNumber > 0 && rowIndex >= headRowNumber - 1) {
                    Integer result = validateFun.apply(getHeadMap());
                    return result > 0;
                }
                return super.hasNext(context);
            }
        };
        if (isExists()) {
            EasyExcel.read(this.templateFilePath, listener).autoTrim(this.autoTrim).autoCloseStream(true).headRowNumber(headRowNumber)
                    .sheet(name).doRead();
            return;
        }
        // 获取第一个非隐藏的sheet索引
        int firstSheetIndex = getFirstSheetIndex(this.templateFilePath);
        EasyExcel.read(this.templateFilePath, listener).autoTrim(this.autoTrim).autoCloseStream(true).headRowNumber(headRowNumber)
                .sheet(firstSheetIndex).doRead();
    }

    private boolean isExists() {
        boolean sheetExists = false;
        try (ExcelReader excelReader = new ExcelReader(this.templateFilePath, 0)) {
            List<String> sheetNames = excelReader.getSheetNames();
            if (sheetNames != null && sheetNames.size() > 0) {
                sheetExists = sheetNames.stream().anyMatch(sn -> Objects.equals(sn, this.name));
            }
        }
        return sheetExists;
    }

    /**
     * 将Excel识别的行列数据转换为适合插入数据库的字段和值的数据结构，如果不配置head对应列，则以列号作为key返回
     *
     * @param fun
     */
    public void execute2(Function<List<Map<String, Object>>, Integer> fun) {
        ExcelAnalysisEventListener listener = new ExcelAnalysisEventListener() {
            /**
             * 处理数据
             * @param dataMap
             * @return 是否成功
             */
            @Override
            protected Integer process(List<Map<Integer, String>> dataMap) {
                try {
                    List<Map<String, Object>> rowList = this.getRowList(dataMap);
                    if (null == rowList || rowList.size() == 0) {
                        return 0;
                    }
                    return fun.apply(rowList);
                } catch (Exception e) {
                    log.error(e.getMessage());
                    return 0;
                }
            }

            /**
             * 将Excel识别的行列数据转换为适合插入数据库的字段和值的数据结构
             * @param dataList
             * @return
             */
            public List<Map<String, Object>> getRowList(List<Map<Integer, String>> dataList) {
                if (null == dataList || dataList.size() == 0) {
                    return null;
                }
                setTplHeadFieldFromHead();
                List<Map<String, Object>> rowList = new ArrayList<>();
                dataList.forEach(dataMap -> {
                    // 构建行数据
                    Map<String, Object> rowMap = new HashMap<>();
                    dataMap.keySet().forEach(colNo -> {
                        // 构建列数据
                        // TODO 这里可以扩展一些在Excel模板中没有的，但是必须的数据。例如：创建人信息、UNID等，也可以考虑用方法扩展数据
                        // TODO 这里可以考虑字段类型转换
                        ExcelHead excelHead = getExcelHeadFromTplHead(colNo);
                        if (null != excelHead) {
                            String key = excelHead.getField();
                            if (StrUtil.isEmpty(excelHead.getField())) {
                                key = colNo + "";
                            }
                            rowMap.put(key, dataMap.get(colNo));
                        }
                    });
                    rowList.add(rowMap);
                });
                return rowList;
            }
        };
        EasyExcel.read(this.templateFilePath, listener).autoTrim(this.autoTrim).autoCloseStream(true).headRowNumber(headRowNumber)
                .sheet(name).doRead();
    }

    /**
     * 上传模板文件，并获取模板头信息
     *
     * @param tplFile
     * @return
     * @throws IOException
     */
    public ExcelSheet file(MultipartFile tplFile) throws IOException {
        this.templateFilePath = this.localFileServiceFactory.getService().uploadTemplateFile(tplFile);
        this.initTplHead();
        return this;
    }

    /**
     * 指定本地文件key，从远程文件服务器下载文件
     *
     * @param key 关键字
     * @return
     * @throws IOException
     */
    public ExcelSheet file(String key) throws IOException {
        this.templateFilePath = this.localFileServiceFactory.getService().getFilePath(key);
        this.initTplHead();
        return this;
    }

    /**
     * 指定本地文件，并获取模板头信息
     *
     * @param path 路径
     * @return
     * @throws IOException
     */
    public ExcelSheet localFile(String path) throws IOException {
        if (StrUtil.isNotEmpty(path) && new java.io.File(path).exists()) {
            this.templateFilePath = path;
        } else {
            throw new IOException("未找到[" + path + "]路径的文件！");
        }
        this.initTplHead();
        return this;
    }

    /**
     * 获取模板头
     *
     * @return
     */
    public LinkedList<ExcelHead> getTplHeadList() {
        return tplHeadList;
    }

    /**
     * 获取单元格合并信息
     *
     * @return
     */
    public LinkedList<ExcelMergeCell> getMergeCellList() {
        return mergeCellList;
    }

    /**
     * 设置Sheet名称
     *
     * @param name 名称
     * @return
     */
    public ExcelSheet name(String name) {
        this.name = name;
        return this;
    }

    /**
     * 设置Sheet头行数
     *
     * @param headRowNumber 头行号
     * @return
     */
    public ExcelSheet headRowNumber(Integer headRowNumber) {
        this.headRowNumber = headRowNumber;
        return this;
    }

    /**
     * 增加头
     *
     * @param field 字段
     * @param value 列值
     * @return
     */
    public ExcelSheet head(String field, String value) {
        headList.add(ExcelHead.builder().field(field).value(value).build());
        return this;
    }

    /**
     * 增加头
     *
     * @param heads 头集合
     * @return
     */
    public ExcelSheet head(Map<String, String> heads) {
        heads.entrySet()
                .stream()
                .filter(it -> it.getValue() != null)
                .forEach(entry -> head(entry.getKey(), entry.getValue()));
        return this;
    }

    /**
     * 设置列宽
     * @param columnWidths
     * @return
     */
    public ExcelSheet columnWidth(List<Integer> columnWidths){
        this.columnWidthList = columnWidths;
        return this;
    }

    /**
     * 增加行数据
     *
     * @param rowNumber 行号
     * @param row       行数据
     * @return
     */
    public ExcelSheet row(Integer rowNumber, Map<String, Object> row) {
        if (null == row && row.size() == 0) {
            return this;
        }
        if (this.tplHeadList.size() != 0) {
            // 有模板
            if (this.headList.size() == 0) {
                // 没有头信息则直接组装行数据
                Map<Integer, Object> rowData = new HashMap<>();
                int col = 1;
                for (String key : row.keySet()) {
                    rowData.put(col, row.get(key));
                    col++;
                }
                this.rowMap.put(rowNumber, rowData);
            } else {
                // 有头则按模板头组装数据(有字段则取数据中值，没有字段则直接空字符串）
                this.setTplHeadFieldFromHead();
                Map<Integer, Object> rowData = new HashMap<>();
                int colNo = 0;
                for (ExcelHead excelHead : this.tplHeadList) {
                    colNo++;
                    if (row.containsKey(excelHead.getField())) {
                        rowData.put(colNo, row.get(excelHead.getField()));
                    } else {
                        rowData.put(colNo, "");
                    }
                }
                this.rowMap.put(rowNumber, rowData);
            }
        } else {
            // 无模板
            Map<Integer, Object> rowData = new HashMap<>();
            if (this.headList.size() == 0) {
                // 没有头信息则直接组装行数据
                int col = 1;
                for (String key : row.keySet()) {
                    rowData.put(col, row.get(key));
                    col++;
                }
            } else {
                // 有头则按头的顺序组装行数据
                for (ExcelHead excelHead : headList) {
                    if (row.containsKey(excelHead.getField())) {
                        rowData.put(this.getColNumberFromHead(excelHead.getField()), row.get(excelHead.getField()));
                    }
                }
            }
            this.rowMap.put(rowNumber, rowData);
        }

        return this;
    }

    /**
     * 批量增加行数据
     *
     * @param rows 批量行数据
     * @return
     */
    public ExcelSheet row(List<Map<String, Object>> rows) {
        if (null == rows || rows.size() == 0) {
            return this;
        }
        for (int i = 0; i < rows.size(); i++) {
            int j = i;
            row(j++, rows.get(i));
        }
        return this;
    }

    /**
     * 增加合并单元格信息
     * @param firstRow 第一行索引值
     * @param lastRow 最后一行索引值
     * @param firstCol 第一列索引值
     * @param lastCol 最后一列索引值
     * @return
     */
    public ExcelSheet merge(int firstRow, int lastRow, int firstCol, int lastCol) {
        ExcelMergeCell mergeCell = ExcelMergeCell.builder()
                .firstRowIndex(firstRow)
                .lastRowIndex(lastRow)
                .firstColumnIndex(firstCol)
                .lastColumnIndex(lastCol)
                .build();
        this.mergeCellList.add(mergeCell);
        return this;
    }

    /**
     * 增加合并单元格信息
     *
     * @param mergeList 批量合并单元格信息
     * @return
     */
    public ExcelSheet merge(List<Map<String, Integer>> mergeList) {
        if (null == mergeList || mergeList.isEmpty()) {
            return this;
        }
        for (Map<String, Integer> mergeCell : mergeList) {
            ExcelMergeCell excelMergeCell = ExcelMergeCell.builder()
                    .firstRowIndex(mergeCell.get("firstRow"))
                    .lastRowIndex(mergeCell.get("lastRow"))
                    .firstColumnIndex(mergeCell.get("firstCol"))
                    .lastColumnIndex(mergeCell.get("lastCol"))
                    .build();
            this.mergeCellList.add(excelMergeCell);
        }
        return this;
    }

    /**
     * 冻结窗格配置
     * @param colSplit 冻结的列数
     * @param rowSplit 冻结的行数
     * @param leftmostColumn 右方可见的首列
     * @param topRow 下方可见的首行
     */
    public ExcelSheet freezePane(int colSplit, int rowSplit, int leftmostColumn, int topRow) {
        paneInfo = new PaneInformation((short) colSplit, (short) rowSplit, (short) topRow, (short) leftmostColumn,
               PaneInformation.PANE_LOWER_RIGHT, true);
        return this;
    }

    /**
     * 内容单元格水平对齐方式
     * @param alignment 对齐方式
     */
    public ExcelSheet contentHorizontalAlignment(Integer alignment) {
        this.contentHorizontalAlignment = alignment;
        return this;
    }

    /**
     * 增加自定义写处理器
     * @param writeHandler 自定义写处理器
     */
    public ExcelSheet customWriteHandler(WriteHandler writeHandler) {
        if (null != writeHandler) {
            this.customWriteHandlerList.add(writeHandler);
        }
        return this;
    }

    /**
     * 统一注册写处理器
     * @param excelWriterBuilder EasyExcel写构建器
     */
    private void registerWriteHandler(ExcelWriterBuilder excelWriterBuilder) {
        // 注册合并单元格处理器
        for (ExcelMergeCell mergeCell : this.mergeCellList) {
            excelWriterBuilder.registerWriteHandler(new OnceAbsoluteMergeStrategy(
                    mergeCell.getFirstRowIndex(),
                    mergeCell.getLastRowIndex(),
                    mergeCell.getFirstColumnIndex(),
                    mergeCell.getLastColumnIndex()
            ));
        }
        // 注册冻结窗格处理器
        PaneInformation paneInfo = this.paneInfo;
        excelWriterBuilder.registerWriteHandler(new AbstractSheetWriteHandler() {
            @Override
            public void afterSheetCreate(WriteWorkbookHolder writeWorkbookHolder, WriteSheetHolder writeSheetHolder) {
                // 获取当前sheet
                Sheet sheet = writeSheetHolder.getSheet();
                // 冻结窗口（参数含义：冻结的列数，冻结的行数，右方可见的首列，下方可见的首行）[0, 1, 0, 1]
                if (null != paneInfo) {
                    sheet.createFreezePane(
                            paneInfo.getVerticalSplitPosition(),
                            paneInfo.getHorizontalSplitPosition(),
                            paneInfo.getVerticalSplitLeftColumn(),
                            paneInfo.getHorizontalSplitTopRow()
                    );
                }
            }
        });
        // 注册自定义写处理器
        if (!this.customWriteHandlerList.isEmpty()) {
            for (WriteHandler customWriteHandler : this.customWriteHandlerList) {
                excelWriterBuilder.registerWriteHandler(customWriteHandler);
            }
        }
    }

    /**
     * 注册图片处理器
     */
    public ExcelSheet registerImageWriteHandler() {
        this.customWriteHandlerList.add(new ImageWriteHandler());
        return this;
    }

    /**
     * 注册表格的行/列样式处理器
     */
    public ExcelSheet registerHorizontalCellStyle() {
        // 创建标题样式
        WriteCellStyle headCellStyle = new WriteCellStyle();
        // 透明背景
        headCellStyle.setFillPatternType(FillPatternType.NO_FILL);

        WriteFont headFont = new WriteFont();
        headFont.setFontName("宋体");
        headFont.setFontHeightInPoints((short) 12);
        headFont.setBold(true);
        headCellStyle.setWriteFont(headFont);

        // 创建内容样式
        WriteCellStyle contentCellStyle = new WriteCellStyle();
        try {
            HorizontalAlignment contentHorizontalAlign = HorizontalAlignment.forInt(this.contentHorizontalAlignment);
            contentCellStyle.setHorizontalAlignment(contentHorizontalAlign);
        } catch (Exception e) {
            contentCellStyle.setHorizontalAlignment(HorizontalAlignment.LEFT);
        }
        contentCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        // 设置字体
        WriteFont contentFont = new WriteFont();
        contentFont.setFontName("宋体");
        contentFont.setFontHeightInPoints((short) 12);
        contentCellStyle.setWriteFont(contentFont);
        // 设置内容区边框样式
        contentCellStyle.setBorderLeft(BorderStyle.THIN);
        contentCellStyle.setBorderRight(BorderStyle.THIN);
        contentCellStyle.setBorderTop(BorderStyle.THIN);
        contentCellStyle.setBorderBottom(BorderStyle.THIN);
        contentCellStyle.setLeftBorderColor(IndexedColors.BLACK.getIndex());
        contentCellStyle.setRightBorderColor(IndexedColors.BLACK.getIndex());
        contentCellStyle.setTopBorderColor(IndexedColors.BLACK.getIndex());
        contentCellStyle.setBottomBorderColor(IndexedColors.BLACK.getIndex());

        this.customWriteHandlerList.add(new HorizontalCellStyleStrategy(headCellStyle, contentCellStyle));
        return this;
    }

    /**
     * 注册行高处理器
     * @param headRowHeight 表头行高
     * @param contentRowHeight 内容行高
     */
    public ExcelSheet registerRowHeightStyle(Short headRowHeight, Short contentRowHeight) {
        this.customWriteHandlerList.add(new SimpleRowHeightStyleStrategy(headRowHeight, contentRowHeight));
        return this;
    }

    /**
     * 注册列宽处理器
     * 列宽配置示例：{ "A": 10, "B": 20, "C": 30 } 表示列A的宽度为10(可显示10个英文字符或5个中文字符)，列B的宽度为20，列C的宽度为30
     * @param columnWidthMap 列宽配置(key:列名[例如 A/B/C];value:列宽)
     * @param autoSize 是否自动列宽
     */
    public ExcelSheet registerColumnWidthStyle(Map<String, Integer> columnWidthMap, boolean autoSize) {
        this.customWriteHandlerList.add(new ColumnWidthStyleStrategy(columnWidthMap, autoSize));
        return this;
    }

    /**
     * 注册超链接样式
     * 单元格超链接格式：{ name: "", path: "" } name：显示名称，path：跳转地址
     */
    public ExcelSheet registerHyperLinkCellStyle() {
        this.customWriteHandlerList.add(new HyperLinkCellWriteHandler());
        return this;
    }

    /**
     * 注册下拉列表处理器
     * @param dropDownMap 下拉列表映射，key为列索引，value为下拉选项列表
     * @return
     */
    public ExcelSheet registerDropDownListHandler(Map<String, String> dropDownMap) {
        this.customWriteHandlerList.add(new DropDownSheetWriteHandler(dropDownMap));
        return this;
    }

    /**
     * 自动去除空格
     * @param autoTrim 是否自动去除空格，默认为true
     */
    public ExcelSheet autoTrim(boolean autoTrim) {
        this.autoTrim = autoTrim;
        return this;
    }

    private void initTplHead() {
        ExcelAnalysisEventListener listener = new ExcelAnalysisEventListener() {
            private int rowIndex = 0;

            @Override
            protected Integer process(List<Map<Integer, String>> dataMap) {
                return 0;
            }

            @Override
            public boolean hasNext(AnalysisContext context) {
                if (headRowNumber >= rowIndex) {
                    return true;
                }
                rowIndex++;
                return false;
            }
        };
        listener.setReadHeadOnly(true);
        // 获取第一个非隐藏的sheet索引
        int firstSheetIndex = getFirstSheetIndex(this.templateFilePath);
        EasyExcel.read(this.templateFilePath, listener).autoTrim(this.autoTrim).autoCloseStream(true)
                .headRowNumber(headRowNumber).extraRead(CellExtraTypeEnum.MERGE).sheet(firstSheetIndex).doRead();
        // 获取头信息
        List<ExcelHead> headList = listener.getHeaderList();
        List<ExcelHead> heads = CollUtil.filterNew(headList, head -> head.getRowIndex() == headRowNumber - 1)
                .stream()
                .sorted(Comparator.comparing(ExcelHead::getColIndex))
                .map(head -> {
                    multiRowValueHandler(headList, head);
                    return head;
                })
                .collect(Collectors.toList());
        if (!heads.isEmpty()) {
            this.tplHeadList.addAll(heads);
        }
    }

    /**
     * 获取第一个非隐藏的sheet索引
     * @param filePath 文件路径
     * @return
     */
    private int getFirstSheetIndex(String filePath) {
        // POI 4.1.2中，对File对象支持readOnly参数，对InputStream不支持
        int firstSheetIndex = 0;
        // 因此优先使用File对象处理
        try (// 使用WorkbookFactory自动识别文件类型并创建合适的Workbook实例
             Workbook workbook = WorkbookFactory.create(new File(filePath), null, true)) {
            int sheetCount = workbook.getNumberOfSheets();
            for (int i = 0; i < sheetCount; i++) {
                SheetVisibility sheetVisibility = workbook.getSheetVisibility(i);
                if (sheetVisibility == null || sheetVisibility == SheetVisibility.VISIBLE) {
                    firstSheetIndex = i;
                    break;
                }
            }
        } catch (IOException e) {
            // 如果File方式失败，尝试使用InputStream（不指定readOnly参数）
            try (FileInputStream fis = new FileInputStream(filePath);
                 // 使用WorkbookFactory自动识别文件类型并创建合适的Workbook实例
                 Workbook workbook = WorkbookFactory.create(fis)) {
                int sheetCount = workbook.getNumberOfSheets();
                for (int i = 0; i < sheetCount; i++) {
                    SheetVisibility sheetVisibility = workbook.getSheetVisibility(i);
                    if (sheetVisibility == null || sheetVisibility == SheetVisibility.VISIBLE) {
                        firstSheetIndex = i;
                        break;
                    }
                }
            } catch (IOException ex) {
                log.error("获取激活的sheet索引失败: {}", ex.getMessage(), ex);
            }
        }
        return firstSheetIndex;
    }

    /**
     * 查找同列不同行的上级单元格信息，并拼接到当前单元格的值中，直到找到最上级的单元格为止。
     * @param headList
     * @param node
     */
    private static void multiRowValueHandler(List<ExcelHead> headList, ExcelHead node) {
        if (headList == null || headList.isEmpty()) {
            return;
        }
        List<ExcelHead> parentList = CollUtil.filterNew(headList, head -> head.getRowIndex() <= node.getRowIndex() - 1
                && head.getColIndex().equals(node.getColIndex())).stream().sorted((a, b) -> {
            if (a.getRowIndex().equals(b.getRowIndex())) {
                return b.getColIndex().compareTo(a.getColIndex());
            }
            return b.getRowIndex().compareTo(a.getRowIndex());
        }).collect(Collectors.toList());
        if (parentList.isEmpty()) {
            return;
        }
        StringBuilder value = new StringBuilder(node.getValue());
        for (ExcelHead parent : parentList) {
            if (parent.getMergeKey() != null && !parent.getMergeKey().equals(node.getMergeKey())) {
                value.insert(0, StrUtil.nullToDefault(parent.getValue(), "") + "_");
            }
        }
        node.setValue(value.toString());
    }

    /**
     * 获取头数据
     *
     * @return
     */
    private List<List<String>> getHead() {
        // 1、没有给出头信息则返回空
        // 2、模板头不为空也返回空，以模板头为准
        if (headList.isEmpty() || !this.tplHeadList.isEmpty()) {
            return new ArrayList<>();
        }
        List<List<String>> head = new ArrayList<>();
        for (ExcelHead excelHead : headList) {
            List<String> col = new ArrayList<>();
            Collections.addAll(col, excelHead.getValue().split(","));
            head.add(col);
        }
        return head;
    }

    /**
     * 获取数据
     *
     * @return
     */
    private List<List<Object>> getDataList() {
        if (null == this.rowMap || this.rowMap.size() == 0) {
            return new ArrayList<>();
        }
        List<List<Object>> dataList = new ArrayList<>();
        this.rowMap.forEach((rowNo, row) -> {
            List<Object> rowData = new ArrayList<>();
            row.forEach((colNo, col) -> rowData.add(col));
            dataList.add(rowData);
        });
        return dataList;
    }

    /**
     * 根据给出的头信息，设置模板头字段
     */
    private void setTplHeadFieldFromHead() {
        if (this.headList.size() == 0 || this.tplHeadList.size() == 0) {
            return;
        }
        this.tplHeadList.forEach(tplHead -> {
            this.headList.forEach(head -> {
                if (head.getValue().equals(tplHead.getValue())) {
                    tplHead.setField(head.getField());
                }
            });
        });
    }

    private ExcelHead getExcelHeadFromTplHead(Integer colNo) {
        if (this.tplHeadList.size() == 0) {
            return null;
        }
        for (int i = 0; i < this.tplHeadList.size(); i++) {
            if (i == colNo.intValue()) {
                return this.tplHeadList.get(i);
            }
        }
        return null;
    }

    /**
     * 从头中获取字段所属列号
     *
     * @param field 列名
     * @return 返回列号
     */
    private Integer getColNumberFromHead(String field) {
        int colNo = 0;
        boolean isHave = false;
        for (ExcelHead excelHead : this.headList) {
            colNo++;
            if (excelHead.getField().equals(field)) {
                isHave = true;
                break;
            }
        }
        return isHave ? colNo : 0;
    }
}
