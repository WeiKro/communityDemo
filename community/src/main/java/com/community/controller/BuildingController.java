package com.community.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.Result;
import com.community.dto.BuildingDTO;
import com.community.entity.Building;
import com.community.entity.House;
import com.community.service.IBuildingService;
import com.community.service.IHouseService;
import com.community.utils.BeanCopyUtil;
import com.community.vo.BuildingVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 楼栋管理控制器
 */
@RestController
@RequestMapping("/building")
public class BuildingController {

    @Autowired
    private IBuildingService buildingService;

    @Autowired
    private IHouseService houseService;

    /**
     * 分页查询楼栋列表
     */
    @GetMapping("/list")
    public Result<Page<BuildingVO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name
    ) {
        Page<Building> pageParam = new Page<>(page, size);
        QueryWrapper<Building> queryWrapper = new QueryWrapper<>();
        
        if (name != null && !name.trim().isEmpty()) {
            queryWrapper.like("name", name);
        }
        
        queryWrapper.orderByDesc("id");
        Page<Building> buildingPage = buildingService.page(pageParam, queryWrapper);
        
        // 转换为VO并统计房屋数量
        Page<BuildingVO> voPage = new Page<>();
        BeanUtils.copyProperties(buildingPage, voPage, "records");
        
        List<BuildingVO> voList = buildingPage.getRecords().stream().map(building -> {
            BuildingVO vo = BeanCopyUtil.copy(building, BuildingVO.class);
            // 统计该楼栋下的房屋数量
            QueryWrapper<House> houseQueryWrapper = new QueryWrapper<>();
            houseQueryWrapper.eq("building_id", building.getId());
            long houseCount = houseService.count(houseQueryWrapper);
            vo.setHouseCount((int) houseCount);
            return vo;
        }).collect(Collectors.toList());
        
        voPage.setRecords(voList);
        return Result.success(voPage);
    }

    /**
     * 查询所有楼栋（用于下拉选择）
     */
    @GetMapping("/all")
    public Result<List<Building>> all() {
        List<Building> list = buildingService.list();
        return Result.success(list);
    }

    /**
     * 新增楼栋
     */
    @PostMapping("/add")
    public Result<String> add(@RequestBody BuildingDTO buildingDTO) {
        // 参数校验
        if (buildingDTO.getName() == null || buildingDTO.getName().trim().isEmpty()) {
            return Result.error(400, "楼栋名称不能为空");
        }

        // 检查楼栋名称是否已存在
        QueryWrapper<Building> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("name", buildingDTO.getName());
        
        if (buildingService.count(queryWrapper) > 0) {
            return Result.error(400, "该楼栋名称已存在");
        }

        // DTO转Entity
        Building building = BeanCopyUtil.copy(buildingDTO, Building.class);
        boolean success = buildingService.save(building);
        return success ? Result.success("新增成功") : Result.error("新增失败");
    }

    /**
     * 删除楼栋
     */
    @DeleteMapping("/delete/{id}")
    public Result<String> delete(@PathVariable Long id) {
        // 检查该楼栋下是否有房屋
        QueryWrapper<House> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("building_id", id);
        long count = houseService.count(queryWrapper);
        
        if (count > 0) {
            return Result.error(400, "该楼栋下还有 " + count + " 套房屋，无法删除");
        }

        boolean success = buildingService.removeById(id);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }

    /**
     * 根据ID查询楼栋
     */
    @GetMapping("/{id}")
    public Result<BuildingVO> getById(@PathVariable Long id) {
        Building building = buildingService.getById(id);
        if (building == null) {
            return Result.error("楼栋不存在");
        }
        
        BuildingVO vo = BeanCopyUtil.copy(building, BuildingVO.class);
        // 统计房屋数量
        QueryWrapper<House> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("building_id", id);
        long houseCount = houseService.count(queryWrapper);
        vo.setHouseCount((int) houseCount);
        
        return Result.success(vo);
    }

}

