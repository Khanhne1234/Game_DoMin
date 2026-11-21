package vn.edu.domin.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ValidationTest {
    @Test
    void usernameAcceptsSupportedCharactersAndTrims() {
        assertEquals("SinhVien_01", Validation.username(" SinhVien_01 "));
    }

    @Test
    void badUsernamesAndSqlPayloadAreRejected() {
        for (String input :
                new String[] {"", "ab", "a".repeat(31), "có dấu", "admin' OR 1=1 --", "a b"})
            assertThrows(IllegalArgumentException.class, () -> Validation.username(input));
        assertThrows(IllegalArgumentException.class, () -> Validation.username(null));
    }

    @Test
    void passwordLengthBoundaries() {
        assertDoesNotThrow(() -> Validation.password("1".repeat(8).toCharArray()));
        assertDoesNotThrow(() -> Validation.password("1".repeat(128).toCharArray()));
        assertThrows(IllegalArgumentException.class, () -> Validation.password(new char[7]));
        assertThrows(IllegalArgumentException.class, () -> Validation.password(new char[129]));
        assertThrows(IllegalArgumentException.class, () -> Validation.password(null));
    }
}
