package com.course.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.course.request.RoleRequest;
import com.course.service.iface.IRoleService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/roles")
public class RoleController {
	@Autowired
	private IRoleService roleService;
	
	@GetMapping
    public ResponseEntity<?> getAll(
            @RequestParam(name = "roleName", required = false) String roleName,
            Pageable pageable) {
        return ResponseEntity.ok(roleService.findAll(pageable, roleName)); 
    }
	
	@GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(roleService.findById(id));
    }
    
    @PostMapping
    public ResponseEntity<?> create(@RequestBody @Valid RoleRequest req) {
        return ResponseEntity.ok(roleService.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable("id") Integer id, @RequestBody @Valid RoleRequest req) {
        return ResponseEntity.ok(roleService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRole(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(roleService.delete(id));
    }
}
