package com.library.book.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.book.entity.Book;
import com.library.book.entity.Category;
import com.library.book.mapper.BookMapper;
import com.library.book.mapper.CategoryMapper;
import com.library.common.PageResult;
import com.library.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookMapper bookMapper;
    private final CategoryMapper categoryMapper;

    /**
     * 分页查询图书
     */
    public PageResult<Book> listBooks(Integer pageNum, Integer pageSize, String keyword, Integer categoryId) {
        Page<Book> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like(Book::getTitle, keyword)
                            .or().like(Book::getAuthor, keyword)
                            .or().eq(Book::getIsbn, keyword));
        }
        if (categoryId != null) {
            wrapper.eq(Book::getCategoryId, categoryId);
        }
        wrapper.orderByDesc(Book::getCreateTime);
        Page<Book> result = bookMapper.selectPage(page, wrapper);
        return PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords());
    }

    /**
     * 根据ID获取图书
     */
    public Book getBookById(Long id) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }
        return book;
    }

    /**
     * 新增图书
     */
    public void addBook(Book book) {
        if (book.getTotal() != null) {
            book.setStock(book.getTotal());
        }
        bookMapper.insert(book);
    }

    /**
     * 更新图书
     */
    public void updateBook(Book book) {
        Book exist = getBookById(book.getId());
        bookMapper.updateById(book);
    }

    /**
     * 删除图书
     */
    public void deleteBook(Long id) {
        Book book = getBookById(id);
        if (book.getStock() < book.getTotal()) {
            throw new BusinessException("该图书有未归还的借阅，无法删除");
        }
        bookMapper.deleteById(id);
    }

    /**
     * 扣减库存（被 borrow-service Feign 调用）
     */
    public void deductStock(Long bookId) {
        int rows = bookMapper.deductStock(bookId);
        if (rows == 0) {
            throw new BusinessException("图书库存不足");
        }
    }

    /**
     * 恢复库存（还书时）
     */
    public void restoreStock(Long bookId) {
        bookMapper.restoreStock(bookId);
    }

    // ==================== 分类管理 ====================

    public List<Category> listCategories() {
        return categoryMapper.selectList(null);
    }

    public void addCategory(Category category) {
        categoryMapper.insert(category);
    }

    public void deleteCategory(Integer id) {
        // 检查是否有图书属于该分类
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Book::getCategoryId, id);
        if (bookMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("该分类下存在图书，无法删除");
        }
        categoryMapper.deleteById(id);
    }
}
