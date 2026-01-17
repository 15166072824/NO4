package com.cl.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.pagination.Pagination;
import com.cl.entity.TongzhifasongjiluEntity;
import com.cl.entity.view.TongzhifasongjiluView;
import java.util.List;
import java.util.Map;

public interface TongzhifasongjiluDao extends BaseMapper<TongzhifasongjiluEntity> {
	
	List<TongzhifasongjiluView> selectListView(Pagination page, Wrapper<TongzhifasongjiluEntity> wrapper);
	
	List<TongzhifasongjiluView> selectListView(Wrapper<TongzhifasongjiluEntity> wrapper);
	
	TongzhifasongjiluView selectView(Wrapper<TongzhifasongjiluEntity> wrapper);
	
	List<Map<String, Object>> selectValue(Map<String, Object> params, Wrapper<TongzhifasongjiluEntity> wrapper);
	
	List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, Wrapper<TongzhifasongjiluEntity> wrapper);
	
	List<Map<String, Object>> selectGroup(Map<String, Object> params, Wrapper<TongzhifasongjiluEntity> wrapper);
}
