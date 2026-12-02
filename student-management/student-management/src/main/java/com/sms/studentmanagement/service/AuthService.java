package com.sms.studentmanagement.service;

import com.sms.studentmanagement.dto.AuthRequest;
import com.sms.studentmanagement.dto.AuthResponse;

public interface AuthService {

    AuthResponse login(AuthRequest request);

    AuthResponse register(AuthRequest request);
}
