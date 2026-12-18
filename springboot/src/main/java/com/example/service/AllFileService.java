package com.example.service;

import cn.hutool.core.util.StrUtil;
import com.example.entity.AllFile;
import com.example.exception.CustomException;
import com.example.mapper.AllFileMapper;
import com.example.utils.DocumentParserUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.time.LocalDateTime;

/**
 * 文件信息的逻辑层
 **/

@Service
@RequiredArgsConstructor
public class AllFileService {

    private final AllFileMapper allFileMapper;

    /**
     * 增
     **/
    public void add(AllFile allFile) {
        allFile.setTime(LocalDateTime.now());
        allFileMapper.insert(allFile);
    }

    /**
     * 删
     **/
    public void deleteById(Integer id) {
        allFileMapper.deleteById(id);
    }

    /**
     * 批量删除
     **/
    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            allFileMapper.deleteById(id);
        }
    }

    /**
     * 改
     **/
    public void updateById(AllFile allFile) {
        allFileMapper.updateById(allFile);
    }

    /**
     * 根据ID查询
     **/
    public AllFile selectById(Integer id) {
        return allFileMapper.selectById(id);
    }

    /**
     * 查询所有
     **/
    public List<AllFile> selectAll(AllFile allFile) {
        return allFileMapper.selectAll(allFile);
    }

    /**
     * 分页查询
     **/
    public PageInfo<AllFile> selectPage(AllFile allFile, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<AllFile> list = allFileMapper.selectAll(allFile);
        return PageInfo.of(list);
    }

    public void parseFile(Integer id) {
        // 1. 查询数据库记录
        AllFile allFile = allFileMapper.selectById(id);
        if (allFile == null || StrUtil.isBlank(allFile.getUrl())) {
            throw new CustomException("400","文件不存在或暂未上传实体文件");
        }

        // 2. 拼接服务器上的真实物理路径
        // 假设 allFile.getUrl() 是 "/files/1697438073596-教案.pdf"
        String fileName = allFile.getUrl().replace("/files/", "");
        String filePath = System.getProperty("user.dir") + "/files/" + fileName;

        // 3. 调用 Tika 提取文本
        String content = DocumentParserUtil.extractText(filePath);

        // 4. 更新数据库状态
        if (StrUtil.isNotBlank(content)) {
            allFile.setContent(content);
            allFile.setStatus("通过"); // 解析成功改变状态
        } else {
            allFile.setStatus("解析失败"); // 可能是纯图片PDF或损坏的文件
        }

        allFileMapper.updateById(allFile);
    }
}