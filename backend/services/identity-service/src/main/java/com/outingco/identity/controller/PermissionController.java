package com.outingco.identity.controller;

import com.outingco.common.dto.PageResponse;
import com.outingco.identity.dto.response.PermissionResponse;
import com.outingco.identity.service.RoleService;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** T03-5 STUB (tester): UM-07 read-only permission list. No create/edit/delete endpoints by design. */
@RestController
@RequestMapping("/api/identity/permissions")
public class PermissionController {

    private final RoleService service;

    public PermissionController(RoleService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<PermissionResponse> list(Pageable pageable) {
        return service.listPermissions(pageable);
    }
}
