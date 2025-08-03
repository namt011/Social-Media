package com.example.Web_Social.Controller;

import com.example.Web_Social.DTO.Users.responseUserDTO;
import com.example.Web_Social.Entity.Users;
import com.example.Web_Social.Service.User.UsersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UsersController {

    @Autowired
    private UsersService usersService;


    @GetMapping("/{id}")
    public ResponseEntity<responseUserDTO> getUserById(@PathVariable Long id) {
        Optional<responseUserDTO> user = usersService.getUserById(id);
        return user.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/search/name")
    public ResponseEntity<Page<responseUserDTO>> searchUsersByName(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("userLastName"));
        return ResponseEntity.ok(usersService.searchUsersByName(query, pageable));
    }

//    @PostMapping
//    public Users createUser(@RequestBody Users user) {
//        return usersService.createUser(user);
//    }

    @PutMapping("/{id}")
    public ResponseEntity<Users> updateUser(@PathVariable Long id, @RequestBody Users user) {
        Users updatedUser = usersService.updateUser(id, user);
        if (updatedUser != null) {
            return ResponseEntity.ok(updatedUser);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
//
//    @DeleteMapping("/{id}")
//    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
//        usersService.deleteUser(id);
//        return ResponseEntity.noContent().build();
//    }
}
