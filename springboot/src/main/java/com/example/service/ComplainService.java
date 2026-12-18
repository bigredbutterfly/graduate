package com.example.service;

import com.example.common.enums.RoleEnum;
import com.example.entity.Account;
import com.example.entity.Complain;
import com.example.mapper.ComplainMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 评论表业务处理
 **/
@Service
public class ComplainService {

    @Resource
    private ComplainMapper complainMapper;

    /**
     * 新增
     */
    public void add(Complain complain) {
        complain.setUserId(TokenUtils.getCurrentUser().getId());
        complain.setStatus("待处理");
        complainMapper.insert(complain);
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        complainMapper.deleteById(id);
    }

    /**
     * 批量删除
     */
    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            complainMapper.deleteById(id);
        }
    }

    /**
     * 修改
     */
    public void updateById(Complain complain) {
        complainMapper.updateById(complain);
    }

    /**
     * 根据ID查询
     */
    public Complain selectById(Integer id) {
        return complainMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Complain> selectAll(Complain complain) {
        Account account = TokenUtils.getCurrentUser();
        if(account.getRole().equals(RoleEnum.USER.name())){
            complain.setUserId(TokenUtils.getCurrentUser().getId());
        }
        return complainMapper.selectAll(complain);
    }

    /**
     * 分页查询
     */
    public PageInfo<Complain> selectPage(Complain complain, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Complain> list = complainMapper.selectAll(complain);
        return PageInfo.of(list);
    }

    public int[] selectNum() {
        int[] dataList = new int[7];
        dataList[0] = complainMapper.selectNum0();
        dataList[1] = complainMapper.selectNum1();
        dataList[2] = complainMapper.selectNum2();
        dataList[3] = complainMapper.selectNum3();
        dataList[4] = complainMapper.selectNum4();
        dataList[5] = complainMapper.selectNum5();
        dataList[6] = complainMapper.selectNum6();
        return dataList;
    }
}
