package cn.edu.xmu.ooad.shopppingcart;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

public class ShoppingCart {

    @Getter
    private List<String> items = new ArrayList<>();

    public void addItem(String item){
        items.add(item);
    }

    public int getDiscountPercentage(){
        if (items.size() >= 5){
            return 5;
        }else{
            return 0;
        }
    }
}
