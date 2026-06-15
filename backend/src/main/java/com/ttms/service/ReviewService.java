package com.ttms.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ttms.entity.Review;
import com.ttms.entity.Customer;
import com.ttms.entity.Play;
import com.ttms.mapper.ReviewMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class
ReviewService extends ServiceImpl<ReviewMapper, Review> {

    private final CustomerService customerService;
    private final PlayService playService;

    public List<Review> listAll() {
        QueryWrapper<Review> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("rating").orderByDesc("create_time");
        List<Review> reviews = list(wrapper);

        return reviews.stream().map(review -> {
            Review r = new Review();
            r.setId(review.getId());
            r.setCustomerId(review.getCustomerId());
            r.setPlayId(review.getPlayId());
            r.setRating(review.getRating());
            r.setContent(review.getContent());
            r.setCreateTime(review.getCreateTime());
            r.setUpdateTime(review.getUpdateTime());

            if (review.getCustomerId() != null) {
                Customer customer = customerService.getById(review.getCustomerId());
                if (customer != null) {
                    r.setCustomerName(customer.getName());
                }
            }
            if (review.getPlayId() != null) {
                Play play = playService.getById(review.getPlayId());
                if (play != null) {
                    r.setPlayName(play.getName());
                }
            }
            return r;
        }).collect(Collectors.toList());
    }
}
