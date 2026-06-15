package com.ttms.controller;

import com.ttms.entity.Customer;
import com.ttms.service.CustomerService;
import com.ttms.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/CustomerServlet")
@RequiredArgsConstructor
@CrossOrigin
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    public Result<?> action(@RequestParam String action,
                            @RequestParam(required = false) String username,
                            @RequestParam(required = false) String password,
                            @RequestParam(required = false) Long id,
                            @RequestParam(required = false) String name,
                            @RequestParam(required = false) String phone,
                            @RequestParam(required = false) String email,
                            @RequestParam(required = false) Integer status) {
        switch (action) {
            case "list":
                List<Customer> customers = customerService.list();
                return Result.success(customers);
            case "register":
                Customer cust = new Customer();
                cust.setUsername(username);
                cust.setPassword(password);
                cust.setName(name);
                cust.setPhone(phone);
                cust.setEmail(email);
                if (customerService.register(cust)) {
                    return Result.success("注册成功");
                }
                return Result.error("用户名已存在");
            case "login":
                String token = customerService.login(username, password);
                if (token != null) {
                    Customer customer = customerService.getByUsername(username);
                    return Result.success(new LoginResult(token, customer));
                }
                return Result.error("用户名或密码错误");
            case "logout":
                return Result.success("退出成功");
            case "update":
                Customer updateCust = new Customer();
                updateCust.setId(id);
                updateCust.setUsername(username);
                updateCust.setPassword(password);
                updateCust.setName(name);
                updateCust.setPhone(phone);
                updateCust.setEmail(email);
                if (status != null) updateCust.setStatus(status);
                if (customerService.update(updateCust)) {
                    return Result.success("更新成功");
                }
                return Result.error("更新失败");
            case "get":
                if (id != null) {
                    return Result.success(customerService.getById(id));
                }
                return Result.error("ID不能为空");
            default:
                return Result.error("未知操作");
        }
    }

    static class LoginResult {
        public String token;
        public Customer customer;
        
        public LoginResult(String token, Customer customer) {
            this.token = token;
            this.customer = customer;
        }
    }
}
