
package com.example.demo.service;

import com.example.demo.dto.auth.RegisterRequestDTO;
import com.example.demo.entity.User;


public interface AuthService {


    User registerUser(RegisterRequestDTO registerRequest);
    

}