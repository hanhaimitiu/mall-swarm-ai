package com.macro.mall.ai.tool;


import com.macro.mall.ai.feginclient.UmsMemberReceiveAddressFeign;
import com.macro.mall.common.api.CommonResult;
import com.macro.mall.model.UmsMemberReceiveAddress;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Component
public class AddressTool {

    private final UmsMemberReceiveAddressFeign umsMemberReceiveAddressFeign;

    public AddressTool(UmsMemberReceiveAddressFeign umsMemberReceiveAddressFeign) {
        this.umsMemberReceiveAddressFeign = umsMemberReceiveAddressFeign;
    }

    // 1. 列表查询：明确「当前用户」，AI 直接对应
    @Tool(name = "listAddress", description = "获取当前用户地址")
    public Map<String, Object> listAddress() {
        System.out.println(">> 开始调用远程订单服务 <<");
        CommonResult<List<UmsMemberReceiveAddress>> orderInfos;
        try {
            // 核心修复：强制同步等待Feign响应（通过Feign配置+代码阻塞）
            // 如果Feign默认是异步，这里通过同步调用方式获取结果
            orderInfos = umsMemberReceiveAddressFeign.list();

            // 验证是否拿到结果
            if (orderInfos == null) {
                System.out.println("警告：远程服务返回地址列表为空");
            } else {
                System.out.println("<< 远程服务响应完成，共获取 " + orderInfos + " 条订单 >>");
            }
        } catch (Exception e) {
            // 异常处理：调用失败时明确返回错误，避免无响应重复调用
            System.err.println("调用地址服务失败：" + e.getMessage());
            Map<String, Object> errorMap = new HashMap<>();
            errorMap.put("code", 500);
            errorMap.put("msg", "获取地址列表失败：" + e.getMessage());
            return errorMap;
        }

        Map<String, Object> map = new HashMap<>();
        map.put("code", 200);
        map.put("data", orderInfos);
        System.out.println("listOrders 调用结束，返回结果：" + map);
        return map;
    }

}