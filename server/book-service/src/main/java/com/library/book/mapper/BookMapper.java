package com.library.book.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.library.book.entity.Book;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface BookMapper extends BaseMapper<Book> {

    /**
     * 扣减库存（带行锁，防止超卖）
     */
    @Update("UPDATE book SET stock = stock - 1 WHERE id = #{id} AND stock > 0")
    int deductStock(Long id);

    /**
     * 恢复库存
     */
    @Update("UPDATE book SET stock = stock + 1 WHERE id = #{id}")
    int restoreStock(Long id);
}
