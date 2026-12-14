package cn.edu.xmu.javaee.productdemo.common;

public class BusinessException extends RuntimeException {

    private final ReturnNo returnNo;
    private final Object[] args;

    public BusinessException(ReturnNo returnNo, String message) {
        this(returnNo, message, null);
    }

    private BusinessException(ReturnNo returnNo, String message, Object[] args) {
        super(message);
        this.returnNo = returnNo;
        this.args = args;
    }

    /**
     * 文案里带参数的业务异常：参数按顺序填入 i18n 文案的 {0}、{1}…
     * （与 Spring MVC 版的 messages.properties 写法一致，两版对同一请求返回逐字相同的 errmsg）。
     */
    public static BusinessException of(ReturnNo returnNo, Object... args) {
        return new BusinessException(returnNo, returnNo.name(), args);
    }

    public ReturnNo getReturnNo() {
        return returnNo;
    }

    public Object[] getArgs() {
        return args;
    }
}
