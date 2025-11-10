package cn.edu.xmu.ooad.shopppingcart;

import java.util.List;

public class Common {

    public static int getDiscountPercentage(List<String> items){
        if (items.size() >= 5){
            return 5;
        }else{
            return 0;
        }
    }
}
