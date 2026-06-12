package com.library.borrow.feign;

import com.library.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

import java.util.Map;

/**
 * 调用 book-service 的 Feign 客户端
 */
@FeignClient(name = "book-service", url = "http://book-service:8082")
public interface BookFeignClient {

    @GetMapping("/api/feign/books/{id}")
    Map<String, Object> getBookById(@PathVariable("id") Long id);

    @PutMapping("/api/feign/books/{id}/deduct")
    Result<?> deductStock(@PathVariable("id") Long id);

    @PutMapping("/api/feign/books/{id}/restore")
    Result<?> restoreStock(@PathVariable("id") Long id);
}
