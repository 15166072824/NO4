package com.cl.entity.view;

import com.cl.entity.TongzhifasongjiluEntity;

import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableName;
import org.apache.commons.beanutils.BeanUtils;

import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;

@TableName("tongzhifasongjilu")
public class TongzhifasongjiluView extends TongzhifasongjiluEntity<TongzhifasongjiluEntity> implements Serializable {
	private static final long serialVersionUID = 1L;

	public TongzhifasongjiluView() {
	}

	public TongzhifasongjiluView(TongzhifasongjiluEntity entity) {
		try {
			BeanUtils.copyProperties(this, entity);
		} catch (IllegalAccessException | InvocationTargetException e) {
			e.printStackTrace();
		}
	}
}
