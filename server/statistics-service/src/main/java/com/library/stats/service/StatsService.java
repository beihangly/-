package com.library.stats.service;

import com.library.common.Result;
import com.library.stats.feign.BookFeignClient;
import com.library.stats.feign.BorrowFeignClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final BookFeignClient bookFeignClient;
    private final BorrowFeignClient borrowFeignClient;

    /**
     * 获取图书借阅排行榜（简化版：按图书的库存变化估算）
     */
    public List<Map<String, Object>> getRanking() {
        // 从 book-service 获取图书列表
        Result<Map<String, Object>> result = bookFeignClient.listBooks(1, 100);
        List<Map<String, Object>> ranking = new ArrayList<>();
        if (result != null && result.getData() != null) {
            Map<String, Object> data = result.getData();
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> records = (List<Map<String, Object>>) data.get("records");
            if (records != null) {
                for (Map<String, Object> book : records) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("bookId", book.get("id"));
                    item.put("title", book.get("title"));
                    item.put("author", book.get("author"));
                    // 借阅热度 = total - stock（被借走的数量）
                    Integer total = (Integer) book.get("total");
                    Integer stock = (Integer) book.get("stock");
                    item.put("borrowCount", total != null && stock != null ? total - stock : 0);
                    ranking.add(item);
                }
            }
        }
        // 按借阅数量降序
        ranking.sort((a, b) -> Integer.compare(
            (Integer) b.getOrDefault("borrowCount", 0),
            (Integer) a.getOrDefault("borrowCount", 0)));
        return ranking;
    }

    /**
     * 获取读者活跃度列表
     */
    public List<Map<String, Object>> getActiveReaders() {
        return Collections.emptyList(); // 需要从 auth-service 聚合用户数据，这里简化返回
    }
}
