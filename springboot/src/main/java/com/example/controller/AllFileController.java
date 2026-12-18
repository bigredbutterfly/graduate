package com.example.controller;

import com.example.common.Result;
import com.example.entity.AllFile;
import com.example.service.AllFileService;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.HashMap;

/**
 * 文件信息的控制层
 **/
@RestController
@RequiredArgsConstructor
@RequestMapping("/allFile")
public class AllFileController {

    private final AllFileService allFileService;

    /**
     * 增
     **/
    @PostMapping("/add")
    public Result add(@RequestBody AllFile allFile) {
        allFileService.add(allFile);
        return Result.success();
    }

    /**
     * 删
     **/
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        allFileService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除
     **/
    @DeleteMapping("/delete/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        allFileService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 改
     **/
    @PutMapping("/update")
    public Result updateById(@RequestBody AllFile allFile) {
        allFileService.updateById(allFile);
        return Result.success();
    }

    /**
     * 根据ID查询
     **/
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        AllFile allFile = allFileService.selectById(id);
        return Result.success(allFile);
    }

    /**
     * 查询所有
     **/
    @GetMapping("/selectAll")
    public Result selectAll(AllFile allFile) {
        List<AllFile> list = allFileService.selectAll(allFile);
        return Result.success(list);
    }

    /**
     * 分页查询
     **/
    @GetMapping("/selectPage")
    public Result selectPage(AllFile allFile,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<AllFile> page = allFileService.selectPage(allFile, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 数量统计
     **/
    @GetMapping("/echartTime")
    public Result echartTime() {
        List<AllFile> list = allFileService.selectAll(null);
        HashMap<String, Integer> map = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (AllFile allFile : list) {
            LocalDateTime dateTime = LocalDateTime.parse(String.valueOf(allFile.getTime()), formatter);
            String dateStr = dateTime.toLocalDate().toString();
            map.put(dateStr, map.getOrDefault(dateStr, 0) + 1);
        }
        return Result.success(map);
    }

    /**
     * 状态统计
     **/
    @GetMapping("/echartStatus")
    public Result echartStatus() {
        List<AllFile> list = allFileService.selectAll(null);
        HashMap<String, Integer> map = new HashMap<>();
        for (AllFile allFile : list) {
            String status = allFile.getStatus();
            map.put(allFile.getStatus(), map.getOrDefault(status, 0) + 1);
        }
        return Result.success(map);
    }

    /**
     * 文件解析
     */
    @PostMapping("/parse/{id}")
    public Result parseFile(@PathVariable Integer id) {
        allFileService.parseFile(id);
        return Result.success("解析完成");
    }

    /**
     * 触发大模型全量训练 (调用 Python /admin/train)
     */
    @PostMapping("/trainRag")
    public Result trainRag() {
        String pythonApiUrl = "http://127.0.0.1:5000/admin/train";
        try {
            // 发送空 POST 请求，超时设置 60秒
            String responseJson = cn.hutool.http.HttpUtil.post(pythonApiUrl, "", 60000);
            cn.hutool.json.JSONObject resultObj = cn.hutool.json.JSONUtil.parseObj(responseJson);

            if ("success".equals(resultObj.getStr("status"))) {
                String msg = "训练成功！处理文件数：" + resultObj.getInt("files_processed") +
                        "，切片数：" + resultObj.getInt("total_chunks");
                return Result.success(msg);
            } else {
                return Result.error("500", resultObj.getStr("message"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("500", "调用Python训练接口失败，请检查RAG服务是否启动。");
        }
    }

    /**
     * 单文件推送到大模型增量学习 (调用 Python /admin/push)
     */
    @PostMapping("/pushRag/{id}")
    public Result pushRag(@PathVariable Integer id) {
        // 先从数据库查出这个文件，获取它的标题和解析内容
        AllFile allFile = allFileService.selectById(id);
        if (allFile == null || allFile.getContent() == null || allFile.getContent().trim().isEmpty()) {
            return Result.error("500", "该文件尚未解析出有效内容，无法推送给大模型！");
        }

        String pythonApiUrl = "http://127.0.0.1:5000/admin/push";
        try {
            // 组装传给 Python 的 JSON
            cn.hutool.json.JSONObject paramObj = cn.hutool.json.JSONUtil.createObj();
            paramObj.set("title", allFile.getName());
            paramObj.set("content", allFile.getContent());

            String responseJson = cn.hutool.http.HttpUtil.post(pythonApiUrl, paramObj.toString(), 60000);
            cn.hutool.json.JSONObject resultObj = cn.hutool.json.JSONUtil.parseObj(responseJson);

            if ("success".equals(resultObj.getStr("status"))) {
                return Result.success("增量推送成功！新增切片数：" + resultObj.getInt("chunks_added"));
            } else {
                return Result.error("500", "推送失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("500", "调用Python推送接口失败，请检查RAG服务是否启动。");
        }
    }
}