package com.outingco.common.security.token;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Base64;
import org.junit.jupiter.api.Test;

class RsaKeysTest {

    @Test
    void parsesKeyListsInOneLineOrPemForm() {
        TestTokens.Key key = TestTokens.newKey("a");
        String pem = "-----BEGIN PRIVATE KEY-----\n" + Base64.getMimeEncoder().encodeToString(key.pair().getPrivate().getEncoded())
                + "\n-----END PRIVATE KEY-----";
        assertThat(RsaKeys.publicKeyOf(RsaKeys.privateKey(pem))).isEqualTo(key.publicKey());
        var list = RsaKeys.parseList("a:" + key.publicBase64() + " , b:" + key.publicBase64());
        assertThat(list).containsOnlyKeys("a", "b");
        assertThat(RsaKeys.publicKey(list.get("a"))).isEqualTo(key.publicKey());
        assertThat(RsaKeys.parseList("  ")).isEmpty();
        assertThatThrownBy(() -> RsaKeys.parseList("nokid")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> RsaKeys.parseList("a:x,a:y")).isInstanceOf(IllegalArgumentException.class);
    }
}
