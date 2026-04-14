package com.wishlistapp.controller;

import com.wishlistapp.model.User;
import com.wishlistapp.model.Wish;
import com.wishlistapp.model.Wishlist;
import com.wishlistapp.repository.UserRepository;
import com.wishlistapp.repository.WishRepository;
import com.wishlistapp.repository.WishlistRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class PageController {

    private final UserRepository userRepository;
    private final WishlistRepository wishlistRepository;
    private final WishRepository wishRepository;

    public PageController(UserRepository userRepository,
                          WishlistRepository wishlistRepository,
                          WishRepository wishRepository) {
        this.userRepository = userRepository;
        this.wishlistRepository = wishlistRepository;
        this.wishRepository = wishRepository;
    }

    @GetMapping("/")
    public String showFrontPage() {
        return "index";
    }

    @GetMapping("/opret-onskeliste")
    public String showCreateWishlistPage(HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/";
        }

        return "opret-onskeliste";
    }

    @PostMapping("/opret-onskeliste")
    public String createWishlist(@RequestParam String title, HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/";
        }

        Wishlist wishlist = new Wishlist();
        wishlist.setTitle(title);
        wishlist.setUserId(userId);

        Wishlist saved = wishlistRepository.save(wishlist);

        return "redirect:/wishlist/" + saved.getId();
    }

    @PostMapping("/opret-bruger")
    public String createUser(@RequestParam String name, HttpSession session) {
        User user = new User();
        user.setName(name);

        User savedUser = userRepository.save(user);
        session.setAttribute("userId", savedUser.getId());

        return "redirect:/home";
    }

    @PostMapping("/login")
    public String login(@RequestParam String name, HttpSession session) {
        User user = userRepository.findByName(name);

        if (user == null) {
            return "redirect:/";
        }

        session.setAttribute("userId", user.getId());
        return "redirect:/home";
    }

    @GetMapping("/home")
    public String showHome(HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/";
        }

        User user = userRepository.findById(userId).orElse(null);
        List<Wishlist> wishlists = wishlistRepository.findByUserId(userId);

        model.addAttribute("user", user);
        model.addAttribute("wishlists", wishlists);

        return "home";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/wishlist/{id}")
    public String showWishlist(@PathVariable int id, Model model) {
        Wishlist wishlist = wishlistRepository.findById(id).orElse(null);

        if (wishlist != null) {
            List<Wish> wishes = wishRepository.findByWishlistId(id);
            wishlist.setWishes(wishes);
        }

        model.addAttribute("wishlist", wishlist);
        return "wishlist";
    }

    @GetMapping("/tilfoej-onske/{id}")
    public String showAddWishPage(@PathVariable int id, Model model) {
        model.addAttribute("wishlistId", id);
        return "tilfoej-onske";
    }

    @PostMapping("/tilfoej-onske/{id}")
    public String addWish(@PathVariable int id,
                          @RequestParam String name,
                          @RequestParam String description,
                          @RequestParam double price,
                          @RequestParam String link) {
        if (!link.startsWith("http://") && !link.startsWith("https://")) {
            link = "https://" + link;
        }

            Wish wish = new Wish();
            wish.setWishlistId(id);
            wish.setName(name);
            wish.setDescription(description);
            wish.setPrice(price);
            wish.setLink(link);

            wishRepository.save(wish);

            return "redirect:/wishlist/" + id;
        }
    @PostMapping("/slet-onske/{wishId}/{wishlistId}")
    public String deleteWish(@PathVariable int wishId,
                             @PathVariable int wishlistId) {

        wishRepository.deleteById(wishId);

        return "redirect:/wishlist/" + wishlistId;
    }
    }