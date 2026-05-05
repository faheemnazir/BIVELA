package com.userRegistration.controllers;

import com.userRegistration.models.Role;
import com.userRegistration.models.User;
import com.userRegistration.services.RoleService;
import lombok.Getter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/roles")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @PostMapping("/create")
    public ResponseEntity<Role> createRole(@RequestBody Role role) {
        return ResponseEntity.ok(roleService.createRole(role));
    }

    @PostMapping("/assign")
    public ResponseEntity<User> assignRole(@RequestBody RoleAssignRequest request) {
        return ResponseEntity.ok(
                roleService.assignRoleToUser(
                        request.getUserId(),
                        request.getRoleName()
                )
        );
    }

    @Getter
    public static class RoleAssignRequest {
        private Long userId;
        private String roleName;
    }
}