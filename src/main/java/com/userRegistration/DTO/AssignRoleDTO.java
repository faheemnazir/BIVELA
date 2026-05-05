package com.userRegistration.DTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@Data
public class AssignRoleDTO {
    private Long userId;
    private String roleName;
}