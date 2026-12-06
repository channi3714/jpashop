package jpabook.jpashop.service.query;

import org.springframework.transaction.annotation.Transactional;

@Transactional(readOnly = true)
public class OrderQueryService {

    /*
    이렇게 쿼리용 전용 서비스를 만들고 레포지토리를 여기서 조회하고 지연로딩 관련 작업도 다 여기서 진행. -> 컨트롤러에서는 이 쿼리 서비스 메소드만 호출하는 식으로 변경하면 OSIV를 비활성화해도 지연로딩 프록시객체 문제를 피할 수 있음.
    관련 dto도 컨트롤러에서 분리해 따로 클래스 만들어야함.
    이렇게 핵심 비즈니스로직은 변경이 주로 없기 때문에 따로 두고, 화면이나 API에 맞춘 서비스 로직은 자주 변경되기 때문에, 따로 여기처럼 분리해 두는게 유지 보수성이 좋음. (주로 읽기 트랜잭션 전용. 읽기에서 성능이 좌우되는 경우가 많음.)
    */

}