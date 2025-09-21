package com.example.demo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.config.JwtTokenProvider;
import com.example.demo.entity.Task;
import com.example.demo.service.TaskService;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
	
	 private final TaskService taskService;
	    private final JwtTokenProvider jwtTokenProvider;

	    public TaskController(TaskService taskService, JwtTokenProvider jwtTokenProvider) {
	        this.taskService = taskService;
	        this.jwtTokenProvider = jwtTokenProvider;
	    }

	    // ✅ Helper method to validate token
	    private boolean isValidToken(String authHeader) {
	        return authHeader != null && authHeader.startsWith("Bearer ") &&
	                jwtTokenProvider.validateToken(authHeader.substring(7));
	    }

	    @PostMapping
	    public ResponseEntity<?> createTask(@RequestBody Task task,
	                                        @RequestHeader("Authorization") String authHeader) {
	        if (!isValidToken(authHeader)) {
	            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid Token");
	        }
	        return ResponseEntity.ok(taskService.createTask(task));
	    }

	    @GetMapping
	    public ResponseEntity<?> getAllTasks(@RequestHeader("Authorization") String authHeader) {
	        if (!isValidToken(authHeader)) {
	            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid Token");
	        }
	        List<Task> tasks = taskService.getAllTasks();
	        return ResponseEntity.ok(tasks);
	    }

	    @GetMapping("/{id}")
	    public ResponseEntity<?> getTaskById(@PathVariable Long id,
	                                         @RequestHeader("Authorization") String authHeader) {
	        if (!isValidToken(authHeader)) {
	            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid Token");
	        }
	        return taskService.getTaskById(id)
	                .map(ResponseEntity::ok)
	                .orElse(ResponseEntity.notFound().build());
	    }

	    @PutMapping("/{id}")
	    public ResponseEntity<?> updateTask(@PathVariable Long id,
	                                        @RequestBody Task task,
	                                        @RequestHeader("Authorization") String authHeader) {
	        if (!isValidToken(authHeader)) {
	            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid Token");
	        }
	        return ResponseEntity.ok(taskService.updateTask(id, task));
	    }

	    @DeleteMapping("/{id}")
	    public ResponseEntity<?> deleteTask(@PathVariable Long id,
	                                        @RequestHeader("Authorization") String authHeader) {
	        if (!isValidToken(authHeader)) {
	            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid Token");
	        }
	        taskService.deleteTask(id);
	        return ResponseEntity.ok("Task deleted successfully");
	    }
}
