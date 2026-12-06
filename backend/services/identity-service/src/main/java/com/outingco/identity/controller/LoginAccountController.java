package com.outingco.identity.controller;

import com.outingco.common.dto.PageResponse;
import com.outingco.identity.dto.request.CreateLoginAccountRequest;
import com.outingco.identity.dto.response.LoginAccountResponse;
import com.outingco.identity.service.LoginAccountService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** T03-4 STUB (tester): UM-04 create/view/list. Developer adds @Valid, OpenAPI docs. Delete stays in T03-3 controller. */
@RestController
@RequestMapping("/api/identity/users/{userId}/login-accounts")
public class LoginAccountController {

    private final LoginAccountService service;

    public LoginAccountController(LoginAccountService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoginAccountResponse create(@PathVariable Long userId, @RequestBody CreateLoginAccountRequest request) {
        return service.create(userId, request);
    }

    @GetMapping
    public PageResponse<LoginAccountResponse> list(@PathVariable Long userId, Pageable pageable) {
        return service.list(userId, pageable);
    }

    @GetMapping("/{loginAccountId}")
    public LoginAccountResponse get(@PathVariable Long userId, @PathVariable Long loginAccountId) {
        return service.get(userId, loginAccountId);
    }
}
