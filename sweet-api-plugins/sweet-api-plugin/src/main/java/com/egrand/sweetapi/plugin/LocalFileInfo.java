package com.egrand.sweetapi.plugin;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel(value = "LocalFileInfo", description = "文件信息")
public class LocalFileInfo {

    @ApiModelProperty("主键")
    protected Long id;

    @ApiModelProperty(value = "UNID")
    private String unid;

    @ApiModelProperty(value = "父ID")
    private Long parentId;

    @ApiModelProperty(value = "名称")
    private String name;

    @ApiModelProperty(value = "文件标识")
    private String code;

    @ApiModelProperty(value = "文件服务器附件ID")
    private Long fileId;

    @ApiModelProperty(value = "文件服务器附件类型")
    private String fileType;

    @ApiModelProperty(value = "文件大小(KB)")
    private BigDecimal fileSize;

    @ApiModelProperty(value = "文件服务器文件物理存储路径")
    private String filePath;

    @ApiModelProperty(value = "本地存储路径")
    private String localFilePath;

    @ApiModelProperty(value = "租户编码")
    private String tenant;
}
