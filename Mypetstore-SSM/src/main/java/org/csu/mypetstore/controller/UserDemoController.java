package org.csu.mypetstore.controller;

import org.csu.mypetstore.dto.UserReadResult;
import org.csu.mypetstore.service.UserService;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

/**
 * dev 环境专用的用户读取演示接口，仅演示 Service → Controller 的返回值映射，
 * 包括 JSON 接口（@ResponseBody）和 Thymeleaf 页面渲染（视图名）两种出参方式，
 * 不涉及登录、Session 等业务功能。
 */
@Controller
@Profile("dev")
public class UserDemoController {

    private final UserService userService;

    public UserDemoController(UserService userService) {
        this.userService = userService;
    }

    /**
     * GET /demo/user?username=alice
     * 存在：200 + UserReadResult JSON；不存在：404 空体。
     * 其他异常（如数据库不可用）不在这里降级为 404，交给全局异常处理返回 5xx。
     */
    @GetMapping(value = "/demo/user", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ResponseEntity<UserReadResult> getUser(
            @RequestParam(name = "username", defaultValue = "alice") String username) {
        Optional<UserReadResult> result = userService.findByUsername(username);
        return result.map(ResponseEntity::ok)
                     .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    /**
     * GET /demo/user/page?username=alice
     * 复用同一个 UserService.findByUsername 查询，不做重复的数据库访问。
     * 不存在：抛 ResponseStatusException(404)，交给 Spring 默认异常处理返回 404 状态；
     * 存在：把 message 和 user 放入 Model，返回视图名 demo/user，由 Thymeleaf 渲染页面。
     * 该方法不加 @ResponseBody，返回值会被当作视图名解析，而不是响应体内容。
     */
    @GetMapping("/demo/user/page")
    public String userPage(
            @RequestParam(name = "username", defaultValue = "alice") String username,
            Model model) {
        Optional<UserReadResult> result = userService.findByUsername(username);
        if (result.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "用户不存在: " + username);
        }
        model.addAttribute("message", "Thymeleaf初始化成功！");
        model.addAttribute("username", username);
        model.addAttribute("user", result.get());
        return "demo/user";
    }
}
