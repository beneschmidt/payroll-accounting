package com.schmidt.benedikt.payroll_accounting.application.auth.register;

import com.schmidt.benedikt.payroll_accounting.domain.usr.Usr;
import org.springframework.stereotype.Service;

@Service
public class RegisterReponseMapper {
    public RegisterResponseDto toDto(Usr usr) {
        return new RegisterResponseDto(usr.getId(), usr.getClient().getName(), usr.getUsrname());
    }

}
