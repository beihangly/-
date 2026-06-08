package com.library.borrow.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.borrow.entity.BorrowRecord;
import com.library.borrow.feign.BookFeignClient;
import com.library.borrow.mapper.BorrowRecordMapper;
import com.library.common.PageResult;
import com.library.common.constant.SystemConstants;
import com.library.common.exception.BusinessException;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BorrowService {

    private final BorrowRecordMapper borrowRecordMapper;
    private final BookFeignClient bookFeignClient;

    /**
     * 借书（分布式事务）
     */
    @GlobalTransactional(name = "borrow_book", rollbackFor = Exception.class)
    public void borrowBook(Long userId, Long bookId) {
        // 1. 检查用户借阅数量
        int activeCount = borrowRecordMapper.countActiveBorrows(userId);
        if (activeCount >= SystemConstants.MAX_BORROW_COUNT) {
            throw new BusinessException("已达到最大借阅数量（" + SystemConstants.MAX_BORROW_COUNT + "本）");
        }

        // 2. 通过 Feign 获取图书信息
        Map<String, Object> bookMap = bookFeignClient.getBookById(bookId);
        if (bookMap == null || bookMap.isEmpty()) {
            throw new BusinessException("图书不存在");
        }
        String bookTitle = (String) bookMap.get("title");
        Integer stock = (Integer) bookMap.get("stock");
        if (stock == null || stock <= 0) {
            throw new BusinessException("图书库存不足");
        }

        // 3. 通过 Feign 扣减库存（Seata 保证事务一致性）
        bookFeignClient.deductStock(bookId);

        // 4. 创建借阅记录
        BorrowRecord record = new BorrowRecord();
        record.setUserId(userId);
        record.setBookId(bookId);
        record.setBookTitle(bookTitle);
        record.setBorrowTime(LocalDateTime.now());
        record.setDueTime(LocalDateTime.now().plusDays(SystemConstants.BORROW_DAYS));
        record.setStatus(SystemConstants.BORROW_STATUS_ACTIVE);
        borrowRecordMapper.insert(record);
    }

    /**
     * 还书
     */
    public void returnBook(Long borrowId) {
        BorrowRecord record = borrowRecordMapper.selectById(borrowId);
        if (record == null) {
            throw new BusinessException("借阅记录不存在");
        }
        if (record.getStatus() != SystemConstants.BORROW_STATUS_ACTIVE &&
            record.getStatus() != SystemConstants.BORROW_STATUS_OVERDUE) {
            throw new BusinessException("该记录已归还");
        }

        // 恢复库存
        bookFeignClient.restoreStock(record.getBookId());

        // 更新状态
        record.setReturnTime(LocalDateTime.now());
        record.setStatus(SystemConstants.BORROW_STATUS_RETURNED);
        borrowRecordMapper.updateById(record);
    }

    /**
     * 续借
     */
    public void renewBook(Long borrowId) {
        BorrowRecord record = borrowRecordMapper.selectById(borrowId);
        if (record == null) {
            throw new BusinessException("借阅记录不存在");
        }
        if (record.getStatus() != SystemConstants.BORROW_STATUS_ACTIVE) {
            throw new BusinessException("仅借阅中的图书可以续借");
        }

        // 延长30天
        record.setDueTime(record.getDueTime().plusDays(SystemConstants.BORROW_DAYS));
        borrowRecordMapper.updateById(record);
    }

    /**
     * 我的借阅记录
     */
    public PageResult<BorrowRecord> myBorrows(Long userId, Integer pageNum, Integer pageSize) {
        Page<BorrowRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<BorrowRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BorrowRecord::getUserId, userId)
               .last("ORDER BY CASE WHEN status IN (0,2) THEN 0 ELSE 1 END, return_time DESC");
        Page<BorrowRecord> result = borrowRecordMapper.selectPage(page, wrapper);
        return PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords());
    }

    /**
     * 全部借阅记录（管理员）
     */
    public PageResult<BorrowRecord> allBorrows(Integer pageNum, Integer pageSize, String keyword) {
        Page<BorrowRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<BorrowRecord> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like(BorrowRecord::getBookTitle, keyword);
        }
        wrapper.orderByDesc(BorrowRecord::getCreateTime);
        Page<BorrowRecord> result = borrowRecordMapper.selectPage(page, wrapper);
        return PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords());
    }

    /**
     * Feign: 获取借阅统计数据
     */
    public int countBorrowsByUserId(Long userId) {
        LambdaQueryWrapper<BorrowRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BorrowRecord::getUserId, userId);
        return borrowRecordMapper.selectCount(wrapper).intValue();
    }
}
