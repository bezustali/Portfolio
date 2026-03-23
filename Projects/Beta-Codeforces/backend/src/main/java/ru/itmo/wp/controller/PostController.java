package ru.itmo.wp.controller;

import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.itmo.wp.domain.Post;
import ru.itmo.wp.exception.NotFoundException;
import ru.itmo.wp.exception.ValidationException;
import ru.itmo.wp.service.PostService;
import ru.itmo.wp.service.UserService;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.util.List;


@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api")
public class PostController {
    private static final long NOT_EXIST_ID = -1;
    private final PostService postService;
    private final UserService userService;

    public PostController(PostService postService, UserService userService) {
        this.postService = postService;
        this.userService = userService;
    }

    @GetMapping("/posts")
    public List<Post> getAllPosts() {
        return postService.findAll();
    }

    @PostMapping("/posts")
    public Post createPost(@Valid @RequestBody Post post, BindingResult bindingResult, HttpSession session) {
        if (bindingResult.hasErrors()) {
            throw new ValidationException(bindingResult);
        }
        userService.writePost(post.getUser(), post);
        return post;
    }

    @GetMapping("/post/{id}")
    public Post getPost(@PathVariable String id) {
        long postId;
        try {
            postId = Long.parseLong(id);
        } catch (NumberFormatException e) {
            postId = NOT_EXIST_ID;
        }
        Post post = postService.findById(postId);
        if (post == null) {
            throw new NotFoundException("No such user.");
        }
        return post;
    }
}
