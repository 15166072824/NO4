package com.cl.service;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.IService;
import com.cl.utils.PageUtils;
import com.cl.entity.TongzhifasongjiluEntity;
import com.cl.entity.view.TongzhifasongjiluView;
import java.util.List;
import java.util.Map;

public interface TongzhifasongjiluService extends IService<TongzhifasongjiluEntity> {
	
    PageUtils queryPage(Map<String, Object> params);
    
    PageUtils queryPage(Map<String, Object> params, Wrapper<TongzhifasongjiluEntity> wrapper);
    
   	List<TongzhifasongjiluView> selectListView(Wrapper<TongzhifasongjiluEntity> wrapper);
    
   	TongzhifasongjiluView selectView(Wrapper<TongzhifasongjiluEntity> wrapper);
    
    List<Map<String, Object>> selectValue(Map<String, Object> params, Wrapper<TongzhifasongjiluEntity> wrapper);
    
    List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, Wrapper<TongzhifasongjiluEntity> wrapper);
    
    List<Map<String, Object>> selectGroup(Map<String, Object> params, Wrapper<TongzhifasongjiluEntity> wrapper);
}
