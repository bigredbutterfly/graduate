package com.example.service;

import cn.hutool.core.collection.CollUtil;
import com.example.entity.AiChat;
import com.example.mapper.AiChatMapper;
import com.example.mapper.UserMapper;
import com.example.utils.Message;
import com.example.utils.MoonshotAiUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 *  AI聊天的逻辑层
 **/
@Service
@RequiredArgsConstructor
public class AiChatService {

    private final AiChatMapper aiChatMapper;
    private final UserMapper userMapper;

    /**
     * 增
     **/
    public String add(AiChat aiChat) {
        aiChat.setTime(LocalDateTime.now());
        aiChatMapper.insert(aiChat);

        String msg ="";

//       添加给AI的知识库
//       List<Place> placeList = placeMapper.selectAll(null);
//
//       for(int i=0;i<placeList.size();i++){
//           msg += "系统地点名字："+placeList.get(i).getName();
//       }

        msg += "用户的问题是：" + aiChat.getMessage();

        List<Message> messages = CollUtil.newArrayList(
                new Message("system", "laos1"),
                new Message("user", msg)
        );

        AiChat aiChat1 = new AiChat();
        aiChat1.setUserId(aiChat.getUserId());
        String hf = MoonshotAiUtils.chat2("moonshot-v1-8k", messages);
        aiChat1.setMessage(hf);
        aiChat1.setRole("ai");
        aiChat1.setTime(LocalDateTime.now());
        aiChatMapper.insert(aiChat1);
        return MoonshotAiUtils.chat2("moonshot-v1-8k", messages);
    }

    /**
     * 删
     **/
    public void deleteById(Integer id) {
        aiChatMapper.deleteById(id);
    }

    /**
     * 批量删除
     **/
    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            aiChatMapper.deleteById(id);
        }
    }

    /**
     * 改
     **/
    public void updateById(AiChat aiChat) {
        aiChatMapper.updateById(aiChat);
    }

    /**
     * 根据ID查询
     **/
    public AiChat selectById(Integer id) {
        return aiChatMapper.selectById(id);
    }

    /**
     * 查询所有
     **/
    public List<AiChat> selectAll(AiChat aiChat) {
        return aiChatMapper.selectAll(aiChat);
    }

    /**
     * 分页查询
     **/
    public PageInfo<AiChat> selectPage(AiChat aiChat, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<AiChat> list = aiChatMapper.selectAll(aiChat);
        return PageInfo.of(list);
    }

    public String addRag(AiChat aiChat) {
        // 1. 保存用户的提问
        aiChat.setTime(LocalDateTime.now());
        aiChatMapper.insert(aiChat);

        // 2. 准备调用 Python RAG 接口
        String pythonApiUrl = "http://127.0.0.1:5000/ask"; // 确保 Python 服务在这个地址运行
        String aiResponseText = "";

        try {
            // 构建发给 Python 的 JSON 参数
            cn.hutool.json.JSONObject paramObj = cn.hutool.json.JSONUtil.createObj();
            paramObj.set("question", aiChat.getMessage());

            // 使用 Hutool 发送 POST 请求，超时时间设置为 60秒 (防止大模型思考太久断开)
            String responseJson = cn.hutool.http.HttpUtil.post(pythonApiUrl, paramObj.toString(), 60000);

            // 解析 Python 返回的 JSON {"answer": "..."}
            cn.hutool.json.JSONObject resultObj = cn.hutool.json.JSONUtil.parseObj(responseJson);
            aiResponseText = resultObj.getStr("answer");

        } catch (Exception e) {
            e.printStackTrace();
            aiResponseText = "抱歉，知识库服务开小差了，请检查大模型端是否正常启动。";
        }

        // 3. 将大模型的回答保存到数据库
        AiChat aiChat1 = new AiChat();
        aiChat1.setUserId(aiChat.getUserId());
        aiChat1.setMessage(aiResponseText);
        aiChat1.setRole("ai");
        aiChat1.setTime(LocalDateTime.now());
        aiChatMapper.insert(aiChat1);

        return aiResponseText;
    }

}