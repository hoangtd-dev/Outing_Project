package com.outingco.identity.controller;

import com.outingco.common.dto.PageResponse;
import com.outingco.identity.dto.request.CreateCredentialRequest;
import com.outingco.identity.dto.request.RevokeCredentialRequest;
import com.outingco.identity.dto.request.UpdateCredentialRequest;
import com.outingco.identity.dto.request.VerifyCredentialRequest;
import com.outingco.identity.dto.response.CredentialResponse;
import com.outingco.identity.service.CredentialService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** T12-2 STUB (tester): WS-02, WS-03, WS-07. Developer adds @Valid, OpenAPI docs. */
@RestController
public class CredentialController {

    private final CredentialService service;

    public CredentialController(CredentialService service) {
        this.service = service;
    }

    @PostMapping("/api/identity/users/{userId}/credentials")
    @ResponseStatus(HttpStatus.CREATED)
    public CredentialResponse create(@PathVariable Long userId, @RequestBody CreateCredentialRequest request) {
        return service.create(userId, request);
    }

    @GetMapping("/api/identity/users/{userId}/credentials")
    public PageResponse<CredentialResponse> list(@PathVariable Long userId, Pageable pageable) {
        return service.listForUser(userId, pageable);
    }

    @GetMapping("/api/identity/me/credentials")
    public PageResponse<CredentialResponse> own(Pageable pageable) {
        return service.listOwn(pageable);
    }

    @GetMapping("/api/identity/credentials/{id}")
    public CredentialResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PutMapping("/api/identity/credentials/{id}")
    public CredentialResponse update(@PathVariable Long id, @RequestBody UpdateCredentialRequest request) {
        return service.update(id, request);
    }

    @PostMapping("/api/identity/credentials/{id}/verify")
    public CredentialResponse verify(@PathVariable Long id, @RequestBody VerifyCredentialRequest request) {
        return service.verify(id, request);
    }

    @PostMapping("/api/identity/credentials/{id}/revoke")
    public CredentialResponse revoke(@PathVariable Long id, @RequestBody RevokeCredentialRequest request) {
        return service.revoke(id, request);
    }

    @DeleteMapping("/api/identity/credentials/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
