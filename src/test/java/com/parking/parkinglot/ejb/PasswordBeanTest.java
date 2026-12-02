package com.parking.parkinglot.ejb;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PasswordBeanTest {
    private final PasswordBean passwordBean = new PasswordBean();

    @Test
    void hashesAdminPasswordForJdbcRealm() {
        assertEquals("8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918",
                passwordBean.convertToSha256("admin"));
    }

    @Test
    void preservesLeadingZeroesInHexDigest() {
        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
                passwordBean.convertToSha256(""));
    }
}
