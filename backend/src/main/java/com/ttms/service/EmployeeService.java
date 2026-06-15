package com.ttms.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ttms.entity.Employee;
import com.ttms.mapper.EmployeeMapper;
import com.ttms.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService extends ServiceImpl<EmployeeMapper, Employee> {

    private final JwtUtil jwtUtil;

    public List<Employee> list() {
        QueryWrapper<Employee> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1);
        return list(wrapper);
    }

    public Employee getById(Long id) {
        return baseMapper.selectById(id);
    }

    public String login(String username, String password) {
        QueryWrapper<Employee> wrapper = new QueryWrapper<>();
        wrapper.eq("job_id", username);
        wrapper.eq("password", password);
        wrapper.eq("status", 1);
        Employee employee = getOne(wrapper);
        if (employee != null) {
            return jwtUtil.generateToken(employee.getId(), employee.getJobId(), "employee");
        }
        return null;
    }

    public boolean add(Employee employee) {
        if (employee.getStatus() == null) {
            employee.setStatus(1);
        }
        return save(employee);
    }

    public boolean update(Employee employee) {
        return updateById(employee);
    }

    public boolean delete(Long id) {
        Employee employee = getById(id);
        if (employee != null) {
            employee.setStatus(0);
            return updateById(employee);
        }
        return false;
    }

    public Employee getByJobId(String jobId) {
        QueryWrapper<Employee> wrapper = new QueryWrapper<>();
        wrapper.eq("job_id", jobId);
        return getOne(wrapper);
    }
}
