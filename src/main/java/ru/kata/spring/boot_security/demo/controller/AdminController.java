package ru.kata.spring.boot_security.demo.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.service.UserService;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final UserService us;

    public AdminController(UserService us) { this.us = us; }

    @GetMapping
    public String adminPage(@AuthenticationPrincipal User currentUser,
                            @RequestParam(required = false, defaultValue = "ADMIN") String roleFilter,
                            Model m) {
        List<User> users = us.getAllUsers();
        if (roleFilter != null && !roleFilter.isBlank()) {
            users = users.stream()
                    .filter(u -> u.getRoles().stream()
                            .anyMatch(r -> r.getName().equals(roleFilter)))
                    .collect(Collectors.toList());
        }
        m.addAttribute("users", users);
        m.addAttribute("currentUser", currentUser);
        m.addAttribute("allRoles", us.getAllRoles());
        m.addAttribute("roleFilter", roleFilter);
        m.addAttribute("newUser", new User());
        return "admin/index";
    }


    @PostMapping
    public String create(@ModelAttribute("newUser") @Valid User user,
                         BindingResult br,
                         @RequestParam(name = "selectedRoles", required = false) Set<String> selectedRoles,
                         Model m) {

        if (selectedRoles == null || selectedRoles.isEmpty()) {
            m.addAttribute("roleError", true);
            m.addAttribute("allRoles", us.getAllRoles());
            m.addAttribute("users", us.getAllUsers());
            m.addAttribute("currentUser", user);
            m.addAttribute("activeTab", "new");
            return "admin/index";
        }

        if (br.hasErrors()) {
            m.addAttribute("allRoles", us.getAllRoles());
            m.addAttribute("users", us.getAllUsers());
            m.addAttribute("currentUser", user);
            m.addAttribute("activeTab", "new");
            return "admin/index";
        }

        try {
            us.createUserWithRoles(user, selectedRoles);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("Пользователь с таким email уже существует")) {
                m.addAttribute("emailError", e.getMessage());
                m.addAttribute("allRoles", us.getAllRoles());
                m.addAttribute("users", us.getAllUsers());
                m.addAttribute("currentUser", user);
                m.addAttribute("activeTab", "new");
                return "admin/index";
            }
            throw e;
        }

        return "redirect:/admin?activeTab=new";
    }




    @GetMapping("/{id}/edit")
    public String edit(@PathVariable long id, Model m) {
        User u = us.getUser(id);
        if (u == null) return "redirect:/admin";
        m.addAttribute("editUser", u);
        m.addAttribute("allRoles", us.getAllRoles());
        return "admin/edit";
    }

    @PatchMapping("/{id}")
    public String update(@PathVariable long id,
                         @ModelAttribute("editUser") @Valid User user,
                         BindingResult br,
                         @RequestParam(required = false) Set<String> selectedRoles) {

        if (br.hasErrors()) {
            return "admin/edit";
        }

        // Убедитесь, что ID устанавливается корректно
        user.setId(id);
        us.updateUser(user, selectedRoles);

        return "redirect:/admin";
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable long id) {
        us.deleteUser(id);
        return "redirect:/admin";
    }
}
