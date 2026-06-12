package com.library.stats.feign;

import com.library.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "borrow-service", url = "http://borrow-service:8083")
public interface BorrowFeignClient {

    @GetMapping("/api/feign/borrows/count/{userId}")
    Result<Integer> countBorrows(@PathVariable("userId") Long userId);
}
