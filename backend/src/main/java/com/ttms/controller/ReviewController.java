package com.ttms.controller;

import com.ttms.entity.Review;
import com.ttms.service.ReviewService;
import com.ttms.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ReviewServlet")
@RequiredArgsConstructor
@CrossOrigin
public class ReviewController
{

    private final ReviewService reviewService;

    @PostMapping
    public Result<?> action(@RequestParam String action,
                            @RequestParam(required = false) Long customerId,
                            @RequestParam(required = false) Long playId,
                            @RequestParam(required = false) Integer rating,
                            @RequestParam(required = false) String content) {
        switch (action) {
            case "list":
                List<Review> reviews = reviewService.listAll();
                return Result.success(reviews);
            case "add":
                if (customerId == null || rating == null) {
                    return Result.error("客户ID和评分为必填");
                }
                if (rating < 1 || rating > 5) {
                    return Result.error("评分范围为1-5");
                }
                Review review = new Review();
                review.setCustomerId(customerId);
                review.setPlayId(playId);
                review.setRating(rating);
                review.setContent(content);
                reviewService.save(review);
                return Result.success("评价添加成功");
            default:
                return Result.error("未知操作");
        }
    }
}
