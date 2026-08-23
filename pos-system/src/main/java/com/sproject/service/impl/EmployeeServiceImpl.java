package com.sproject.service.impl;

import com.sproject.domain.UserRole;
import com.sproject.mapper.UserMapper;
import com.sproject.modal.Branch;
import com.sproject.modal.Store;
import com.sproject.modal.User;
import com.sproject.payload.dto.UserDto;
import com.sproject.repository.BranchRepository;
import com.sproject.repository.StoreRepository;
import com.sproject.repository.UserRepository;
import com.sproject.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final UserRepository userRepository;
    private final StoreRepository storeRepository;
    private final BranchRepository branchRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDto createStoreEmployee(UserDto employeeDto, Long storeId) throws Exception {
        Store store = storeRepository.findById(storeId).orElseThrow(
                ()-> new Exception("Store not found")
        );
        Branch branch = null;

        if (employeeDto.getRole()==UserRole.ROLE_BRANCH_MANAGER) {
            if (employeeDto.getBranchId() == null) {
                throw new Exception("Branch ID is required for branch manager");
            }
            branch = branchRepository.findById(employeeDto.getBranchId()).orElseThrow(
                    ()-> new Exception("branch not found")
            );
        }
        User user = UserMapper.toEntity(employeeDto);
        user.setStore(store);
        user.setBranch(branch);
        user.setPassword(passwordEncoder.encode(employeeDto.getPassword()));

        User savedEmployee = userRepository.save(user);
        if (employeeDto.getRole()==UserRole.ROLE_BRANCH_MANAGER && branch!=null) {
            branch.setManager(savedEmployee);
            branchRepository.save(branch);
        }
        return UserMapper.toDTO(savedEmployee);
    }

    @Override
    public UserDto createBranchEmployee(UserDto employeeDto, Long storeId) throws Exception {

       Branch branch = branchRepository.findById(employeeDto.getBranchId()).orElseThrow(
                ()-> new Exception("branch not found")
        );

       if (employeeDto.getRole()==UserRole.ROLE_BRANCH_CASHIER ||
               employeeDto.getRole()==UserRole.ROLE_BRANCH_MANAGER) {

           User user = UserMapper.toEntity(employeeDto);
           user.setBranch(branch);
           user.setPassword(passwordEncoder.encode(employeeDto.getPassword()));
           return UserMapper.toDTO(userRepository.save(user));
       }
        throw new Exception("Branch role not supported");
    }

    @Override
    public User updateEmployee(Long employeeId, UserDto employeeDetails) throws Exception {

        User existingEmployee = userRepository.findById(employeeId).orElseThrow(
                ()-> new Exception("Employee not exist with given id")
        );

        Branch branch = branchRepository.findById(employeeDetails.getBranchId())
                .orElseThrow(
                        ()-> new Exception("Branch not found")
        );
        existingEmployee.setEmail(employeeDetails.getEmail());
        existingEmployee.setFullName(employeeDetails.getFullName());
        existingEmployee.setPassword(employeeDetails.getPassword());
        existingEmployee.setRole(employeeDetails.getRole());
        existingEmployee.setBranch(branch);

        return userRepository.save(existingEmployee);
    }

    @Override
    public void deleteEmployee(Long employeeId) throws Exception {
        User employee = userRepository.findById(employeeId).orElseThrow(
                ()-> new Exception("Employee not found")
        );

        userRepository.delete(employee);
    }

    @Override
    public List<User> findStoreEmployees(long storeId, UserRole role) throws Exception {

        Store store = storeRepository.findById(storeId).orElseThrow(
                ()-> new Exception("Store not found")
        );

        return userRepository.findByStore(store).stream()
                .filter(user -> role==null || user.getRole()==role)
                .collect(Collectors.toList());
    }

    @Override
    public List<User> findBranchEmployees(long branchId, UserRole role) throws Exception {

        Branch branch = branchRepository.findById(branchId).orElseThrow(
                ()-> new  Exception("Branch not found")
        );

        List<User> employee = userRepository.findByBranchId(branchId)
                .stream().filter(
                        user -> role==null || user.getRole()==role
                ).collect(Collectors.toList());


        return employee;
    }
}
