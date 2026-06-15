package com.ttms.controller;

import com.ttms.entity.Employee;
import com.ttms.service.EmployeeService;
import com.ttms.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/EmployeeServlet")
@RequiredArgsConstructor
@CrossOrigin
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping
    public Result<?> action(@RequestParam String action,
                            @RequestParam(required = false) String username,
                            @RequestParam(required = false) String password,
                            @RequestParam(required = false) Long id,
                            @RequestParam(required = false) String name,
                            @RequestParam(required = false) String phone,
                            @RequestParam(required = false) String email,
                            @RequestParam(required = false) String jobId,
                            @RequestParam(required = false) Integer status) {
        switch (action) {
            case "list":
                List<Employee> employees = employeeService.list();
                return Result.success(employees);
            case "get":
                if (id != null) {
                    return Result.success(employeeService.getById(id));
                }
                return Result.error("ID不能为空");
            case "login":
                String token = employeeService.login(username, password);
                if (token != null) {
                    Employee emp = employeeService.getByJobId(username);
                    return Result.success(new LoginResult(token, emp));
                }
                return Result.error("用户名或密码错误");
            case "logout":
                return Result.success("退出成功");
            case "add":
                Employee emp = new Employee();
                emp.setJobId(jobId != null ? jobId : username);
                emp.setName(name);
                emp.setPassword(password);
                emp.setPhone(phone);
                emp.setEmail(email);
                if (status != null) emp.setStatus(status);
                if (employeeService.add(emp)) {
                    return Result.success("添加成功");
                }
                return Result.error("添加失败");
            case "update":
                Employee updateEmp = new Employee();
                updateEmp.setId(id);
                updateEmp.setJobId(jobId != null ? jobId : username);
                updateEmp.setName(name);
                updateEmp.setPassword(password);
                updateEmp.setPhone(phone);
                updateEmp.setEmail(email);
                if (status != null) updateEmp.setStatus(status);
                if (employeeService.update(updateEmp)) {
                    return Result.success("更新成功");
                }
                return Result.error("更新失败");
            case "delete":
                if (employeeService.delete(id)) {
                    return Result.success("删除成功");
                }
                return Result.error("删除失败");
            default:
                return Result.error("未知操作");
        }
    }

    static class LoginResult {
        public String token;
        public Employee employee;
        
        public LoginResult(String token, Employee employee) {
            this.token = token;
            this.employee = employee;
        }
    }
}
