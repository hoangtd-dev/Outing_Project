package com.outingco.identity.dto.request;

/**
 * T03-5 STUB (tester): create role body (file 03 §3.3). Developer adds validation: name required (not blank after
 * trim), <= 64 chars; description optional, <= 255 chars (AC-UM-17, AC-UM-46).
 */
public record CreateRoleRequest(String name, String description) {
}
