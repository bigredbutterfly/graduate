package com.example.controller;

import com.example.common.Result;
import com.example.entity.Complain;
import com.example.service.ComplainService;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 评论表前端操作接口
 **/
@RestController
@RequestMapping("/complain")
public class ComplainController {

    @Resource
    private ComplainService complainService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody Complain complain) {
        complainService.add(complain);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        complainService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除
     */
    @DeleteMapping("/delete/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        complainService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody Complain complain) {
        complainService.updateById(complain);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Complain complain = complainService.selectById(id);
        return Result.success(complain);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(Complain complain) {
        List<Complain> list = complainService.selectAll(complain);
        return Result.success(list);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectNum")
    public Result selectNum() {
        int[] dataList = complainService.selectNum();
        return Result.success(dataList);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(Complain complain,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Complain> page = complainService.selectPage(complain, pageNum, pageSize);
        return Result.success(page);
    }

}
