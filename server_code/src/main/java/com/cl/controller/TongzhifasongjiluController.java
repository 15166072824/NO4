package com.cl.controller;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.*;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

import com.cl.utils.ValidatorUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.cl.annotation.IgnoreAuth;
import com.cl.annotation.SysLog;

import com.cl.entity.TongzhifasongjiluEntity;
import com.cl.entity.view.TongzhifasongjiluView;

import com.cl.service.TongzhifasongjiluService;
import com.cl.service.TokenService;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import com.cl.utils.MPUtil;
import com.cl.utils.MapUtils;
import com.cl.utils.CommonUtil;

@RestController
@RequestMapping("/tongzhifasongjilu")
public class TongzhifasongjiluController {
    @Autowired
    private TongzhifasongjiluService tongzhifasongjiluService;

    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,TongzhifasongjiluEntity tongzhifasongjilu,
                                                                                                                                            HttpServletRequest request){
        EntityWrapper<TongzhifasongjiluEntity> ew = new EntityWrapper<TongzhifasongjiluEntity>();
        
        PageUtils page = tongzhifasongjiluService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhifasongjilu), params), params));
        return R.ok().put("data", page);
    }

	@IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,TongzhifasongjiluEntity tongzhifasongjilu,
		HttpServletRequest request){
        EntityWrapper<TongzhifasongjiluEntity> ew = new EntityWrapper<TongzhifasongjiluEntity>();

		PageUtils page = tongzhifasongjiluService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhifasongjilu), params), params));
        return R.ok().put("data", page);
    }

	@RequestMapping("/lists")
    public R list( TongzhifasongjiluEntity tongzhifasongjilu){
       	EntityWrapper<TongzhifasongjiluEntity> ew = new EntityWrapper<TongzhifasongjiluEntity>();
      	ew.allEq(MPUtil.allEQMapPre( tongzhifasongjilu, "tongzhifasongjilu")); 
        return R.ok().put("data", tongzhifasongjiluService.selectListView(ew));
    }

	 @RequestMapping("/query")
    public R query(TongzhifasongjiluEntity tongzhifasongjilu){
        EntityWrapper< TongzhifasongjiluEntity> ew = new EntityWrapper< TongzhifasongjiluEntity>();
 		ew.allEq(MPUtil.allEQMapPre( tongzhifasongjilu, "tongzhifasongjilu")); 
		TongzhifasongjiluView tongzhifasongjiluView =  tongzhifasongjiluService.selectView(ew);
		return R.ok("查询通知发送记录成功").put("data", tongzhifasongjiluView);
    }
	
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        TongzhifasongjiluEntity tongzhifasongjilu = tongzhifasongjiluService.selectById(id);
		tongzhifasongjilu = tongzhifasongjiluService.selectView(new EntityWrapper<TongzhifasongjiluEntity>().eq("id", id));
        return R.ok().put("data", tongzhifasongjilu);
    }

	@IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id){
        TongzhifasongjiluEntity tongzhifasongjilu = tongzhifasongjiluService.selectById(id);
		tongzhifasongjilu = tongzhifasongjiluService.selectView(new EntityWrapper<TongzhifasongjiluEntity>().eq("id", id));
        return R.ok().put("data", tongzhifasongjilu);
    }

    @RequestMapping("/save")
    @SysLog("新增通知发送记录")
    public R save(@RequestBody TongzhifasongjiluEntity tongzhifasongjilu, HttpServletRequest request){
        tongzhifasongjiluService.insert(tongzhifasongjilu);
        return R.ok();
    }
    
    @SysLog("新增通知发送记录")
    @RequestMapping("/add")
    public R add(@RequestBody TongzhifasongjiluEntity tongzhifasongjilu, HttpServletRequest request){
        tongzhifasongjiluService.insert(tongzhifasongjilu);
        return R.ok();
    }

    @RequestMapping("/update")
    @Transactional
    @SysLog("修改通知发送记录")
    public R update(@RequestBody TongzhifasongjiluEntity tongzhifasongjilu, HttpServletRequest request){
        tongzhifasongjiluService.updateById(tongzhifasongjilu);
        return R.ok();
    }

    @RequestMapping("/delete")
    @SysLog("删除通知发送记录")
    public R delete(@RequestBody Long[] ids){
        tongzhifasongjiluService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
    
    @RequestMapping("/retry/{id}")
    @Transactional
    @SysLog("重试发送通知")
    public R retry(@PathVariable("id") Long id){
        TongzhifasongjiluEntity record = tongzhifasongjiluService.selectById(id);
        if(record == null) {
            return R.error("记录不存在");
        }
        if(record.getFasongzhuangtai() == 1) {
            return R.error("该通知已发送成功，无需重试");
        }
        record.setChongcishicishu(record.getChongcishicishu() == null ? 1 : record.getChongcishicishu() + 1);
        record.setChongcishijian(new Date());
        record.setFasongzhuangtai(0);
        record.setShibaiyuanyin(null);
        tongzhifasongjiluService.updateById(record);
        return R.ok("已重新加入发送队列");
    }
    
    @RequestMapping("/process/{id}")
    @Transactional
    @SysLog("处理失败通知")
    public R process(@PathVariable("id") Long id, @RequestParam String chulizhuangtai, @RequestParam String chulibeizhu){
        TongzhifasongjiluEntity record = tongzhifasongjiluService.selectById(id);
        if(record == null) {
            return R.error("记录不存在");
        }
        record.setChulizhuangtai(chulizhuangtai);
        record.setChulibeizhu(chulibeizhu);
        tongzhifasongjiluService.updateById(record);
        return R.ok("处理成功");
    }
}
