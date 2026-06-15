package com.ttms.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ttms.entity.Customer;
import com.ttms.mapper.CustomerMapper;
import com.ttms.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService extends ServiceImpl<CustomerMapper, Customer> {

    private final JwtUtil jwtUtil;

    public List<Customer> list() {
        QueryWrapper<Customer> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1);
        return list(wrapper);
    }

    public Customer getById(Long id) {
        return baseMapper.selectById(id);
    }

    public boolean register(Customer customer) {
        QueryWrapper<Customer> wrapper = new QueryWrapper<>();
        wrapper.eq("username", customer.getUsername());
        if (getOne(wrapper) != null) {
            return false;
        }
        if (customer.getStatus() == null) {
            customer.setStatus(1);
        }
        return save(customer);
    }

    public String login(String username, String password) {
        QueryWrapper<Customer> wrapper = new QueryWrapper<>();
        wrapper.eq("username", username);
        wrapper.eq("password", password);
        wrapper.eq("status", 1);
        Customer customer = getOne(wrapper);
        if (customer != null) {
            return jwtUtil.generateToken(customer.getId(), customer.getUsername(), "customer");
        }
        return null;
    }

    public boolean update(Customer customer) {
        return updateById(customer);
    }

    public Customer getByUsername(String username) {
        QueryWrapper<Customer> wrapper = new QueryWrapper<>();
        wrapper.eq("username", username);
        return getOne(wrapper);
    }
}
