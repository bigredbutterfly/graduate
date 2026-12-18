package com.example.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;
/**
*  文件信息的实体类
**/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AllFile implements Serializable {

    private static final long serialVersionUID = 1L;

    //主键
    private Integer id;
    //教师主键
    private Integer teaId;
    //文件名称
    private String name;
    //业务分类
    private String type;
    //文件格式
    private String format;
    //下载地址
    private String url;
    //上传时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime time;
    //向量状态
    private String status;
    //解析内容
    private String content;

    //关联字段
    //教师主键名
    private String teaName;

}