package com.example.springboot.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.entity.Goods;
import com.example.springboot.entity.Orders;
import com.example.springboot.entity.User;
import com.example.springboot.exception.ServiceException;
import com.example.springboot.mapper.GoodsMapper;
import com.example.springboot.mapper.OrdersMapper;
import com.example.springboot.mapper.UserMapper;
import com.example.springboot.service.IOrdersService;
import com.example.springboot.utils.TokenUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class OrdersServiceImpl implements IOrdersService {

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(Orders orders) {
        User currentUser = TokenUtils.getCurrentUser();
        if (currentUser == null) {
            throw new ServiceException("401", "请先登录");
        }

        Goods goods = goodsMapper.selectById(orders.getGoodsId());
        if (goods == null) {
            throw new ServiceException("201", "商品不存在");
        }
        if (orders.getNums() == null || orders.getNums() <= 0) {
            throw new ServiceException("201", "购买数量不合法");
        }

        int updated = goodsMapper.deductStock(orders.getGoodsId(), orders.getNums());
        if (updated == 0) {
            throw new ServiceException("201", goods.getName() + "商品库存不足");
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmssSSS");
        orders.setName(goods.getName());
        orders.setPrice(goods.getPrice() * orders.getNums());
        orders.setUserId(currentUser.getId());
        orders.setUserName(currentUser.getName());
        orders.setUserPhone(currentUser.getPhone());
        orders.setUserAddress(currentUser.getAddress());
        orders.setOrderNo(sdf.format(new Date()));
        orders.setTime(DateUtil.now());
        orders.setState("待付款");
        ordersMapper.insert(orders);
    }

    @Override
    public void update(Orders orders) {
        ordersMapper.updateById(orders);
    }

    @Override
    public void remove(Integer id) {
        ordersMapper.deleteById(id);
    }

    @Override
    public List<Orders> selectAll() {
        return ordersMapper.selectList(null);
    }

    @Override
    public Orders selectById(Integer id) {
        return ordersMapper.selectById(id);
    }

    @Override
    public IPage<Orders> selectPage(Integer pageNum, Integer pageSize, String name, String orderNo) {
        Page<Orders> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<Orders> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StrUtil.isNotBlank(name), Orders::getName, name);
        queryWrapper.like(StrUtil.isNotBlank(orderNo), Orders::getOrderNo, orderNo);

        User currentUser = TokenUtils.getCurrentUser();
        if (currentUser == null) {
            throw new ServiceException("401", "请先登录");
        }
        if ("USER".equals(currentUser.getRole())) {
            queryWrapper.eq(Orders::getUserId, currentUser.getId());
        }

        Page<Orders> ordersPage = ordersMapper.selectPage(page, queryWrapper);
        ordersPage.getRecords().forEach(orders -> {
            orders.setGoods(goodsMapper.selectById(orders.getGoodsId()));
            orders.setUser(userMapper.selectById(orders.getUserId()));
        });
        return ordersPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pay(Orders orders) {
        User user = userMapper.selectById(orders.getUserId());
        if (user == null) {
            throw new ServiceException("201", "用户不存在");
        }
        if (user.getAccount() == null || user.getAccount() < orders.getPrice()) {
            throw new ServiceException("201", "余额不足，请充值");
        }

        orders.setState("已支付");
        ordersMapper.updateById(orders);

        user.setAccount(user.getAccount() - orders.getPrice());
        userMapper.updateById(user);
    }
}
