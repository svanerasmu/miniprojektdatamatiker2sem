package com.wishlistapp.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class WishTest {

    @Test
    void shouldCreateWishCorrectly() {
        Wish wish = new Wish(1, 1, "Test", "Desc", 100, "link");

        assertEquals(1, wish.getId());
        assertEquals("Test", wish.getName());
    }
}