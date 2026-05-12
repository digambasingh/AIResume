package com.digambarsoftwaresolutions.auth.dto.responsedto;


import com.digambarsoftwaresolutions.auth.entity.Role;
import com.digambarsoftwaresolutions.auth.entity.SubscriptionPlan;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AuthResponse {
    private String token;
    @Builder.Default
    private String tokenType = "Bearer";
    private Long userId;
    private String fullName;
    private String email;
    private Role role;
    private SubscriptionPlan subscription;
    private String message;
}
