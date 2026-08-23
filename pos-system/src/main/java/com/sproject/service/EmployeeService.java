package com.sproject.service;

import com.sproject.domain.UserRole;
import com.sproject.modal.User;
import com.sproject.payload.dto.UserDto;

import java.util.List;

public interface EmployeeService {

    UserDto createStoreEmployee(UserDto employee, Long storeId) throws Exception;
    UserDto createBranchEmployee(UserDto employee, Long storeId) throws Exception;
    User updateEmployee(Long employeeId, UserDto employeeDetails) throws Exception;
    void deleteEmployee(Long employeeId) throws Exception;
    List<User> findStoreEmployees(long storeId, UserRole role) throws Exception;
    List<User> findBranchEmployees(long branchId, UserRole role) throws Exception;

}
