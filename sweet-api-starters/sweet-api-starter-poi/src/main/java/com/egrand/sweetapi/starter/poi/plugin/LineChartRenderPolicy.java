package com.egrand.sweetapi.starter.poi.plugin;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.deepoove.poi.XWPFTemplate;
import com.deepoove.poi.exception.RenderException;
import com.deepoove.poi.policy.RenderPolicy;
import com.deepoove.poi.template.ElementTemplate;
import com.deepoove.poi.template.run.RunTemplate;
import org.apache.poi.xddf.usermodel.chart.*;
import org.apache.poi.xwpf.usermodel.XWPFChart;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFRun;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class LineChartRenderPolicy implements RenderPolicy {

    private int chartIndex;

    public LineChartRenderPolicy() {
        this.chartIndex = 0;
    }

    public LineChartRenderPolicy(int chartIndex) {
        this.chartIndex = chartIndex;
    }

    @Override
    public void render(ElementTemplate eleTemplate, Object data, XWPFTemplate xwpfTemplate) {
        RunTemplate runTemplate = (RunTemplate) eleTemplate;
        XWPFRun run = runTemplate.getRun();
        try {
            run.setText("", 0);
            XWPFDocument document = run.getParent().getDocument();

            // 获取文档中的图表
            XWPFChart chart = document.getCharts().get(this.chartIndex);

            // 获取图表数据
            XDDFChartData chartData = chart.getChartSeries().get(0);
            // 清除原有的数据系列
            while (chartData.getSeriesCount() > 0) {
                chartData.removeSeries(0);
            }

            Map<String, Object> map = (Map<String, Object>) data;
            System.out.print(map);
            String[] legendArray = ((List<String>) map.get("legend")).toArray(new String[0]);
            String[] categoryArray = ((List<String>) map.get("category")).toArray(new String[0]);
            List<Integer[]> dataList = new ArrayList<>();
            List<List<Integer>> datas = (List<List<Integer>>) map.get("data");
            for (List<Integer> subList : datas) {
                Integer[] subArray = subList.toArray(new Integer[0]);
                dataList.add(subArray);
            }
            XDDFCategoryDataSource category = XDDFDataSourcesFactory.fromArray(categoryArray);
            // 添加新的数据系列
            for (int i = 0; i < legendArray.length; i++) {
                String legend = legendArray[i];
                Integer[] value = dataList.get(i);
                XDDFNumericalDataSource<Integer> values = XDDFDataSourcesFactory.fromArray(value);

                // 添加一个新的数据系列
                XDDFLineChartData.Series series = (XDDFLineChartData.Series) chartData.addSeries(category, values);
                series.setTitle(legend, null);
            }

            // 重新绘制图表
            chart.plot(chartData);
        } catch (Exception e) {
            throw new RenderException("lineChartRenderPolicy for " + eleTemplate + "error: " + e.getMessage(), e);
        }
    }
}
