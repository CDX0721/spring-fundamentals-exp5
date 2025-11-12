package cn.edu.xmu.ooad.shoppingcart;


import cn.edu.xmu.ooad.shopppingcart.ShoppingCart;
import cn.edu.xmu.ooad.shopppingcart.ShoppingCartImmut;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ShoppingCartTest {

    private ShoppingCart cart;

    @BeforeEach
    public void setup(){
        this.cart = new ShoppingCart();
    }

    @Test
    public void getDiscountPercentageGiven1(){
        this.cart.addItem("BOOK");
        int discount = this.cart.getDiscountPercentage();
        assertEquals(0, discount);
    }

    @Test
    public void getDiscountPercentageGiven5(){
        this.cart.addItem("BOOK1");
        this.cart.addItem("BOOK2");
        this.cart.addItem("BOOK3");
        this.cart.addItem("BOOK4");
        this.cart.addItem("BOOK5");
        int discount = this.cart.getDiscountPercentage();
        assertEquals(5, discount);
    }

    @Test
    public void getDiscountPercentageDel(){
        this.cart.addItem("BOOK1");
        this.cart.addItem("BOOK2");
        this.cart.addItem("BOOK3");
        this.cart.addItem("BOOK4");
        this.cart.addItem("BOOK5");
        this.cart.getItems().remove(0);
        int discount = this.cart.getDiscountPercentage();
        assertEquals(5, discount);
    }

    @Test
    public void getDiscountPercentageImmutDel(){
        ShoppingCartImmut cart = new ShoppingCartImmut();
        cart.addItem("BOOK1");
        cart.addItem("BOOK2");
        cart.addItem("BOOK3");
        cart.addItem("BOOK4");
        cart.addItem("BOOK5");
        cart.getItems().remove(0);
        int discount = cart.getDiscountPercentage();
        assertEquals(discount, 5);
    }

}
