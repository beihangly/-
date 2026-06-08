package com.library.notice.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.common.PageResult;
import com.library.common.exception.BusinessException;
import com.library.notice.entity.Notice;
import com.library.notice.mapper.NoticeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class NoticeService {

    private final NoticeMapper noticeMapper;

    public PageResult<Notice> listNotices(Integer pageNum, Integer pageSize) {
        Page<Notice> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Notice::getCreateTime);
        Page<Notice> result = noticeMapper.selectPage(page, wrapper);
        return PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords());
    }

    public Notice getNoticeById(Long id) {
        Notice notice = noticeMapper.selectById(id);
        if (notice == null) throw new BusinessException("公告不存在");
        return notice;
    }

    public void addNotice(Notice notice) {
        notice.setCreateTime(LocalDateTime.now());
        noticeMapper.insert(notice);
    }

    public void updateNotice(Notice notice) {
        if (noticeMapper.selectById(notice.getId()) == null) throw new BusinessException("公告不存在");
        noticeMapper.updateById(notice);
    }

    public void deleteNotice(Long id) {
        if (noticeMapper.selectById(id) == null) throw new BusinessException("公告不存在");
        noticeMapper.deleteById(id);
    }
}
