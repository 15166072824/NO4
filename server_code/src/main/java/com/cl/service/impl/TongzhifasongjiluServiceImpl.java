package com.cl.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.cl.utils.PageUtils;
import com.cl.utils.Query;


import com.cl.dao.TongzhifasongjiluDao;
import com.cl.entity.TongzhifasongjiluEntity;
import com.cl.service.TongzhifasongjiluService;
import com.cl.entity.view.TongzhifasongjiluView;

@Service("tongzhifasongjiluService")
public class TongzhifasongjiluServiceImpl extends ServiceImpl<TongzhifasongjiluDao, TongzhifasongjiluEntity> implements TongzhifasongjiluService {

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<TongzhifasongjiluEntity> page = this.selectPage(
                new Query<TongzhifasongjiluEntity>(params).getPage(),
                new EntityWrapper<TongzhifasongjiluEntity>()
        );
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, Wrapper<TongzhifasongjiluEntity> wrapper) {
		  Page<TongzhifasongjiluView> page =new Query<TongzhifasongjiluView>(params).getPage();
	        page.setRecords(baseMapper.selectListView(page,wrapper));
	    	PageUtils pageUtil = new PageUtils(page);
	    	return pageUtil;
 	}
    
	@Override
	public List<TongzhifasongjiluView> selectListView(Wrapper<TongzhifasongjiluEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public TongzhifasongjiluView selectView(Wrapper<TongzhifasongjiluEntity> wrapper) {
		return baseMapper.selectView(wrapper);
	}

    @Override
    public List<Map<String, Object>> selectValue(Map<String, Object> params, Wrapper<TongzhifasongjiluEntity> wrapper) {
        return baseMapper.selectValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, Wrapper<TongzhifasongjiluEntity> wrapper) {
        return baseMapper.selectTimeStatValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectGroup(Map<String, Object> params, Wrapper<TongzhifasongjiluEntity> wrapper) {
        return baseMapper.selectGroup(params, wrapper);
    }
}
