package com.library.book.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

/**
 * 图书分类
 */
@Data
@TableName("category")
public class Category {

    @TableId(type = IdType.AUTO)
    private Integer id;

    /** 分类名称 */
    private String name;

    /** 描述 */
    private String description;
}
