package com.example.uwowgo.service;

import com.example.uwowgo.common.PageResult;
import com.example.uwowgo.dto.OrderDto;
import com.example.uwowgo.dto.ShipmentDto;
import com.example.uwowgo.vo.OrderVo;

public interface OrderService {
    OrderVo.OrderDetail createOrderFromCart(OrderDto.CreateFromCartRequest request);

    PageResult<OrderVo.OrderListItem> getUserOrders(Long userId, String orderStatus, int page, int size);

    PageResult<OrderVo.OrderListItem> getAdminOrders(String keyword, String orderStatus, String paymentStatus, int page, int size);

    OrderVo.OrderDetail getOrderDetail(Long id);

    OrderVo.OrderDetail cancelOrder(Long id, Long operatorId, String operatorType);

    OrderVo.OrderDetail updateOrderStatus(Long id, String orderStatus, Long operatorId, String operatorType);

    OrderVo.OrderDetail shipOrder(Long id, ShipmentDto.ShipRequest request, Long operatorId, String operatorType);
}
