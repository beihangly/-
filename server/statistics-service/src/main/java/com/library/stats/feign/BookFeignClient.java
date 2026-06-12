package com.library.stats.feign;

import com.library.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Map;

@FeignClient(name = "book-service", url = "http://book-service:8082")
public interface BookFeignClient {

    @GetMapping("/api/books")
    Result<Map<String, Object>> listBooks(
            @org.springframework.web.bind.annotation.RequestParam("pageNum") Integer pageNum,
            @org.springframework.web.bind.annotation.RequestParam("pageSize") Integer pageSize);
}
