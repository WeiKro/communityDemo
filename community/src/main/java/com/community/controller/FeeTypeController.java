package com.community.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.Result;
import com.community.dto.FeeTypeDTO;
import com.community.entity.FeeType;
import com.community.service.IFeeTypeService;
import com.community.utils.BeanCopyUtil;
import com.community.vo.FeeTypeVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 费用类型管理控制器
 */
@RestController
@RequestMapping("/feeType")
public class FeeTypeController {

    @Autowired
    private IFeeTypeService feeTypeService;

    /**
     * 分页查询费用类型列表
     */
    @GetMapping("/list")
    public Result<Page<FeeTypeVO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name
    ) {
        Page<FeeType> pageParam = new Page<>(page, size);
        QueryWrapper<FeeType> queryWrapper = new QueryWrapper<>();
        
        if (name != null && !name.trim().isEmpty()) {
            queryWrapper.like("name", name);
        }
        
        queryWrapper.orderByDesc("id");
        Page<FeeType> feeTypePage = feeTypeService.page(pageParam, queryWrapper);
        
        // 转换为VO
        Page<FeeTypeVO> voPage = new Page<>();
        BeanUtils.copyProperties(feeTypePage, voPage, "records");
        
        List<FeeTypeVO> voList = feeTypePage.getRecords().stream()
            .map(feeType -> BeanCopyUtil.copy(feeType, FeeTypeVO.class))
            .collect(Collectors.toList());
        
        voPage.setRecords(voList);
        return Result.success(voPage);
    }

    /**
     * 查询所有费用类型（用于下拉选择）
     */
    @GetMapping("/all")
    public Result<List<FeeType>> all() {
        List<FeeType> list = feeTypeService.list();
        return Result.success(list);
    }

    /**
     * 新增费用类型
     */
    @PostMapping("/add")
    public Result<String> add(@RequestBody FeeTypeDTO feeTypeDTO) {
        // 参数校验
        if (feeTypeDTO.getName() == null || feeTypeDTO.getName().trim().isEmpty()) {
            return Result.error(400, "费用名称不能为空");
        }

        // 检查费用名称是否已存在
        QueryWrapper<FeeType> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("name", feeTypeDTO.getName());
        if (feeTypeService.count(queryWrapper) > 0) {
            return Result.error(400, "该费用类型已存在");
        }

        FeeType feeType = BeanCopyUtil.copy(feeTypeDTO, FeeType.class);
        boolean success = feeTypeService.save(feeType);
        return success ? Result.success("新增成功") : Result.error("新增失败");
    }

    /**
     * 修改费用类型
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody FeeTypeDTO feeTypeDTO) {
        // 参数校验
        if (feeTypeDTO.getId() == null) {
            return Result.error(400, "费用类型ID不能为空");
        }
        
        if (feeTypeDTO.getName() == null || feeTypeDTO.getName().trim().isEmpty()) {
            return Result.error(400, "费用名称不能为空");
        }

        // 检查费用名称是否已存在（排除自己）
        QueryWrapper<FeeType> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("name", feeTypeDTO.getName()).ne("id", feeTypeDTO.getId());
        if (feeTypeService.count(queryWrapper) > 0) {
            return Result.error(400, "该费用类型已存在");
        }

        FeeType feeType = BeanCopyUtil.copy(feeTypeDTO, FeeType.class);
        boolean success = feeTypeService.updateById(feeType);
        return success ? Result.success("修改成功") : Result.error("修改失败");
    }

    /**
     * 删除费用类型
     */
    @DeleteMapping("/delete/{id}")
    public Result<String> delete(@PathVariable Long id) {
        // TODO: 检查是否有关联账单
        boolean success = feeTypeService.removeById(id);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }

    /**
     * 批量删除费用类型
     */
    @DeleteMapping("/deleteBatch")
    public Result<String> deleteBatch(@RequestBody List<Long> ids) {
        // TODO: 检查是否有关联账单
        boolean success = feeTypeService.removeByIds(ids);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }

    /**
     * 根据ID查询费用类型
     */
    @GetMapping("/{id}")
    public Result<FeeTypeVO> getById(@PathVariable Long id) {
        FeeType feeType = feeTypeService.getById(id);
        if (feeType == null) {
            return Result.error("费用类型不存在");
        }
        
        FeeTypeVO vo = BeanCopyUtil.copy(feeType, FeeTypeVO.class);
        return Result.success(vo);
    }
}

