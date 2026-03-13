package com.snowCool.service;

import com.snowCool.dto.LoginRequestDTO;
import com.snowCool.dto.LoginResponseDTO;
import com.snowCool.model.User;


public interface UserService {

    User login(String username, String password);

    User saveUser(User user);

    LoginResponseDTO login(LoginRequestDTO loginRequestDTO);
    
    boolean deleteById(Long id);
    
    User findById(Long id);
}
