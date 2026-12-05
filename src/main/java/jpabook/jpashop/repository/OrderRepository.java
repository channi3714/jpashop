package jpabook.jpashop.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import jpabook.jpashop.domain.Member;
import jpabook.jpashop.domain.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class OrderRepository {

    private final EntityManager em;

    public void save(Order order) {
        em.persist(order);
    }

    public Order findOne(Long id) {
        return em.find(Order.class, id);
    }

    // 요즘은 이 방법 안씀 JPA Criteria 로 동적 쿼리 작성
    public List<Order> findAll(OrderSearch orderSearch) {
        //language=JPAQL
        String jpql = "select o From Order o join o.member m";
        boolean isFirstCondition = true;
        //주문 상태 검색
        if (orderSearch.getOrderStatus() != null) {
            if (isFirstCondition) {
                jpql += " where";
                isFirstCondition = false;
            }
            else {
                jpql += " and";
            }
            jpql += " o.status = :status";
        }
        //회원 이름 검색
        if (StringUtils.hasText(orderSearch.getMemberName())) {
            if (isFirstCondition) {
                jpql += " where";
                isFirstCondition = false;
            }

            else {
                jpql += " and";
            }
            jpql += " m.name like :name";
        }

        TypedQuery<Order> query = em.createQuery(jpql, Order.class)
                .setMaxResults(1000); //최대 1000건
        if (orderSearch.getOrderStatus() != null) {
            query = query.setParameter("status", orderSearch.getOrderStatus());
        }
        if (StringUtils.hasText(orderSearch.getMemberName())) {
            query = query.setParameter("name", orderSearch.getMemberName());
        }
        return query.getResultList();
    }

    public List<Order> findAllByString(OrderSearch orderSearch) {
        //language=JPAQL
        String jpql = "select o From Order o join o.member m";
        boolean isFirstCondition = true;

        //주문 상태 검색
        if (orderSearch.getOrderStatus() != null) {
            if (isFirstCondition) {
                jpql += " where";
                isFirstCondition = false;
            } else {
                jpql += " and";
            }
            jpql += " o.status = :status";
        }
        //회원 이름 검색
        if (StringUtils.hasText(orderSearch.getMemberName())) {
            if (isFirstCondition) {
                jpql += " where";
                isFirstCondition = false;
            } else {
                jpql += " and";
            }
            jpql += " m.name like :name";
        }

        TypedQuery<Order> query = em.createQuery(jpql, Order.class)
                .setMaxResults(1000); //최대 1000건

        if (orderSearch.getOrderStatus() != null) {
            query = query.setParameter("status", orderSearch.getOrderStatus());
        }
        if (StringUtils.hasText(orderSearch.getMemberName())) {
            query = query.setParameter("name", orderSearch.getMemberName());
        }

        return query.getResultList();
    }

    public List<Order> findAllByCriteria(OrderSearch orderSearch) {

        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Order> cq = cb.createQuery(Order.class);
        Root<Order> o = cq.from(Order.class);
        Join<Order, Member> m = o.join("member", JoinType.INNER); //회원과 조인

        List<Predicate> criteria = new ArrayList<>();

        //주문 상태 검색
        if (orderSearch.getOrderStatus() != null) {
            Predicate status = cb.equal(o.get("status"), orderSearch.getOrderStatus());
            criteria.add(status);
        }
        //회원 이름 검색
        if (StringUtils.hasText(orderSearch.getMemberName())) {
            Predicate name =
                    cb.like(m.<String>get("name"), "%" + orderSearch.getMemberName() + "%");
            criteria.add(name);
        }

        cq.where(cb.and(criteria.toArray(new Predicate[criteria.size()])));
        TypedQuery<Order> query = em.createQuery(cq).setMaxResults(1000); //최대 1000건
        return query.getResultList();
    }

    public List<Order> findAllWithMemberDelivery() {  // 이렇게 fetch join을 하면 프록시 객체로 가져오는 것이 아닌 값을 실제로 다 채워서 가져옴.
        return em.createQuery(
                        "select o from Order o" +
                                " join fetch o.member m" +
                                " join fetch o.delivery d", Order.class)
                .getResultList();
    }


    public List<Order> findAllWithItem() {  //Order를 기준으로 페이징 하고 싶지만, 다(N)인 OrderItem을 조인하면 OrderItem이 기준이 되어버리는 문제.
        return em.createQuery(
                        "select distinct o from Order o" +  //distinct를 직접 sql에 넣을 때는 필드값이 다르면 중복 제거가 안되지만, 여기 jpql로 쿼리를 날릴때는 주문 자체에 대한 중복을 제거해주기 때문에 중복을 제거한 버전으로 반환한다.
                                " join fetch o.member m" +
                                " join fetch o.delivery d" +
                                " join fetch o.orderItems oi" +
                                " join fetch oi.item i", Order.class)
                .setFirstResult(1) // 페이징 기능 추가, setFirstResult(1).setMaxResults(100) -> 0을 버리고 1번째 100개 부터 가져옴.
                .setMaxResults(100) // 하지만 실제 날아간 쿼리를 보면 limit 100, offset 1이런 내용이 추가가 안되어있음. -> how? , 1대다 조인을 하는 순간 조인의 기준 자체가 틀어져버림. 리미트 오프셋의 가준이 오더가 아니라 오더 아이템을 기준으로 페이징이 되어버림. 오더가 중간에서 데이터를 못맞춤. 그래서 하이버네이트가 그냥 메모리랙 워닝을 반환 해버림. -> 결론 1대다 페치 조인에서는 페이징을 하면 안된다. 일대다 페치조인이 되어버리는 순간 데이터가 뻥튀기 돼서 데이터베이스 상 페이징이 불가능해짐. 또한, 참고로 컬렉션 패치조인은 하나만 써야함. 두개 부터 경고가남. 이 두개 기준을 잘 기억해 놓을것.
                .getResultList();

    }
    /*
    yaml에서 jpa->properties->hibernate에 default_batch_fetch_size: 100 옵션 추가
     -> 관련된 것들 컬렉션 OrderItem과 Item들을 미리 인쿼리로 100개 날려서 가져옴. 100은 인쿼리를 한번에 가져올 배치 사이즈를 의미함.
    결론 일대다 컬렉션에서는 배치사이즈를 활용해서 인쿼리가 미리 날아가는 방식을(하이버네이트 배치사이즈 or 디테일하게 가려면 엔티티나 컬렉션에 배치 어노테이션 붙이기) 사용하자. V3에서 쿼리 한번이었지만 여기 3.1에서는 쿼리가 3번이 날아가긴함. 장단점이 있음
    V3는 쿼리는 한번이지만 디비에서 조회해보면 다 쪽을 기준으로 데이터가 뻥튀기가 되어버림. 하지만 V3.1은 중복이나 뻥튀기 없이 필요한 데이터만 가져옴.
     컬렉션 페치 조인은 페이징이 불가능 하지만 이 방법은 페이징이 가능하다.
    쿼리 호출 수가 1+N -> 1+1으로 바뀐다. 고민하기 싫으면 그냥 프로젝트 디폴트 설정으로 하이버네이트 배치사이즈를 두고 하자.(이렇게 하는 경우가 많음.)
    그러면 배치 사이즈를 어떻게 하면좋냐. 1000개가 넘어가면 오류 생기는 디비가 있어서 맥스를 1000개로 하고 100~1000개 사이를 권장함.
    그럼 100이랑 1000중에 뭐로? -> 100으로 하면 쿼리가 10번 나가서 시간이 오래걸리지만, 애플리케이션 서버나 디비에 부하가 적음. 조금씩 여러번 나가기 때문
                             -> 1000으로 하면 쿼리가 한번에 나가서 시간은 짧게 걸리지만, 애플리케이션 서버나 디비에 부하가 한번에 빡 옴.
                             결론은 정답은 없음. 써보면서 와스랑 디비가 버티면 크게하고 못버티면 작게하는게 효율적임. 애매하면 그냥 100~500쓰자.
     또한, 메모리는 결국 100이든 1000이든 전체 데이터를 보통 로딩하기 때문에 와스의 입장에서 메모리 사용량은 거의 같음. 고로 Out of Memory가 날 확률은 100이나 1000이나 같음.
    */
    public List<Order> findAllWithMemberDelivery(int offset, int limit) {
     */
        return em.createQuery(
                        "select o from Order o" +
                                " join fetch o.member m" +
                                " join fetch o.delivery d", Order.class)
                .setFirstResult(offset)
                .setMaxResults(limit)
                .getResultList();
    }
}
