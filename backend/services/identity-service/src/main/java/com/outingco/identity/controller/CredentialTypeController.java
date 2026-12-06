package com.outingco.identity.controller;

import com.outingco.common.dto.PageResponse;
import com.outingco.identity.dto.request.CreateCredentialTypeRequest;
import com.outingco.identity.dto.request.UpdateCredentialTypeRequest;
import com.outingco.identity.dto.response.CredentialTypeResponse;
import com.outingco.identity.service.CredentialTypeService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** T12-1 STUB (tester): WS-01. Developer adds @Valid, OpenAPI docs. */
@RestController
@RequestMapping("/api/identity/credential-types")
public class CredentialTypeController {

    private final CredentialTypeService service;

    public CredentialTypeController(CredentialTypeService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CredentialTypeResponse create(@RequestBody CreateCredentialTypeRequest request) {
        return service.create(request);
    }

    @GetMapping
    public PageResponse<CredentialTypeResponse> list(Pageable pageable) {
        return service.list(pageable);
    }

    @GetMapping("/selectable")
    public PageResponse<CredentialTypeResponse> selectable(Pageable pageable) {
        return service.listSelectable(pageable);
    }

    @GetMapping("/{id}")
    public CredentialTypeResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public CredentialTypeResponse update(@PathVariable Long id, @RequestBody UpdateCredentialTypeRequest request) {
        return service.update(id, request);
    }

    @PostMapping("/{id}/deactivate")
    public CredentialTypeResponse deactivate(@PathVariable Long id) {
        return service.deactivate(id);
    }

    @PostMapping("/{id}/reactivate")
    public CredentialTypeResponse reactivate(@PathVariable Long id) {
        return service.reactivate(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
