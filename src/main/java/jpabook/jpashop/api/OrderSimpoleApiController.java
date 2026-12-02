package jpabook.jpashop.api;

import jpabook.jpashop.domain.Order;
import jpabook.jpashop.repository.OrderRepository;
import jpabook.jpashop.repository.OrderSearch;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/*
    xToOne
    Order
    Order->Member
    Order->Delivery
 */
@RestController
@RequiredArgsConstructor
public class OrderSimpoleApiController {

    private final OrderRepository orderRepository;

    @GetMapping("/api/v1/simple-orders")
    public List<Order> ordersV1() {  //이렇게 하면 오더메 멤버가 있고 멤버에 오더가 있기 때문에 무한 루프에 빠짐.
        List<Order> all = orderRepository.findAllByString(new OrderSearch());
        return all;
    }
}
