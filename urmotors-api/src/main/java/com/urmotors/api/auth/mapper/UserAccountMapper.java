package com.urmotors.api.auth.mapper;

import com.urmotors.api.auth.dto.UserAccountResponse;
import com.urmotors.api.auth.entity.UserAccount;
import org.springframework.stereotype.Component;

@Component
public class UserAccountMapper {
    public UserAccountResponse toResponse(UserAccount userAccount) {
        return new UserAccountResponse(
                userAccount.getId(),
                userAccount.getEmployee().getId(),
                userAccount.getEmail(),
                userAccount.isActive(),
                userAccount.isMustChangePassword(),
                userAccount.getRolesCodes(),
                userAccount.getCreatedAt()
        );
    }
}
