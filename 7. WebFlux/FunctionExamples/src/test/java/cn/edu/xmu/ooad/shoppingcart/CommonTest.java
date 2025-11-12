package cn.edu.xmu.ooad.shoppingcart;

import cn.edu.xmu.ooad.shopppingcart.ShoppingCartImmut;
import cn.edu.xmu.ooad.shopppingcart.Common;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CommonTest {

    @Test
    public void getDiscountPercentage(){
        ShoppingCartImmut cart = new ShoppingCartImmut();
        cart.addItem("BOOK1");
        cart.addItem("BOOK2");
        cart.addItem("BOOK3");
        cart.addItem("BOOK4");
        cart.addItem("BOOK5");
        cart.getItems().remove(0);
        int discount = Common.getDiscountPercentage(cart.getItems());
        assertEquals(discount, 5);
    }
}
