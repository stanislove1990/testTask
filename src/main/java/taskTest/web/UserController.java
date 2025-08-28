package taskTest.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import taskTest.dto.UserRequest;
import taskTest.dto.UserResponse;
import taskTest.service.UserService;

import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/createNewUser")
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserRequest request) {
        UserResponse response = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/users")
    public ResponseEntity<UserResponse> getUser(@RequestParam UUID userID) {
        UserResponse response = userService.getUserById(userID);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/userDetailsUpdate")
    public ResponseEntity<UserResponse> updateUser(
            @RequestParam UUID userID,
            @Valid @RequestBody UserRequest request) {
        UserResponse response = userService.updateUser(userID, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/users")
    public ResponseEntity<Void> deleteUser(@RequestParam UUID userID) {
        userService.deleteUser(userID);
        return ResponseEntity.noContent().build();
    }
}