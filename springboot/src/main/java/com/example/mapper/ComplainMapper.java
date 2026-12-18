package com.example.mapper;

import com.example.entity.Complain;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 操作complain相关数据接口
 */
public interface ComplainMapper {

    /**
     * 新增
     */
    int insert(Complain complain);

    /**
     * 删除
     */
    int deleteById(Integer id);

    /**
     * 修改
     */
    int updateById(Complain complain);

    /**
     * 根据ID查询
     */
    Complain selectById(Integer id);

    /**
     * 查询所有
     */
    List<Complain> selectAll(Complain complain);

    List<Integer> selectNum();

    @Select("SELECT COUNT(*) FROM complain WHERE status IN ('处理中', '待处理') AND what_question = '平台';")
    int selectNum0();
    @Select("SELECT COUNT(*) FROM complain WHERE status IN ('处理中', '待处理','处理完毕') AND what_question = '平台';")
    int selectNum1();
    @Select("SELECT COUNT(*) FROM complain WHERE status IN ('处理中', '待处理') AND what_question = '用户'")
    int selectNum2();
    @Select("SELECT COUNT(*) FROM complain WHERE status IN ('处理中', '待处理','处理完毕') AND what_question = '用户'")
    int selectNum3();
    @Select("SELECT COUNT(*) FROM complain WHERE status IN ('处理中', '待处理') AND what_question = '卖家'")
    int selectNum4();
    @Select("SELECT COUNT(*) FROM complain WHERE status IN ('处理中', '待处理','处理完毕') AND what_question = '卖家'")
    int selectNum5();
    @Select("SELECT COUNT(*) FROM complain WHERE status IN ('处理中', '待处理');")
    int selectNum6();
}
