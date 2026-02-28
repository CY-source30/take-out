package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.anno.AutoFill;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface EmployeeMapper {

    /**
     * 根据用户名查询员工
     * @param username
     * @return
     */
    @Select("select * from employee where username = #{username}")
    Employee getByUsername(String username);

    // 新增员工
    @AutoFill(value = OperationType.INSERT)
    void addEmployee(Employee employee);

    // 分页查询员工
    Page<Employee> getEmployeePage(EmployeePageQueryDTO employeePageQueryDTO);

    // 修改员工信息
    @AutoFill(value =  OperationType.UPDATE)
    void updateEmployee(Employee employee);

    // 根据id查询员工信息
    @Select("select * from employee where id = #{id}")
    Employee getEmployeeById(Long id);
}
