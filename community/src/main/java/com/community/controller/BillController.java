package com.community.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.Result;
import com.community.dto.BillDTO;
import com.community.entity.Bill;
import com.community.entity.Building;
import com.community.entity.FeeType;
import com.community.entity.House;
import com.community.entity.Owner;
import com.community.service.IBillService;
import com.community.service.IBuildingService;
import com.community.service.IFeeTypeService;
import com.community.service.IHouseService;
import com.community.service.IOwnerService;
import com.community.utils.BeanCopyUtil;
import com.community.utils.JwtUtil;
import com.community.vo.BillVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 账单管理控制器
 */
@RestController
@RequestMapping("/bill")
public class BillController {

    @Autowired
    private IBillService billService;

    @Autowired
    private IHouseService houseService;

    @Autowired
    private IOwnerService ownerService;

    @Autowired
    private IFeeTypeService feeTypeService;

    @Autowired
    private IBuildingService buildingService;

    @Autowired
    private com.community.service.INotificationService notificationService;

    /**
     * 分页查询账单列表
     */
    @GetMapping("/list")
    public Result<Page<BillVO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long houseId,
            @RequestParam(required = false) Long ownerId,
            @RequestParam(required = false) Long feeTypeId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String billingPeriod
    ) {
        Page<Bill> pageParam = new Page<>(page, size);
        QueryWrapper<Bill> queryWrapper = new QueryWrapper<>();
        
        if (houseId != null) {
            queryWrapper.eq("house_id", houseId);
        }
        if (ownerId != null) {
            queryWrapper.eq("owner_id", ownerId);
        }
        if (feeTypeId != null) {
            queryWrapper.eq("fee_type_id", feeTypeId);
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        if (billingPeriod != null && !billingPeriod.trim().isEmpty()) {
            queryWrapper.like("billing_period", billingPeriod);
        }
        
        queryWrapper.orderByDesc("id");
        Page<Bill> billPage = billService.page(pageParam, queryWrapper);
        
        // 获取关联数据
        List<House> houseList = houseService.list();
        Map<Long, House> houseMap = houseList.stream()
            .collect(Collectors.toMap(House::getId, h -> h));
        
        List<Building> buildingList = buildingService.list();
        Map<Long, Building> buildingMap = buildingList.stream()
            .collect(Collectors.toMap(Building::getId, b -> b));
        
        List<Owner> ownerList = ownerService.list();
        Map<Long, String> ownerMap = ownerList.stream()
            .collect(Collectors.toMap(Owner::getId, Owner::getRealName));
        
        List<FeeType> feeTypeList = feeTypeService.list();
        Map<Long, String> feeTypeMap = feeTypeList.stream()
            .collect(Collectors.toMap(FeeType::getId, FeeType::getName));
        
        // 转换为VO
        Page<BillVO> voPage = new Page<>();
        BeanUtils.copyProperties(billPage, voPage, "records");
        
        List<BillVO> voList = billPage.getRecords().stream()
            .map(bill -> {
                BillVO vo = BeanCopyUtil.copy(bill, BillVO.class);
                
                // 设置业主姓名
                if (bill.getOwnerId() != null) {
                    vo.setOwnerName(ownerMap.get(bill.getOwnerId()));
                }
                
                // 设置费用类型名称
                if (bill.getFeeTypeId() != null) {
                    vo.setFeeTypeName(feeTypeMap.get(bill.getFeeTypeId()));
                }
                
                // 设置房屋地址
                if (bill.getHouseId() != null) {
                    House house = houseMap.get(bill.getHouseId());
                    if (house != null && house.getBuildingId() != null) {
                        Building building = buildingMap.get(house.getBuildingId());
                        if (building != null) {
                            vo.setHouseAddress(building.getName() + house.getUnit() + house.getFloor() + house.getRoomNumber());
                        }
                    }
                }
                
                return vo;
            })
            .collect(Collectors.toList());
        
        voPage.setRecords(voList);
        return Result.success(voPage);
    }

    /**
     * 新增账单
     */
    @PostMapping("/add")
    public Result<String> add(@RequestBody BillDTO billDTO) {
        try {
            // 参数校验
            if (billDTO.getHouseId() == null) {
                return Result.error(400, "房产ID不能为空");
            }
            if (billDTO.getFeeTypeId() == null) {
                return Result.error(400, "费用类型不能为空");
            }
            if (billDTO.getBillingPeriod() == null || billDTO.getBillingPeriod().trim().isEmpty()) {
                return Result.error(400, "账期不能为空");
            }
            
            // 验证账期格式
            String period = billDTO.getBillingPeriod().trim();
            if (!period.matches("^\\d{4}-\\d{2}$") && !period.matches("^\\d{6}$")) {
                return Result.error(400, "账期格式错误，应为：YYYY-MM（如：2025-10）");
            }

            // 验证房产是否存在
            House house = houseService.getById(billDTO.getHouseId());
            if (house == null) {
                return Result.error(400, "房产不存在");
            }

            // 从房屋信息中获取业主ID
            if (house.getOwnerId() == null) {
                return Result.error(400, "该房屋未分配业主，请先在房屋管理中分配业主");
            }

            // 验证业主是否存在
            Owner owner = ownerService.getById(house.getOwnerId());
            if (owner == null) {
                return Result.error(400, "业主不存在");
            }
            
            // 自动设置业主ID
            billDTO.setOwnerId(house.getOwnerId());

            FeeType feeType = feeTypeService.getById(billDTO.getFeeTypeId());
            if (feeType == null) {
                return Result.error(400, "费用类型不存在");
            }

            // 检查是否已存在相同房屋、相同费用类型、相同账期的账单
            QueryWrapper<Bill> checkWrapper = new QueryWrapper<>();
            checkWrapper.eq("house_id", billDTO.getHouseId())
                       .eq("fee_type_id", billDTO.getFeeTypeId())
                       .eq("billing_period", billDTO.getBillingPeriod().trim());
            
            if (billService.count(checkWrapper) > 0) {
                return Result.error(400, "该房屋在此账期(" + billDTO.getBillingPeriod() + ")已存在" + feeType.getName() + "账单");
            }

            // 自动计算金额
            BigDecimal amount;
            String unit;
            BigDecimal usage;

            if (feeType.getUnitPrice() != null && feeType.getUnitPrice().compareTo(BigDecimal.ZERO) > 0) {
                // 如果前端传入了用量，使用前端的用量
                if (billDTO.getUsage() != null && billDTO.getUsage().compareTo(BigDecimal.ZERO) > 0) {
                    usage = billDTO.getUsage();
                } else {
                    // 否则，对于物业费，使用房屋面积
                    if (house.getArea() != null && house.getArea().compareTo(BigDecimal.ZERO) > 0) {
                        usage = house.getArea();
                    } else {
                        return Result.error(400, "请输入用量或确保房屋面积已设置");
                    }
                }

                // 计算金额 = 单价 × 用量
                amount = feeType.getUnitPrice().multiply(usage).setScale(2, RoundingMode.HALF_UP);

                // 根据费用类型设置单位
                String feeTypeName = feeType.getName();
                if (feeTypeName.contains("物业") || feeTypeName.contains("公耗")) {
                    unit = "平方米";
                } else if (feeTypeName.contains("水")) {
                    unit = "吨";
                } else if (feeTypeName.contains("电")) {
                    unit = "度";
                } else {
                    unit = billDTO.getUnit() != null ? billDTO.getUnit() : "单位";
                }
            } else {
                // 如果没有单价，使用前端传入的金额
                if (billDTO.getAmount() == null || billDTO.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                    return Result.error(400, "金额不能为空");
                }
                amount = billDTO.getAmount();
                usage = billDTO.getUsage();
                unit = billDTO.getUnit();
            }

            Bill bill = BeanCopyUtil.copy(billDTO, Bill.class);
            bill.setAmount(amount);
            bill.setUsage(usage);
            bill.setUnit(unit);
            
            // 根据账期自动设置应缴日期为当月最后一天
            try {
                // 解析账期（格式如：2025-10 或 202510）
                YearMonth yearMonth;
                
                if (period.contains("-")) {
                    // 格式：2025-10
                    yearMonth = YearMonth.parse(period, DateTimeFormatter.ofPattern("yyyy-MM"));
                } else if (period.length() == 6) {
                    // 格式：202510
                    yearMonth = YearMonth.parse(period, DateTimeFormatter.ofPattern("yyyyMM"));
                } else {
                    // 默认使用当前月
                    yearMonth = YearMonth.now();
                }
                
                // 设置为当月最后一天
                bill.setDueDate(yearMonth.atEndOfMonth());
            } catch (Exception dateEx) {
                // 解析失败，使用当前月最后一天
                bill.setDueDate(YearMonth.now().atEndOfMonth());
            }
            
            // 设置默认状态为未缴
            if (bill.getStatus() == null) {
                bill.setStatus(0);
            }

            boolean success = billService.save(bill);
            
            // 新增成功后，根据选项决定是否发送通知给业主
            if (success && owner.getUserId() != null && Boolean.TRUE.equals(billDTO.getSendNotification())) {
                try {
                    String content = String.format("您有新的%s账单，账期：%s，金额：%.2f元，请及时缴费",
                            feeType.getName(), bill.getBillingPeriod(), amount);
                    notificationService.sendToUser(
                        owner.getUserId(),
                        "BILL",
                        "新账单待缴费",
                        content,
                        bill.getId()
                    );
                } catch (Exception e) {
                    e.printStackTrace();
                    // 通知失败不影响主流程
                }
            }
            
            return success ? Result.success("新增成功") : Result.error("新增失败");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(500, "新增账单失败：" + e.getMessage());
        }
    }

    /**
     * 修改账单
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody BillDTO billDTO) {
        // 参数校验
        if (billDTO.getId() == null) {
            return Result.error(400, "账单ID不能为空");
        }
        
        // 检查账单是否已支付
        Bill existingBill = billService.getById(billDTO.getId());
        if (existingBill == null) {
            return Result.error(400, "账单不存在");
        }
        if (existingBill.getStatus() != null && existingBill.getStatus() == 1) {
            return Result.error(400, "已支付的账单不能修改");
        }
        
        if (billDTO.getHouseId() == null) {
            return Result.error(400, "房产ID不能为空");
        }
        if (billDTO.getOwnerId() == null) {
            return Result.error(400, "业主ID不能为空");
        }
        if (billDTO.getFeeTypeId() == null) {
            return Result.error(400, "费用类型不能为空");
        }
        if (billDTO.getBillingPeriod() == null || billDTO.getBillingPeriod().trim().isEmpty()) {
            return Result.error(400, "账期不能为空");
        }
        
        // 验证账期格式
        String period = billDTO.getBillingPeriod().trim();
        if (!period.matches("^\\d{4}-\\d{2}$") && !period.matches("^\\d{6}$")) {
            return Result.error(400, "账期格式错误，应为：YYYY-MM（如：2025-10）");
        }

        // 验证并重新计算金额（如果有用量变化）
        FeeType feeType = feeTypeService.getById(billDTO.getFeeTypeId());
        
        if (feeType != null && feeType.getUnitPrice() != null && billDTO.getUsage() != null) {
            BigDecimal amount = feeType.getUnitPrice().multiply(billDTO.getUsage()).setScale(2, RoundingMode.HALF_UP);
            billDTO.setAmount(amount);
        }

        // 检查是否已存在相同房屋、相同费用类型、相同账期的账单（排除自己）
        QueryWrapper<Bill> checkWrapper = new QueryWrapper<>();
        checkWrapper.eq("house_id", billDTO.getHouseId())
                   .eq("fee_type_id", billDTO.getFeeTypeId())
                   .eq("billing_period", billDTO.getBillingPeriod().trim())
                   .ne("id", billDTO.getId());
        
        if (billService.count(checkWrapper) > 0) {
            String feeTypeName = feeType != null ? feeType.getName() : "该类型";
            return Result.error(400, "该房屋在此账期(" + billDTO.getBillingPeriod() + ")已存在" + feeTypeName + "账单");
        }

        Bill bill = BeanCopyUtil.copy(billDTO, Bill.class);
        
        // 根据账期自动更新应缴日期为当月最后一天
        try {
            YearMonth yearMonth;
            
            if (period.contains("-")) {
                yearMonth = YearMonth.parse(period, DateTimeFormatter.ofPattern("yyyy-MM"));
            } else if (period.length() == 6) {
                yearMonth = YearMonth.parse(period, DateTimeFormatter.ofPattern("yyyyMM"));
            } else {
                yearMonth = YearMonth.now();
            }
            
            bill.setDueDate(yearMonth.atEndOfMonth());
        } catch (Exception e) {
            bill.setDueDate(YearMonth.now().atEndOfMonth());
        }
        
        boolean success = billService.updateById(bill);
        return success ? Result.success("修改成功") : Result.error("修改失败");
    }

    /**
     * 标记已缴费
     */
    @PutMapping("/pay/{id}")
    public Result<String> pay(@PathVariable Long id, @RequestBody Map<String, String> params) {
        Bill bill = billService.getById(id);
        if (bill == null) {
            return Result.error(400, "账单不存在");
        }

        if (bill.getStatus() != null && bill.getStatus() == 1) {
            return Result.error(400, "账单已缴费");
        }

        UpdateWrapper<Bill> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id)
                     .set("status", 1)
                     .set("pay_time", LocalDateTime.now())
                     .set("pay_method", params.get("payMethod"));

        boolean success = billService.update(updateWrapper);
        return success ? Result.success("缴费成功") : Result.error("缴费失败");
    }

    /**
     * 删除账单
     */
    @DeleteMapping("/delete/{id}")
    public Result<String> delete(@PathVariable Long id) {
        // 检查账单是否已支付
        Bill existingBill = billService.getById(id);
        if (existingBill == null) {
            return Result.error(400, "账单不存在");
        }
        if (existingBill.getStatus() != null && existingBill.getStatus() == 1) {
            return Result.error(400, "已支付的账单不能删除");
        }
        
        boolean success = billService.removeById(id);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }

    /**
     * 批量删除账单
     */
    @DeleteMapping("/deleteBatch")
    public Result<String> deleteBatch(@RequestBody List<Long> ids) {
        // 检查是否有已支付的账单
        List<Bill> bills = billService.listByIds(ids);
        for (Bill bill : bills) {
            if (bill.getStatus() != null && bill.getStatus() == 1) {
                return Result.error(400, "选中的账单中包含已支付的账单，不能删除");
            }
        }
        
        boolean success = billService.removeByIds(ids);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }

    /**
     * 根据ID查询账单
     */
    @GetMapping("/{id}")
    public Result<BillVO> getById(@PathVariable Long id) {
        Bill bill = billService.getById(id);
        if (bill == null) {
            return Result.error("账单不存在");
        }
        
        BillVO vo = BeanCopyUtil.copy(bill, BillVO.class);
        
        // 设置业主姓名
        if (bill.getOwnerId() != null) {
            Owner owner = ownerService.getById(bill.getOwnerId());
            if (owner != null) {
                vo.setOwnerName(owner.getRealName());
            }
        }
        
        // 设置费用类型名称
        if (bill.getFeeTypeId() != null) {
            FeeType feeType = feeTypeService.getById(bill.getFeeTypeId());
            if (feeType != null) {
                vo.setFeeTypeName(feeType.getName());
            }
        }
        
        // 设置房屋地址
        if (bill.getHouseId() != null) {
            House house = houseService.getById(bill.getHouseId());
            if (house != null && house.getBuildingId() != null) {
                Building building = buildingService.getById(house.getBuildingId());
                if (building != null) {
                    vo.setHouseAddress(building.getName() + house.getUnit() + house.getFloor() + house.getRoomNumber());
                }
            }
        }
        
        return Result.success(vo);
    }

    /**
     * 获取缴费统计
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats(
            @RequestParam(required = false) String billingPeriod
    ) {
        QueryWrapper<Bill> queryWrapper = new QueryWrapper<>();
        
        if (billingPeriod != null && !billingPeriod.trim().isEmpty()) {
            queryWrapper.like("billing_period", billingPeriod);
        }
        
        List<Bill> billList = billService.list(queryWrapper);
        
        // 统计数据
        long totalCount = billList.size();
        long paidCount = billList.stream().filter(b -> b.getStatus() == 1).count();
        long unpaidCount = totalCount - paidCount;
        
        // 计算金额
        double totalAmount = billList.stream()
            .mapToDouble(b -> b.getAmount().doubleValue())
            .sum();
        double paidAmount = billList.stream()
            .filter(b -> b.getStatus() == 1)
            .mapToDouble(b -> b.getAmount().doubleValue())
            .sum();
        double unpaidAmount = totalAmount - paidAmount;
        
        Map<String, Object> result = new HashMap<>();
        result.put("totalCount", totalCount);
        result.put("paidCount", paidCount);
        result.put("unpaidCount", unpaidCount);
        result.put("totalAmount", totalAmount);
        result.put("paidAmount", paidAmount);
        result.put("unpaidAmount", unpaidAmount);
        
        return Result.success(result);
    }

    /**
     * 业主端-查看我的账单
     */
    @GetMapping("/myBills")
    public Result<Page<BillVO>> getMyBills(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer payStatus,
            @RequestParam(required = false) Long feeTypeId,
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
            
            // 根据ownerId查询房产
            QueryWrapper<House> houseWrapper = new QueryWrapper<>();
            houseWrapper.eq("owner_id", owner.getId());
            List<House> houses = houseService.list(houseWrapper);
            
            if (houses.isEmpty()) {
                return Result.success(new Page<>(page, size));
            }
            
            Page<Bill> billPage = new Page<>(page, size);
            QueryWrapper<Bill> queryWrapper = new QueryWrapper<>();
            
            List<Long> houseIds = houses.stream().map(House::getId).collect(Collectors.toList());
            queryWrapper.in("house_id", houseIds);
            
            if (payStatus != null) {
                queryWrapper.eq("status", payStatus);
            }
            if (feeTypeId != null) {
                queryWrapper.eq("fee_type_id", feeTypeId);
            }
            
            queryWrapper.orderByDesc("create_time");
            Page<Bill> resultPage = billService.page(billPage, queryWrapper);
            
            // 转换为VO
            Page<BillVO> voPage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
            List<BillVO> voList = resultPage.getRecords().stream().map(bill -> {
                BillVO vo = new BillVO();
                BeanUtils.copyProperties(bill, vo);
                
                // 设置房屋信息
                House house = houseService.getById(bill.getHouseId());
                if (house != null) {
                    Building building = buildingService.getById(house.getBuildingId());
                    String address = "";
                    if (building != null) {
                        address = building.getName() + " ";
                    }
                    address += house.getUnit() + " " + house.getFloor() + " " + house.getRoomNumber();
                    vo.setHouseAddress(address);
                }
                
                // 设置费用类型名称
                FeeType feeType = feeTypeService.getById(bill.getFeeTypeId());
                if (feeType != null) {
                    vo.setFeeTypeName(feeType.getName());
                }
                
                // 设置业主信息
                Owner ownerInfo = ownerService.getById(bill.getOwnerId());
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

