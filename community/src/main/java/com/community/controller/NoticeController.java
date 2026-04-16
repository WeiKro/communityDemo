package com.community.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.Result;
import com.community.dto.NoticeDTO;
import com.community.entity.Notice;
import com.community.entity.User;
import com.community.service.INoticeService;
import com.community.service.IUserService;
import com.community.utils.BeanCopyUtil;
import com.community.utils.JwtUtil;
import com.community.vo.NoticeVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 公告管理控制器
 */
@RestController
@RequestMapping("/notice")
public class NoticeController {

    @Autowired
    private INoticeService noticeService;

    @Autowired
    private IUserService userService;

    @Autowired
    private com.community.service.INotificationService notificationService;

    @Autowired
    private com.community.service.IOwnerService ownerService;

    /**
     * 分页查询公告列表（业主端和管理员端通用）
     */
    @GetMapping("/list")
    public Result<Page<NoticeVO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String title
    ) {
        Page<Notice> pageParam = new Page<>(page, size);
        QueryWrapper<Notice> queryWrapper = new QueryWrapper<>();
        
        if (title != null && !title.trim().isEmpty()) {
            queryWrapper.like("title", title);
        }
        
        // 按是否置顶和发布时间排序
        queryWrapper.orderByDesc("is_top").orderByDesc("publish_time");
        
        Page<Notice> noticePage = noticeService.page(pageParam, queryWrapper);
        
        // 转换为VO
        Page<NoticeVO> voPage = new Page<>();
        BeanUtils.copyProperties(noticePage, voPage, "records");
        
        List<NoticeVO> voList = noticePage.getRecords().stream().map(notice -> {
            NoticeVO vo = BeanCopyUtil.copy(notice, NoticeVO.class);
            
            // 设置发布人信息
            User publisher = userService.getById(notice.getPublisherId());
            if (publisher != null) {
                vo.setPublisherName(publisher.getRealName() != null ? publisher.getRealName() : publisher.getUsername());
            }
            
            return vo;
        }).collect(Collectors.toList());
        
        voPage.setRecords(voList);
        return Result.success(voPage);
    }

    /**
     * 管理员端-新增公告
     */
    @PostMapping("/add")
    public Result<String> add(
            @RequestBody NoticeDTO noticeDTO,
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        try {
            // 检查token是否存在
            if (token == null || token.trim().isEmpty()) {
                return Result.error(401, "用户未登录，请先登录");
            }
            
            // 从token中获取用户ID
            String actualToken = token.replace("Bearer ", "").trim();
            
            // 验证token格式
            if (actualToken.isEmpty() || !actualToken.contains(".")) {
                return Result.error(401, "Token格式错误，请重新登录");
            }
            
            Long userId = JwtUtil.getUserId(actualToken);
            
            if (userId == null) {
                return Result.error(401, "用户未登录或token无效");
            }
            
            // 参数校验
            if (noticeDTO.getTitle() == null || noticeDTO.getTitle().trim().isEmpty()) {
                return Result.error(400, "公告标题不能为空");
            }
            if (noticeDTO.getContent() == null || noticeDTO.getContent().trim().isEmpty()) {
                return Result.error(400, "公告内容不能为空");
            }
            
            Notice notice = BeanCopyUtil.copy(noticeDTO, Notice.class);
            notice.setPublisherId(userId);
            notice.setPublishTime(LocalDateTime.now());
            
            // 默认不置顶
            if (notice.getIsTop() == null) {
                notice.setIsTop(0);
            }
            
            boolean success = noticeService.save(notice);
            
            // 发布成功后，根据选项决定是否发送通知给所有业主
            if (success && Boolean.TRUE.equals(noticeDTO.getSendNotification())) {
                try {
                    // 获取所有业主
                    java.util.List<com.community.entity.Owner> owners = ownerService.list();
                    
                    // 向每个业主发送通知
                    for (com.community.entity.Owner owner : owners) {
                        if (owner.getUserId() != null) {
                            try {
                                notificationService.sendToUser(
                                    owner.getUserId(),
                                    "NOTICE",
                                    "新公告发布",
                                    "《" + notice.getTitle() + "》",
                                    notice.getId()
                                );
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    // 通知失败不影响主流程
                }
            }
            
            return success ? Result.success("发布成功") : Result.error("发布失败");
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            return Result.error(401, "登录已过期，请重新登录");
        } catch (io.jsonwebtoken.JwtException e) {
            return Result.error(401, "Token无效：" + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("发布失败：" + e.getMessage());
        }
    }

    /**
     * 管理员端-修改公告
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody NoticeDTO noticeDTO) {
        if (noticeDTO.getId() == null) {
            return Result.error(400, "公告ID不能为空");
        }
        
        if (noticeDTO.getTitle() == null || noticeDTO.getTitle().trim().isEmpty()) {
            return Result.error(400, "公告标题不能为空");
        }
        
        if (noticeDTO.getContent() == null || noticeDTO.getContent().trim().isEmpty()) {
            return Result.error(400, "公告内容不能为空");
        }
        
        Notice notice = BeanCopyUtil.copy(noticeDTO, Notice.class);
        boolean success = noticeService.updateById(notice);
        
        return success ? Result.success("修改成功") : Result.error("修改失败");
    }

    /**
     * 管理员端-删除公告
     */
    @DeleteMapping("/delete/{id}")
    public Result<String> delete(@PathVariable Long id) {
        Notice notice = noticeService.getById(id);
        if (notice == null) {
            return Result.error("公告不存在");
        }
        
        boolean success = noticeService.removeById(id);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }

    /**
     * 管理员端-批量删除公告
     */
    @DeleteMapping("/deleteBatch")
    public Result<String> deleteBatch(@RequestBody List<Long> ids) {
        boolean success = noticeService.removeByIds(ids);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }

    /**
     * 管理员端-置顶/取消置顶公告
     */
    @PutMapping("/top/{id}")
    public Result<String> toggleTop(@PathVariable Long id, @RequestBody(required = false) Integer isTop) {
        Notice notice = noticeService.getById(id);
        if (notice == null) {
            return Result.error("公告不存在");
        }
        
        // 如果传入了isTop参数，使用传入的值；否则切换状态
        if (isTop != null) {
            notice.setIsTop(isTop);
        } else {
            notice.setIsTop(notice.getIsTop() == 1 ? 0 : 1);
        }
        
        boolean success = noticeService.updateById(notice);
        return success ? Result.success(notice.getIsTop() == 1 ? "置顶成功" : "取消置顶成功") : Result.error("操作失败");
    }

    /**
     * 根据ID查询公告详情
     */
    @GetMapping("/{id}")
    public Result<NoticeVO> getById(@PathVariable Long id) {
        Notice notice = noticeService.getById(id);
        if (notice == null) {
            return Result.error("公告不存在");
        }
        
        NoticeVO vo = BeanCopyUtil.copy(notice, NoticeVO.class);
        
        // 设置发布人信息
        User publisher = userService.getById(notice.getPublisherId());
        if (publisher != null) {
            vo.setPublisherName(publisher.getRealName() != null ? publisher.getRealName() : publisher.getUsername());
        }
        
        return Result.success(vo);
    }
}

