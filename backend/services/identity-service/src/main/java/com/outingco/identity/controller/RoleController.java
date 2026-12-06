package com.outingco.identity.controller;

import com.outingco.common.dto.PageResponse;
import com.outingco.identity.dto.request.CreateRoleRequest;
import com.outingco.identity.dto.request.UpdateRoleRequest;
import com.outingco.identity.dto.response.RoleResponse;
import com.outingco.identity.service.RoleService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** T03-5 STUB (tester): UM-06 create/view/list/rename/edit. Developer adds @Valid, OpenAPI docs. Delete is T03-6. */
@RestController
@RequestMapping("/api/identity/roles")
public class RoleController {

    private final RoleService service;

    public RoleController(RoleService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoleResponse create(@RequestBody CreateRoleRequest request) {
        return service.create(request);
    }

    @GetMapping
    public PageResponse<RoleResponse> list(Pageable pageable) {
        return service.list(pageable);
    }

    @GetMapping("/{roleId}")
    public RoleResponse get(@PathVariable Long roleId) {
        return service.get(roleId);
    }

    @PutMapping("/{roleId}")
    public RoleResponse update(@PathVariable Long roleId, @RequestBody UpdateRoleRequest request) {
        return service.update(roleId, request);
    }
}
