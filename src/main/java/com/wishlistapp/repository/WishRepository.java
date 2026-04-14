package com.wishlistapp.repository;

import com.wishlistapp.model.Wish;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WishRepository extends JpaRepository<Wish, Integer> {
    List<Wish> findByWishlistId(int wishlistId);
}