package com.outingco.identity.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Single-row mutex (XF-02.6): operations that may reduce the Admin count lock it FOR UPDATE first. */
@Entity
@Table(name = "lockout_guard")
public class LockoutGuard {

    public static final byte SINGLETON_ID = 1;

    @Id
    @Column(name = "id", nullable = false)
    private Byte id;

    protected LockoutGuard() {
    }
}
