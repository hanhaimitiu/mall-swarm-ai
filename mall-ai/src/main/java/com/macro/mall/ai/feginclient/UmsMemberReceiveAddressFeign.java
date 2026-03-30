package com.macro.mall.ai.feginclient;

import com.macro.mall.common.api.CommonResult;
import com.macro.mall.model.UmsMemberReceiveAddress;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 会员收货地址 Feign 远程调用接口
 * 对应 UmsMemberReceiveAddressController
 */
@FeignClient(name = "mall-portal", path = "/member/address") // 请替换为你的真实服务名 + 基础路径
public interface UmsMemberReceiveAddressFeign {

    /**
     * 添加收货地址
     */
    @PostMapping("/add")
    CommonResult add(@RequestBody UmsMemberReceiveAddress address);

    /**
     * 删除收货地址
     */
    @PostMapping("/delete/{id}")
    CommonResult delete(@PathVariable Long id);

    /**
     * 修改收货地址
     */
    @PostMapping("/update/{id}")
    CommonResult update(@PathVariable Long id, @RequestBody UmsMemberReceiveAddress address);

    /**
     * 显示所有收货地址
     */
    @GetMapping("/list")
    CommonResult<List<UmsMemberReceiveAddress>> list();

    /**
     * 获取收货地址详情
     */
    @GetMapping("/{id}")
    CommonResult<UmsMemberReceiveAddress> getItem(@PathVariable Long id);
}