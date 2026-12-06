package com.outingco.identity.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.outingco.identity.entity.AuditLogEntry;
import com.outingco.identity.entity.LoginFailureReason;
import com.outingco.identity.entity.LoginMethod;
import com.outingco.identity.repository.AuditLogRepository;
import java.time.Clock;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/** A-213: failed-login audit keeps the typed email (trimmed) only when it is well-formed. */
class AuditRecorderTest {

    private final AuditLogRepository repository = mock(AuditLogRepository.class);
    private final AuditRecorder recorder = new AuditRecorder(repository, Clock.systemUTC());

    @Test
    void wellFormedEmailIsStoredTrimmed() {
        assertThat(recordFailure("  An@X.com ").getLoginEmail()).isEqualTo("An@X.com");
    }

    @Test
    void malformedValueIsNotStored() {
        AuditLogEntry entry = recordFailure("MyS3cretPassw0rd");
        assertThat(entry.getLoginEmail()).isNull();
        assertThat(entry.getReason()).isEqualTo("UNKNOWN_LOGIN");
        assertThat(entry.getLoginMethod()).isEqualTo(LoginMethod.LOCAL);
    }

    private AuditLogEntry recordFailure(String typed) {
        recorder.loginFailed(LoginMethod.LOCAL, typed, LoginFailureReason.UNKNOWN_LOGIN);
        ArgumentCaptor<AuditLogEntry> captor = ArgumentCaptor.forClass(AuditLogEntry.class);
        verify(repository).save(captor.capture());
        return captor.getValue();
    }
}
