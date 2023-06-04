package com.egrand.sweetapi.plugin;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value = "ApiActuatorBaseInfo", description = "执行器基础配置")
public class ApiActuatorBaseInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键")
    protected Long id;

    @ApiModelProperty(value = "名称")
    private String name;

    @ApiModelProperty(value = "类型")
    private String type;

    @ApiModelProperty(value = "编码")
    private String key;

    @ApiModelProperty(value = "执行用户")
    private String userName;

    @ApiModelProperty(value = "api id")
    private Long apiId;

    @ApiModelProperty(value = "请求超时")
    private int timeout;
}
