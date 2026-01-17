package com.cl.entity;

import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.lang.reflect.InvocationTargetException;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.beanutils.BeanUtils;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.enums.FieldFill;
import com.baomidou.mybatisplus.enums.IdType;


@TableName("tongzhifasongjilu")
public class TongzhifasongjiluEntity<T> implements Serializable {
	private static final long serialVersionUID = 1L;


	public TongzhifasongjiluEntity() {
		
	}
	
	public TongzhifasongjiluEntity(T t) {
		try {
			BeanUtils.copyProperties(this, t);
		} catch (IllegalAccessException | InvocationTargetException e) {
			e.printStackTrace();
		}
	}
	
	@TableId(type = IdType.AUTO)
	private Long id;
	
	private String jilubianhao;
	
	private Long yuyueid;
	
	private String yuyuebianhao;
	
	private String zhanghao;
	
	private String shouji;
	
	private String tongzhiqudao;
	
	private String tongzhileixing;
	
	private String tongzhineirong;
	
	private Integer fasongzhuangtai;
	
	private Integer chongcishicishu;
	
	private String shibaiyuanyin;
	
	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat 		
	private Date fasongshijian;
	
	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat 		
	private Date chongcishijian;
	
	private String chulizhuangtai;
	
	private String chulibeizhu;
	
	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date addtime;

	public Date getAddtime() {
		return addtime;
	}
	public void setAddtime(Date addtime) {
		this.addtime = addtime;
	}
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}
	public String getJilubianhao() {
		return jilubianhao;
	}
	public void setJilubianhao(String jilubianhao) {
		this.jilubianhao = jilubianhao;
	}
	public Long getYuyueid() {
		return yuyueid;
	}
	public void setYuyueid(Long yuyueid) {
		this.yuyueid = yuyueid;
	}
	public String getYuyuebianhao() {
		return yuyuebianhao;
	}
	public void setYuyuebianhao(String yuyuebianhao) {
		this.yuyuebianhao = yuyuebianhao;
	}
	public String getZhanghao() {
		return zhanghao;
	}
	public void setZhanghao(String zhanghao) {
		this.zhanghao = zhanghao;
	}
	public String getShouji() {
		return shouji;
	}
	public void setShouji(String shouji) {
		this.shouji = shouji;
	}
	public String getTongzhiqudao() {
		return tongzhiqudao;
	}
	public void setTongzhiqudao(String tongzhiqudao) {
		this.tongzhiqudao = tongzhiqudao;
	}
	public String getTongzhileixing() {
		return tongzhileixing;
	}
	public void setTongzhileixing(String tongzhileixing) {
		this.tongzhileixing = tongzhileixing;
	}
	public String getTongzhineirong() {
		return tongzhineirong;
	}
	public void setTongzhineirong(String tongzhineirong) {
		this.tongzhineirong = tongzhineirong;
	}
	public Integer getFasongzhuangtai() {
		return fasongzhuangtai;
	}
	public void setFasongzhuangtai(Integer fasongzhuangtai) {
		this.fasongzhuangtai = fasongzhuangtai;
	}
	public Integer getChongcishicishu() {
		return chongcishicishu;
	}
	public void setChongcishicishu(Integer chongcishicishu) {
		this.chongcishicishu = chongcishicishu;
	}
	public String getShibaiyuanyin() {
		return shibaiyuanyin;
	}
	public void setShibaiyuanyin(String shibaiyuanyin) {
		this.shibaiyuanyin = shibaiyuanyin;
	}
	public Date getFasongshijian() {
		return fasongshijian;
	}
	public void setFasongshijian(Date fasongshijian) {
		this.fasongshijian = fasongshijian;
	}
	public Date getChongcishijian() {
		return chongcishijian;
	}
	public void setChongcishijian(Date chongcishijian) {
		this.chongcishijian = chongcishijian;
	}
	public String getChulizhuangtai() {
		return chulizhuangtai;
	}
	public void setChulizhuangtai(String chulizhuangtai) {
		this.chulizhuangtai = chulizhuangtai;
	}
	public String getChulibeizhu() {
		return chulibeizhu;
	}
	public void setChulibeizhu(String chulibeizhu) {
		this.chulibeizhu = chulibeizhu;
	}
}
