package cn.edu.xmu.javaee.chapter2.simplejava;

public class SimpleJavaApplication {

    public static void main(String[] args) {
        AliPayAdaptor adaptor = new AliPayAdaptor();
        PaymentService service = new PaymentService(adaptor);
        System.out.println(service);
    }
}
