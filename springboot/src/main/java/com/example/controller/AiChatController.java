package com.example.controller;

import com.example.common.Result;
import com.example.entity.AiChat;
import com.example.service.AiChatService;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
*  AI聊天的控制层
**/
@RestController
@RequiredArgsConstructor
@RequestMapping("/aiChat")
public class AiChatController {

   private final AiChatService aiChatService;

   /**
   * 增
   **/
   @PostMapping("/add")
   public Result add(@RequestBody AiChat aiChat) {
       return Result.success(aiChatService.add(aiChat));
   }

    @PostMapping("/addRag")
    public Result addRag(@RequestBody AiChat aiChat) {
        return Result.success(aiChatService.addRag(aiChat));
    }

   /**
   * 删
   **/
   @DeleteMapping("/delete/{id}")
   public Result deleteById(@PathVariable Integer id) {
       aiChatService.deleteById(id);
       return Result.success();
   }

   /**
   * 批量删除
   **/
   @DeleteMapping("/delete/batch")
   public Result deleteBatch(@RequestBody List<Integer> ids) {
       aiChatService.deleteBatch(ids);
       return Result.success();
   }

   /**
   * 改
   **/
   @PutMapping("/update")
   public Result updateById(@RequestBody AiChat aiChat) {
       aiChatService.updateById(aiChat);
       return Result.success();
   }

   /**
   * 根据ID查询
   **/
   @GetMapping("/selectById/{id}")
   public Result selectById(@PathVariable Integer id) {
       AiChat aiChat = aiChatService.selectById(id);
       return Result.success(aiChat);
   }

   /**
   * 查询所有
   **/
   @GetMapping("/selectAll")
       public Result selectAll(AiChat aiChat ) {
       List<AiChat> list = aiChatService.selectAll(aiChat);
       return Result.success(list);
   }

   /**
   * 分页查询
   **/
   @GetMapping("/selectPage")
   public Result selectPage(AiChat aiChat,
   @RequestParam(defaultValue = "1") Integer pageNum,
   @RequestParam(defaultValue = "10") Integer pageSize) {
   PageInfo<AiChat> page = aiChatService.selectPage(aiChat, pageNum, pageSize);
       return Result.success(page);
   }

}