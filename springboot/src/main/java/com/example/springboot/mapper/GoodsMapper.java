package com.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.springboot.entity.Goods;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface GoodsMapper extends BaseMapper<Goods> {

    @Update("update goods set store = store - #{nums}, sales = sales + #{nums} where id = #{goodsId} and store >= #{nums}")
    int deductStock(@Param("goodsId") Integer goodsId, @Param("nums") Integer nums);
}
