package com.community.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.Result;
import com.community.dto.HouseDTO;
import com.community.entity.Building;
import com.community.entity.House;
import com.community.entity.Owner;
import com.community.service.IBuildingService;
import com.community.service.IHouseService;
import com.community.service.IOwnerService;
import com.community.utils.BeanCopyUtil;
import com.community.utils.JwtUtil;
import com.community.vo.HouseVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 房屋管理控制器
 */
@RestController
@RequestMapping("/house")
public class HouseController {

    @Autowired
    private IHouseService houseService;

    @Autowired
    private IBuildingService buildingService;

    @Autowired
    private IOwnerService ownerService;

    /**
     * 分页查询房屋列表
     */
    @GetMapping("/list")
    public Result<Page<HouseVO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String roomNumber,
            @RequestParam(required = false) Long buildingId
    ) {
        Page<House> pageParam = new Page<>(page, size);
        QueryWrapper<House> queryWrapper = new QueryWrapper<>();
        
        if (roomNumber != null && !roomNumber.trim().isEmpty()) {
            queryWrapper.like("room_number", roomNumber);
        }
        
        if (buildingId != null) {
            queryWrapper.eq("building_id", buildingId);
        }
        
        queryWrapper.orderByDesc("id");
        Page<House> housePage = houseService.page(pageParam, queryWrapper);
        
        // 查询所有楼栋信息（用于关联）
        List<Building> buildings = buildingService.list();
        Map<Long, String> buildingMap = buildings.stream()
                .collect(Collectors.toMap(Building::getId, Building::getName));
        
        // 查询所有业主信息（用于关联）
        List<Owner> owners = ownerService.list();
        Map<Long, String> ownerMap = owners.stream()
                .collect(Collectors.toMap(Owner::getId, Owner::getRealName));
        
        // 转换为VO
        Page<HouseVO> voPage = new Page<>();
        BeanUtils.copyProperties(housePage, voPage, "records");
        
        List<HouseVO> voList = housePage.getRecords().stream().map(house -> {
            HouseVO vo = BeanCopyUtil.copy(house, HouseVO.class);
            // 设置楼栋名称
            vo.setBuildingName(buildingMap.get(house.getBuildingId()));
            // 设置业主姓名
            if (house.getOwnerId() != null) {
                vo.setOwnerName(ownerMap.get(house.getOwnerId()));
            }
            return vo;
        }).collect(Collectors.toList());
        
        voPage.setRecords(voList);
        return Result.success(voPage);
    }

    /**
     * 新增房屋
     */
    @PostMapping("/add")
    public Result<String> add(@RequestBody HouseDTO houseDTO) {
        // DTO转Entity
        House house = BeanCopyUtil.copy(houseDTO, House.class);
        // 参数校验
        if (house.getBuildingId() == null) {
            return Result.error(400, "所属楼栋不能为空");
        }
        if (house.getUnit() == null || house.getUnit().trim().isEmpty()) {
            return Result.error(400, "单元号不能为空");
        }
        if (house.getFloor() == null || house.getFloor().trim().isEmpty()) {
            return Result.error(400, "楼层不能为空");
        }
        if (house.getRoomNumber() == null || house.getRoomNumber().trim().isEmpty()) {
            return Result.error(400, "房号不能为空");
        }

        // 查询楼栋信息，验证楼层和单元是否合法
        Building building = buildingService.getById(house.getBuildingId());
        if (building == null) {
            return Result.error(400, "所属楼栋不存在");
        }

        // 验证单元号（如果楼栋设置了总单元数）
        if (building.getTotalUnits() != null && building.getTotalUnits() > 0) {
            try {
                // 提取单元号中的数字部分
                String unitStr = house.getUnit().replaceAll("[^0-9]", "");
                if (!unitStr.isEmpty()) {
                    int unitNum = Integer.parseInt(unitStr);
                    if (unitNum > building.getTotalUnits()) {
                        return Result.error(400, "单元号超出范围，该楼栋只有 " + building.getTotalUnits() + " 个单元");
                    }
                }
            } catch (NumberFormatException e) {
                // 如果无法解析数字，跳过验证
            }
        }

        // 验证楼层（如果楼栋设置了总楼层数）
        if (building.getTotalFloors() != null && building.getTotalFloors() > 0) {
            try {
                // 提取楼层中的数字部分
                String floorStr = house.getFloor().replaceAll("[^0-9]", "");
                if (!floorStr.isEmpty()) {
                    int floorNum = Integer.parseInt(floorStr);
                    if (floorNum > building.getTotalFloors()) {
                        return Result.error(400, "楼层超出范围，该楼栋只有 " + building.getTotalFloors() + " 层");
                    }
                }
            } catch (NumberFormatException e) {
                // 如果无法解析数字，跳过验证
            }
        }

        // 检查同一楼栋内，单元号+楼层+房号的组合是否唯一
        QueryWrapper<House> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("building_id", house.getBuildingId())
                    .eq("unit", house.getUnit())
                    .eq("floor", house.getFloor())
                    .eq("room_number", house.getRoomNumber());
        
        if (houseService.count(queryWrapper) > 0) {
            return Result.error(400, "该房屋已存在");
        }

        // 设置默认状态为正常
        if (house.getStatus() == null) {
            house.setStatus(1);
        }

        boolean success = houseService.save(house);
        return success ? Result.success("新增成功") : Result.error("新增失败");
    }

    /**
     * 修改房屋
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody HouseDTO houseDTO) {
        // DTO转Entity
        House house = BeanCopyUtil.copy(houseDTO, House.class);
        
        // 参数校验
        if (house.getId() == null) {
            return Result.error(400, "房屋ID不能为空");
        }
        if (house.getBuildingId() == null) {
            return Result.error(400, "所属楼栋不能为空");
        }
        if (house.getUnit() == null || house.getUnit().trim().isEmpty()) {
            return Result.error(400, "单元号不能为空");
        }
        if (house.getFloor() == null || house.getFloor().trim().isEmpty()) {
            return Result.error(400, "楼层不能为空");
        }
        if (house.getRoomNumber() == null || house.getRoomNumber().trim().isEmpty()) {
            return Result.error(400, "房号不能为空");
        }

        // 查询楼栋信息进行业务校验
        Building building = buildingService.getById(house.getBuildingId());
        if (building == null) {
            return Result.error(400, "所属楼栋不存在");
        }

        // 验证楼层和单元范围
        try {
            int floor = Integer.parseInt(house.getFloor().replace("层", ""));
            if (floor > building.getTotalFloors()) {
                return Result.error(400, "楼层不能超过该楼栋的总楼层数(" + building.getTotalFloors() + "层)");
            }
            
            int unit = Integer.parseInt(house.getUnit().replace("单元", ""));
            if (unit > building.getTotalUnits()) {
                return Result.error(400, "单元号不能超过该楼栋的总单元数(" + building.getTotalUnits() + "个单元)");
            }
        } catch (NumberFormatException e) {
            return Result.error(400, "楼层或单元号格式不正确");
        }

        // 检查房屋唯一性（排除自己）
        QueryWrapper<House> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("building_id", house.getBuildingId())
                    .eq("unit", house.getUnit())
                    .eq("floor", house.getFloor())
                    .eq("room_number", house.getRoomNumber())
                    .ne("id", house.getId());
        
        if (houseService.count(queryWrapper) > 0) {
            return Result.error(400, "该房屋已存在");
        }

        // 使用 UpdateWrapper 来支持将 owner_id 更新为 null
        UpdateWrapper<House> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", house.getId())
                     .set("building_id", house.getBuildingId())
                     .set("unit", house.getUnit())
                     .set("floor", house.getFloor())
                     .set("room_number", house.getRoomNumber())
                     .set("house_type", house.getHouseType())
                     .set("area", house.getArea())
                     .set("owner_id", house.getOwnerId())  // 显式设置owner_id，允许为null
                     .set("status", house.getStatus());

        boolean success = houseService.update(updateWrapper);
        return success ? Result.success("修改成功") : Result.error("修改失败");
    }

    /**
     * 删除房屋
     */
    @DeleteMapping("/delete/{id}")
    public Result<String> delete(@PathVariable Long id) {
        boolean success = houseService.removeById(id);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }

    /**
     * 批量删除房屋
     */
    @DeleteMapping("/deleteBatch")
    public Result<String> deleteBatch(@RequestBody List<Long> ids) {
        boolean success = houseService.removeByIds(ids);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }

    /**
     * 根据ID查询房屋
     */
    @GetMapping("/{id}")
    public Result<HouseVO> getById(@PathVariable Long id) {
        House house = houseService.getById(id);
        if (house == null) {
            return Result.error("房屋不存在");
        }
        
        HouseVO vo = BeanCopyUtil.copy(house, HouseVO.class);
        
        // 设置楼栋名称
        Building building = buildingService.getById(house.getBuildingId());
        if (building != null) {
            vo.setBuildingName(building.getName());
        }
        
        // TODO: 如果需要业主姓名，可以在这里关联查询
        
        return Result.success(vo);
    }

    /**
     * 业主端-查看我的房产
     */
    @GetMapping("/myHouses")
    public Result<Page<HouseVO>> getMyHouses(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        try {
            // 检查token是否存在
            if (token == null || token.trim().isEmpty()) {
                return Result.error(401, "用户未登录，请先登录");
            }
            
            // 从token中获取用户ID
            String actualToken = token.replace("Bearer ", "");
            Long userId = JwtUtil.getUserId(actualToken);
            
            if (userId == null) {
                return Result.error(401, "用户未登录或token无效");
            }
            
            // 先根据userId查询Owner
            QueryWrapper<Owner> ownerWrapper = new QueryWrapper<>();
            ownerWrapper.eq("user_id", userId);
            Owner owner = ownerService.getOne(ownerWrapper);
            
            if (owner == null) {
                return Result.success(new Page<>(page, size));
            }
            
            Page<House> pageParam = new Page<>(page, size);
            QueryWrapper<House> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("owner_id", owner.getId());
            queryWrapper.orderByDesc("id");
            
            Page<House> housePage = houseService.page(pageParam, queryWrapper);
            
            // 转换为VO
            Page<HouseVO> voPage = new Page<>();
            BeanUtils.copyProperties(housePage, voPage, "records");
            
            List<HouseVO> voList = housePage.getRecords().stream().map(house -> {
                HouseVO vo = BeanCopyUtil.copy(house, HouseVO.class);
                
                // 设置楼栋名称
                Building building = buildingService.getById(house.getBuildingId());
                if (building != null) {
                    vo.setBuildingName(building.getName());
                }
                
                // 设置业主信息
                Owner ownerInfo = ownerService.getById(house.getOwnerId());
                if (ownerInfo != null) {
                    vo.setOwnerName(ownerInfo.getRealName());
                }
                
                return vo;
            }).collect(Collectors.toList());
            
            voPage.setRecords(voList);
            return Result.success(voPage);
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            return Result.error(401, "登录已过期，请重新登录");
        } catch (io.jsonwebtoken.JwtException e) {
            return Result.error(401, "Token无效：" + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(500, "查询失败：" + e.getMessage());
        }
    }
}

