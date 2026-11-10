package cn.edu.xmu.javaee.productdemo.common;

public record ApiResponse(int errno, String errmsg, Object data) {

    public static ApiResponse of(ReturnNo code, String message) {
        return new ApiResponse(code.errno(), message, null);
    }

    public static ApiResponse of(ReturnNo code, String message, Object data) {
        return new ApiResponse(code.errno(), message, data);
    }
}