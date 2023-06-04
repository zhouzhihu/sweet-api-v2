package com.egrand.sweetapi.plugin;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@ApiModel(value = "ConnectionBaseInfo", description = "连接基础配置")
public class ConnectionBaseInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键")
    protected Long id;

    @ApiModelProperty(value = "名称")
    private String name;

    @ApiModelProperty(value = "编码")
    private String key;

    @ApiModelProperty(value = "类型")
    private String type;

    @ApiModelProperty(value = "请求超时")
    private int timeout;

    @ApiModelProperty(value = "扩展配置")
    private List<ConnectionExtendConfigInfo> extendConfigList;
}
