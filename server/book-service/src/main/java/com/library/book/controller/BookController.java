package com.library.book.controller;

import com.library.book.entity.Book;
import com.library.book.entity.Category;
import com.library.book.service.BookService;
import com.library.common.PageResult;
import com.library.common.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    /**
     * 图书搜索 + 分页
     */
    @GetMapping("/books")
    public Result<PageResult<Book>> listBooks(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer categoryId) {
        return Result.success(bookService.listBooks(pageNum, pageSize, keyword, categoryId));
    }

    /**
     * 图书详情
     */
    @GetMapping("/books/{id}")
    public Result<Book> getBook(@PathVariable Long id) {
        return Result.success(bookService.getBookById(id));
    }

    /**
     * 新增图书
     */
    @PostMapping("/books")
    public Result<?> addBook(@RequestBody Book book) {
        bookService.addBook(book);
        return Result.success("添加成功");
    }

    /**
     * 编辑图书
     */
    @PutMapping("/books/{id}")
    public Result<?> updateBook(@PathVariable Long id, @RequestBody Book book) {
        book.setId(id);
        bookService.updateBook(book);
        return Result.success("编辑成功");
    }

    /**
     * 删除图书
     */
    @DeleteMapping("/books/{id}")
    public Result<?> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return Result.success("删除成功");
    }

    // ==================== 分类管理 ====================

    @GetMapping("/categories")
    public Result<List<Category>> listCategories() {
        return Result.success(bookService.listCategories());
    }

    @PostMapping("/categories")
    public Result<?> addCategory(@RequestBody Category category) {
        bookService.addCategory(category);
        return Result.success("添加成功");
    }

    @DeleteMapping("/categories/{id}")
    public Result<?> deleteCategory(@PathVariable Integer id) {
        bookService.deleteCategory(id);
        return Result.success("删除成功");
    }

    // ==================== Feign 内部调用 ====================

    @GetMapping("/feign/books/{id}")
    public Book getBookById(@PathVariable Long id) {
        return bookService.getBookById(id);
    }

    @PutMapping("/feign/books/{id}/deduct")
    public Result<?> deductStock(@PathVariable Long id) {
        bookService.deductStock(id);
        return Result.success();
    }

    @PutMapping("/feign/books/{id}/restore")
    public Result<?> restoreStock(@PathVariable Long id) {
        bookService.restoreStock(id);
        return Result.success();
    }
}
