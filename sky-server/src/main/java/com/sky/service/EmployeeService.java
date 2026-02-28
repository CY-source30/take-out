package com.sky.service;

import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.dto.PasswordEditDTO;
import com.sky.entity.Employee;
import com.sky.result.PageResult;

public interface EmployeeService {

    /**
     * 员工登录
     * @param employeeLoginDTO
     * @return
     */
    Employee login(EmployeeLoginDTO employeeLoginDTO);

    /*
    新增员工
    * */
    void addEmployee(EmployeeDTO employeeDTO);

    // 分页查询员工
    PageResult getEmployeePage(EmployeePageQueryDTO employeePageQueryDTO);

    // 修改员工状态
    void updateEmployeeStatus(Integer status, Long id);

    // 根据id查询员工信息
    Employee getEmployeeById(Long id);

    // 编辑员工信息
    void updateEmployee(EmployeeDTO employeeDTO);

    // 修改密码
    void updatePassword(PasswordEditDTO passwordEditDTO);
}
