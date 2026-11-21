package vn.edu.domin.security;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PasswordHasherTest {
    @Test
    void samePasswordHasDifferentSaltsAndBothVerify() {
        char[] password = "MatKhau_123!".toCharArray();
        String first = PasswordHasher.hash(password), second = PasswordHasher.hash(password);
        assertNotEquals(first, second);
        assertTrue(first.startsWith("pbkdf2-sha256$600000$"));
        assertTrue(PasswordHasher.verify(password, first));
        assertTrue(PasswordHasher.verify(password, second));
        assertFalse(PasswordHasher.verify("sai_mat_khau".toCharArray(), first));
        assertFalse(first.contains("MatKhau_123!"));
    }

    @Test
    void corruptHashesAreRejected() {
        char[] secret = "12345678".toCharArray();
        for (String malformed :
                new String[] {
                    "",
                    "plaintext",
                    "pbkdf2-sha256$0$a$b",
                    "pbkdf2-sha256$600000$!$!",
                    "pbkdf2-sha256$999999999$a$b",
                    "other$600000$a$b"
                }) assertFalse(PasswordHasher.verify(secret, malformed));
        assertFalse(PasswordHasher.verify(secret, null));
    }
}
