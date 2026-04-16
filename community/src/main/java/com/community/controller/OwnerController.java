package com.community.controller;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.Result;
import com.community.dto.OwnerDTO;
import com.community.entity.House;
import com.community.entity.Owner;
import com.community.entity.User;
import com.community.service.IHouseService;
import com.community.service.IOwnerService;
import com.community.service.IUserService;
import com.community.utils.BeanCopyUtil;
import com.community.vo.OwnerVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 业主管理控制器
 */
@RestController
@RequestMapping("/owner")
public class OwnerController {

    @Autowired
    private IOwnerService ownerService;

    @Autowired
    private IHouseService houseService;

    @Autowired
    private IUserService userService;

    /**
     * 分页查询业主列表
     */
    @GetMapping("/list")
    public Result<Page<OwnerVO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String idCard,
            @RequestParam(required = false) Integer status
    ) {
        Page<Owner> pageParam = new Page<>(page, size);
        QueryWrapper<Owner> queryWrapper = new QueryWrapper<>();
        
        if (realName != null && !realName.trim().isEmpty()) {
            queryWrapper.like("real_name", realName);
        }
        
        if (phone != null && !phone.trim().isEmpty()) {
            queryWrapper.like("phone", phone);
        }
        
        if (idCard != null && !idCard.trim().isEmpty()) {
            queryWrapper.like("id_card", idCard);
        }
        
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        
        queryWrapper.orderByDesc("id");
        Page<Owner> ownerPage = ownerService.page(pageParam, queryWrapper);
        
        // 转换为VO并统计房屋数量
        Page<OwnerVO> voPage = new Page<>();
        BeanUtils.copyProperties(ownerPage, voPage, "records");
        
        List<OwnerVO> voList = ownerPage.getRecords().stream().map(owner -> {
            OwnerVO vo = BeanCopyUtil.copy(owner, OwnerVO.class);
            // 统计该业主下的房屋数量
            QueryWrapper<House> houseQueryWrapper = new QueryWrapper<>();
            houseQueryWrapper.eq("owner_id", owner.getId());
            long houseCount = houseService.count(houseQueryWrapper);
            vo.setHouseCount((int) houseCount);
            return vo;
        }).collect(Collectors.toList());
        
        voPage.setRecords(voList);
        return Result.success(voPage);
    }

    /**
     * 查询所有业主（用于下拉选择）
     */
    @GetMapping("/all")
    public Result<List<Owner>> all() {
        QueryWrapper<Owner> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);  // 只查询正常状态的业主
        queryWrapper.orderByDesc("id");
        List<Owner> list = ownerService.list(queryWrapper);
        return Result.success(list);
    }

    /**
     * 新增业主
     */
    @PostMapping("/add")
    public Result<String> add(@RequestBody OwnerDTO ownerDTO) {
        // 参数校验
        if (ownerDTO.getRealName() == null || ownerDTO.getRealName().trim().isEmpty()) {
            return Result.error(400, "姓名不能为空");
        }
        
        if (ownerDTO.getPhone() == null || ownerDTO.getPhone().trim().isEmpty()) {
            return Result.error(400, "手机号不能为空");
        }

        // 检查手机号是否已存在
        QueryWrapper<Owner> phoneQuery = new QueryWrapper<>();
        phoneQuery.eq("phone", ownerDTO.getPhone());
        if (ownerService.count(phoneQuery) > 0) {
            return Result.error(400, "该手机号已存在");
        }
        
        // 检查身份证号是否已存在（如果提供了）
        if (ownerDTO.getIdCard() != null && !ownerDTO.getIdCard().trim().isEmpty()) {
            QueryWrapper<Owner> idCardQuery = new QueryWrapper<>();
            idCardQuery.eq("id_card", ownerDTO.getIdCard());
            if (ownerService.count(idCardQuery) > 0) {
                return Result.error(400, "该身份证号已存在");
            }
        }

        Long userId;
        String resultMessage;
        
        // 判断是选择已有用户还是自动创建
        if (ownerDTO.getUserId() != null) {
            // 方式一：选择已有用户
            userId = ownerDTO.getUserId();
            
            // 验证用户是否存在
            User existUser = userService.getById(userId);
            if (existUser == null) {
                return Result.error(400, "选择的用户不存在");
            }
            
            // 检查该用户是否已绑定业主
            QueryWrapper<Owner> userIdQuery = new QueryWrapper<>();
            userIdQuery.eq("user_id", userId);
            if (ownerService.count(userIdQuery) > 0) {
                return Result.error(400, "该用户已绑定业主档案");
            }
            
            resultMessage = "新增成功";
        } else {
            // 方式二：自动创建用户账号
            
            // 检查手机号在用户表中是否已存在
            QueryWrapper<User> userPhoneQuery = new QueryWrapper<>();
            userPhoneQuery.eq("phone", ownerDTO.getPhone());
            if (userService.count(userPhoneQuery) > 0) {
                return Result.error(400, "该手机号已被使用");
            }
            
            User user = new User();
            // 使用手机号作为用户名
            user.setUsername(ownerDTO.getPhone());
            // 设置默认密码为手机号后6位
            String defaultPassword = ownerDTO.getPhone().substring(5);
            user.setPassword(DigestUtil.md5Hex(defaultPassword));
            user.setRole("owner");
            user.setRealName(ownerDTO.getRealName());
            user.setPhone(ownerDTO.getPhone());
            user.setStatus(1);
            
            boolean userSaved = userService.save(user);
            if (!userSaved) {
                return Result.error("创建用户账号失败");
            }
            
            userId = user.getId();
            resultMessage = "新增成功，默认密码为手机号后6位";
        }

        // 创建业主档案
        Owner owner = BeanCopyUtil.copy(ownerDTO, Owner.class);
        owner.setUserId(userId);
        
        // 设置默认状态为正常
        if (owner.getStatus() == null) {
            owner.setStatus(1);
        }
        
        boolean success = ownerService.save(owner);
        if (!success) {
            // 如果是自动创建的用户，业主创建失败时需要删除用户
            if (ownerDTO.getUserId() == null) {
                userService.removeById(userId);
            }
            return Result.error("新增失败");
        }
        
        return Result.success(resultMessage);
    }

    /**
     * 修改业主
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody OwnerDTO ownerDTO) {
        // 参数校验
        if (ownerDTO.getId() == null) {
            return Result.error(400, "业主ID不能为空");
        }
        
        if (ownerDTO.getRealName() == null || ownerDTO.getRealName().trim().isEmpty()) {
            return Result.error(400, "姓名不能为空");
        }
        
        if (ownerDTO.getPhone() == null || ownerDTO.getPhone().trim().isEmpty()) {
            return Result.error(400, "手机号不能为空");
        }

        // 检查手机号是否已存在（排除自己）
        QueryWrapper<Owner> phoneQuery = new QueryWrapper<>();
        phoneQuery.eq("phone", ownerDTO.getPhone()).ne("id", ownerDTO.getId());
        if (ownerService.count(phoneQuery) > 0) {
            return Result.error(400, "该手机号已被其他业主使用");
        }
        
        // 检查身份证号是否已存在（排除自己）
        if (ownerDTO.getIdCard() != null && !ownerDTO.getIdCard().trim().isEmpty()) {
            QueryWrapper<Owner> idCardQuery = new QueryWrapper<>();
            idCardQuery.eq("id_card", ownerDTO.getIdCard()).ne("id", ownerDTO.getId());
            if (ownerService.count(idCardQuery) > 0) {
                return Result.error(400, "该身份证号已被其他业主使用");
            }
        }

        // DTO转Entity
        Owner owner = BeanCopyUtil.copy(ownerDTO, Owner.class);
        boolean success = ownerService.updateById(owner);
        return success ? Result.success("修改成功") : Result.error("修改失败");
    }

    /**
     * 删除业主
     */
    @DeleteMapping("/delete/{id}")
    public Result<String> delete(@PathVariable Long id) {
        // 检查是否有关联房屋
        QueryWrapper<House> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("owner_id", id);
        long houseCount = houseService.count(queryWrapper);
        
        if (houseCount > 0) {
            return Result.error(400, "该业主名下还有 " + houseCount + " 套房屋，请先解除关联");
        }

        // 获取业主信息
        Owner owner = ownerService.getById(id);
        if (owner == null) {
            return Result.error("业主不存在");
        }

        // 删除业主
        boolean success = ownerService.removeById(id);
        if (!success) {
            return Result.error("删除失败");
        }

        // 删除关联的用户账号
        if (owner.getUserId() != null) {
            userService.removeById(owner.getUserId());
        }

        return Result.success("删除成功");
    }

    /**
     * 批量删除业主
     */
    @DeleteMapping("/deleteBatch")
    public Result<String> deleteBatch(@RequestBody List<Long> ids) {
        // 检查每个业主是否有关联房屋
        for (Long id : ids) {
            QueryWrapper<House> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("owner_id", id);
            long houseCount = houseService.count(queryWrapper);
            
            if (houseCount > 0) {
                Owner owner = ownerService.getById(id);
                String name = owner != null ? owner.getRealName() : "ID:" + id;
                return Result.error(400, "业主【" + name + "】名下还有房屋，请先解除关联");
            }
        }

        // 获取所有业主的用户ID
        List<Long> userIds = ids.stream()
            .map(id -> {
                Owner owner = ownerService.getById(id);
                return owner != null ? owner.getUserId() : null;
            })
            .filter(userId -> userId != null)
            .collect(Collectors.toList());

        // 删除业主
        boolean success = ownerService.removeByIds(ids);
        if (!success) {
            return Result.error("删除失败");
        }

        // 删除关联的用户账号
        if (!userIds.isEmpty()) {
            userService.removeByIds(userIds);
        }

        return Result.success("删除成功");
    }

    /**
     * 根据ID查询业主
     */
    @GetMapping("/{id}")
    public Result<OwnerVO> getById(@PathVariable Long id) {
        Owner owner = ownerService.getById(id);
        if (owner == null) {
            return Result.error("业主不存在");
        }
        
        OwnerVO vo = BeanCopyUtil.copy(owner, OwnerVO.class);
        
        // 统计房屋数量
        QueryWrapper<House> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("owner_id", id);
        long houseCount = houseService.count(queryWrapper);
        vo.setHouseCount((int) houseCount);
        
        return Result.success(vo);
    }
}

