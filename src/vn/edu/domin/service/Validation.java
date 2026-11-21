package vn.edu.domin.service;

public final class Validation {
    private Validation() {}

    public static String username(String value) {
        String result = value == null ? "" : value.trim();
        if (!result.matches("[A-Za-z0-9_]{3,30}"))
            throw new IllegalArgumentException(
                    "Tên đăng nhập gồm 3–30 ký tự: chữ không dấu, số hoặc dấu gạch dưới.");
        return result;
    }

    public static void password(char[] value) {
        if (value == null || value.length < 8 || value.length > 128)
            throw new IllegalArgumentException("Mật khẩu phải dài từ 8 đến 128 ký tự.");
    }
}
