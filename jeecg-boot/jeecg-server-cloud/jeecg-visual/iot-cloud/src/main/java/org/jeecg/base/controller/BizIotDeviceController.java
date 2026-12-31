package org.jeecg.base.controller;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.query.QueryRuleEnum;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.base.entity.BizIotDevice;
import org.jeecg.base.service.IBizIotDeviceService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.springframework.security.access.prepost.PreAuthorize;

/**
 * @Description: 设备信息表
 * @Author: jeecg-boot
 * @Date: 2026-12-30
 * @Version: V1.0
 */
@Tag(name = "设备信息表")
@RestController
@RequestMapping("/base/bizIotDevice")
@Slf4j
public class BizIotDeviceController extends JeecgController<BizIotDevice, IBizIotDeviceService> {
    @Autowired
    private IBizIotDeviceService bizIotDeviceService;

    /**
     * 分页列表查询
     *
     * @param bizIotDevice
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "设备信息表-分页列表查询")
    @Operation(summary = "设备信息表-分页列表查询")
    @GetMapping(value = "/page")
    public Result<IPage<BizIotDevice>> queryPageList(BizIotDevice bizIotDevice,
                                                     @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                     @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                     HttpServletRequest req) {


        QueryWrapper<BizIotDevice> queryWrapper = buildQueryWrapper(bizIotDevice, req);
        Page<BizIotDevice> page = new Page<BizIotDevice>(pageNo, pageSize);
        IPage<BizIotDevice> pageList = bizIotDeviceService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    @Operation(summary = "设备信息表-列表查询")
    @GetMapping(value = "/list")
    public Result<List<BizIotDevice>> queryList(BizIotDevice bizIotDevice, HttpServletRequest req) {
        return Result.OK(bizIotDeviceService.list(buildQueryWrapper(bizIotDevice, req)));
    }

    private QueryWrapper<BizIotDevice> buildQueryWrapper(BizIotDevice bizIotDevice, HttpServletRequest req) {
        // 自定义查询规则
        Map<String, QueryRuleEnum> customeRuleMap = new HashMap<>();
        // 自定义多选的查询规则为：LIKE_WITH_OR
        customeRuleMap.put("enabled", QueryRuleEnum.LIKE_WITH_OR);
        return QueryGenerator.initQueryWrapper(bizIotDevice, req.getParameterMap(), customeRuleMap);
    }

    /**
     * 添加
     *
     * @param bizIotDevice
     * @return
     */
    @AutoLog(value = "设备信息表-添加")
    @Operation(summary = "设备信息表-添加")
    @PreAuthorize("@jps.requiresPermissions('base:biz_iot_device:add')")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody BizIotDevice bizIotDevice) {
        bizIotDeviceService.save(bizIotDevice);

        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param bizIotDevice
     * @return
     */
    @AutoLog(value = "设备信息表-编辑")
    @Operation(summary = "设备信息表-编辑")
    @PreAuthorize("@jps.requiresPermissions('base:biz_iot_device:edit')")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody BizIotDevice bizIotDevice) {
        bizIotDeviceService.updateById(bizIotDevice);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "设备信息表-通过id删除")
    @Operation(summary = "设备信息表-通过id删除")
    @PreAuthorize("@jps.requiresPermissions('base:biz_iot_device:delete')")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        bizIotDeviceService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "设备信息表-批量删除")
    @Operation(summary = "设备信息表-批量删除")
    @PreAuthorize("@jps.requiresPermissions('base:biz_iot_device:deleteBatch')")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.bizIotDeviceService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "设备信息表-通过id查询")
    @Operation(summary = "设备信息表-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<BizIotDevice> queryById(@RequestParam(name = "id", required = true) String id) {
        BizIotDevice bizIotDevice = bizIotDeviceService.getById(id);
        if (bizIotDevice == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(bizIotDevice);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param bizIotDevice
     */
    @PreAuthorize("@jps.requiresPermissions('base:biz_iot_device:exportXls')")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BizIotDevice bizIotDevice) {
        return super.exportXls(request, bizIotDevice, BizIotDevice.class, "设备信息表");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    @PreAuthorize("@jps.requiresPermissions('base:biz_iot_device:importExcel')")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, BizIotDevice.class);
    }

}
