package org.jeecg.base.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableLogic;
import org.jeecg.common.constant.ProvinceCityArea;
import org.jeecg.common.util.SpringContextUtils;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 设备信息表
 * @Author: jeecg-boot
 * @Date:   2026-12-30
 * @Version: V1.0
 */
@Data
@TableName("biz_iot_device")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="设备信息表")
public class BizIotDevice implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private java.lang.String id;
	/**设备id*/
	@Excel(name = "设备id", width = 15)
    @Schema(description = "设备id")
    private java.lang.String deviceId;
	/**设备mac*/
	@Excel(name = "设备mac", width = 15)
    @Schema(description = "设备mac")
    private java.lang.String deviceMac;
	/**设备名字*/
	@Excel(name = "设备名字", width = 15)
    @Schema(description = "设备名字")
    private java.lang.String deviceName;
	/**设备协议*/
	@Excel(name = "设备协议", width = 15)
    @Schema(description = "设备协议")
    private java.lang.String deviceProtocol;
	/**设备类型*/
	@Excel(name = "设备类型", width = 15)
    @Schema(description = "设备类型")
    private java.lang.String deviceType;
	/**ip地址*/
	@Excel(name = "ip地址", width = 15)
    @Schema(description = "ip地址")
    private java.lang.String localIp;
	/**安装点位*/
	@Excel(name = "安装点位", width = 15)
    @Schema(description = "安装点位")
    private java.lang.String location;
	/**最近通信时间*/
	@Excel(name = "最近通信时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "最近通信时间")
    private java.util.Date lastSeenTime;
	/**是否启用*/
	@Excel(name = "是否启用", width = 15)
    @Schema(description = "是否启用")
    private java.lang.String enabled;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @Schema(description = "备注")
    private java.lang.String remark;
	/**创建人*/
    @Schema(description = "创建人")
    private java.lang.String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建日期")
    private java.util.Date createTime;
	/**更新人*/
    @Schema(description = "更新人")
    private java.lang.String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新日期")
    private java.util.Date updateTime;
	/**租户id*/
	@Excel(name = "租户id", width = 15)
    @Schema(description = "租户id")
    private java.lang.String tenantId;
	/**是否删除*/
	@Excel(name = "是否删除", width = 15)
    @Schema(description = "是否删除")
    @TableLogic
    private java.lang.String delFlag;
	/**所属部门*/
    @Schema(description = "所属部门")
    private java.lang.String sysOrgCode;
}
