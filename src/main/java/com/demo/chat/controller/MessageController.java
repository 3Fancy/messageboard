package com.demo.chat.controller;
import com.demo.chat.common.Result;
import com.demo.chat.common.TokenUtil;
import com.demo.chat.dto.MessageDTO;
import com.demo.chat.entity.Message;
import com.demo.chat.service.impl.MessageServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/message")
@Slf4j
public class MessageController {
    private final MessageServiceImpl messageService;

    public MessageController(MessageServiceImpl messageService) {
        this.messageService = messageService;
    }

    /**
     * 查：登录用户可查全部
     */
    @GetMapping
    public Result<List<Message>> list() {
        return Result.ok(messageService.listAll());
    }

    /**
     * 发布：author 从 token 取，不信前端
     */
    @PostMapping
    public Result<Message> create(@Valid @RequestBody MessageDTO dto) {
        String name = TokenUtil.parse(dto.getToken());
        if (name == null) {
            return Result.fail(401, "请先登录再留言");
        }
        Message msg = new Message();
        msg.setContent(dto.getContent());
        msg.setParentId(null);
        msg.setName(name);        // ← 原来是 setAuthor，改成 setName
        return Result.ok("发布成功", messageService.create(msg));
    }

    @GetMapping("/{id}")
    public Result<Message> get(@PathVariable Long id) {
        Message msg = messageService.getById(id);
        return msg != null ? Result.ok(msg) : Result.fail(404, "留言不存在");
    }

    @Valid
    // 发回复：parentId 来自前端，author 从 token 取
    @PostMapping("/reply")
    public Result<Message> reply(@RequestBody MessageDTO dto) {
        String name = TokenUtil.parse(dto.getToken());
        if (name == null) return Result.fail(401, "请先登录");
        if (dto.getParentId() == null) return Result.fail(400, "缺少 parentId");

        Message m = new Message();
        m.setContent(dto.getContent());
        m.setName(name);
        m.setParentId(dto.getParentId());   // ← 关键：指向父留言
        return Result.ok("回复成功", messageService.create(m));
    }
    @Valid
    // 查单条 / 修改 / 删除 同理，返回类型换成 Result
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody MessageDTO dto) {
        String user = TokenUtil.parse(dto.getToken());   // ← user，不是 username
        if (user == null) {
            return Result.fail(401, "请先登录");
        }
        Message msg = new Message();
        msg.setContent(dto.getContent());
        boolean ok = messageService.modify(id, msg, user);
        return ok ? Result.ok("修改成功", null) : Result.fail(403, "留言不存在或非本人");
    }
    // ★ 新增：分页查询（必须放在 /{id} 前面）
    @GetMapping("/page")
    public Result<Map<String, Object>> page(
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize) {
        return Result.ok(messageService.listByPage(pageNum, pageSize));
    }
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id, @RequestBody(required = false) MessageDTO dto) {
        if (dto == null || dto.getToken() == null) {
            return Result.fail(401, "请先登录");
        }
        String user = TokenUtil.parse(dto.getToken());   // ← user
        if (user == null) {
            return Result.fail(401, "登录已过期");
        }
        boolean ok = messageService.remove(id, user);
        return ok ? Result.ok("删除成功", null) : Result.fail(403, "删除失败");
    }
}