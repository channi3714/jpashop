package jpabook.jpashop.repository.order.simplequery;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class OrderSimpleQueryRepository {

    private final EntityManager em;

    public List<OrderSimpleQueryDto> findOrderDtos() { //위에 버전(findAllWithMemberDelivery)은 많은 api에서 재사용 가능하지만 이 버전은 필요한거만 가져오기 때문에 다른데서는 재사용이 힘듬. but 조금의 성능 최적화 가능. 하지만 api 스펙이 바뀌면 이거도 바뀌어야함. 화면에 의존하는 형식이 되버림 일종의 trade-off임. -> 사실 데이터 필드 몇개 더 조회하는 것 보다 조인의 횟수가 더 성능에 많은 영향을 미치기 때문에 성능에서 큰 차이는 없음. 위에 방식이 더 실용서있음. 이런식으로 아예 패키지를 order.simplequery아래에 새 디렉터리를 파서 분리하는 방법도 있음 기존 레포지토리와 분리.
        return em.createQuery(
                        "select new jpabook.jpashop.repository.order.simplequery.OrderSimpleQueryDto(o.id, m.name, o.orderDate, o.status, d.address)" +
                                " from Order o" +
                                " join o.member m" +
                                " join o.delivery d", OrderSimpleQueryDto.class)
                .getResultList();

    }
}
