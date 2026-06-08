package com.library.borrow.controller;

import com.library.borrow.entity.BorrowRecord;
import com.library.borrow.service.BorrowService;
import com.library.common.PageResult;
import com.library.common.Result;
import com.library.common.constant.SystemConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BorrowController {

    private final BorrowService borrowService;

    /**
     * 借书
     */
    @PostMapping("/borrows")
    public Result<?> borrowBook(@RequestParam Long bookId, HttpServletRequest request) {
        Long userId = Long.valueOf(request.getHeader(SystemConstants.HEADER_USER_ID));
        borrowService.borrowBook(userId, bookId);
        return Result.success("借阅成功");
    }

    /**
     * 还书
     */
    @PutMapping("/borrows/{id}/return")
    public Result<?> returnBook(@PathVariable Long id) {
        borrowService.returnBook(id);
        return Result.success("归还成功");
    }

    /**
     * 续借
     */
    @PutMapping("/borrows/{id}/renew")
    public Result<?> renewBook(@PathVariable Long id) {
        borrowService.renewBook(id);
        return Result.success("续借成功");
    }

    /**
     * 我的借阅记录
     */
    @GetMapping("/borrows")
    public Result<PageResult<BorrowRecord>> myBorrows(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request) {
        Long userId = Long.valueOf(request.getHeader(SystemConstants.HEADER_USER_ID));
        return Result.success(borrowService.myBorrows(userId, pageNum, pageSize));
    }

    /**
     * 全部借阅记录（管理员）
     */
    @GetMapping("/borrows/all")
    public Result<PageResult<BorrowRecord>> allBorrows(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        return Result.success(borrowService.allBorrows(pageNum, pageSize, keyword));
    }

    // ==================== Feign 内部调用 ====================

    @GetMapping("/feign/borrows/count/{userId}")
    public Result<Integer> countBorrows(@PathVariable Long userId) {
        return Result.success(borrowService.countBorrowsByUserId(userId));
    }
}
