package com.library.notice.controller;

import com.library.common.PageResult;
import com.library.common.Result;
import com.library.common.constant.SystemConstants;
import com.library.notice.entity.Notice;
import com.library.notice.service.NoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;

    @GetMapping("/notices")
    public Result<PageResult<Notice>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(noticeService.listNotices(pageNum, pageSize));
    }

    @GetMapping("/notices/{id}")
    public Result<Notice> getById(@PathVariable Long id) {
        return Result.success(noticeService.getNoticeById(id));
    }

    @PostMapping("/notices")
    public Result<?> add(@RequestBody Notice notice, HttpServletRequest request) {
        String userIdStr = request.getHeader(SystemConstants.HEADER_USER_ID);
        String username = request.getHeader(SystemConstants.HEADER_USERNAME);
        notice.setPublisherId(Long.valueOf(userIdStr));
        notice.setPublisherName(username);
        noticeService.addNotice(notice);
        return Result.success("发布成功");
    }

    @PutMapping("/notices/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody Notice notice) {
        notice.setId(id);
        noticeService.updateNotice(notice);
        return Result.success("修改成功");
    }

    @DeleteMapping("/notices/{id}")
    public Result<?> delete(@PathVariable Long id) {
        noticeService.deleteNotice(id);
        return Result.success("删除成功");
    }
}
