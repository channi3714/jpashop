package jpabook.jpashop.service;

import jpabook.jpashop.domain.Member;
import jpabook.jpashop.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly=true) //디폴트를 읽기 전용으로
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;

    //회원가입
    @Transactional // 얘만 따로 설정 설정 안적으면 디폴트가 readOnly=false
    public Long join(Member member) {
        validateDuplicateMember(member);  //중복 회원 검증
        memberRepository.save(member);
        return member.getId();
    }

    private void validateDuplicateMember(Member member) {
        List<Member> findMembers = memberRepository.findByName(member.getName());
        if (!findMembers.isEmpty()) {
            throw new IllegalStateException("이미 존재하는 회원입니다.");
        }
    }

    //회원 전체 조회
//    @Transactional(readOnly = true)
    public List<Member> findMembers() {
        return memberRepository.findAll();
    }

//    @Transactional(readOnly = true)
    public Member findOne(Long memberId) {
        return memberRepository.findOne(memberId);
    }

    @Transactional
    public void update(Long id, String name) { // 여기서 리턴 타입을 Member로 해도 되지만 영속성 컨텍스트가 끊긴 상태로 전달이 되기 때문에, void로 두거나 id 정도만 리턴함.
        Member member = memberRepository.findOne(id);
        member.setName(name); //이렇게 하면 트랜잭션이 끝나고 커밋 되는 시점에서 변경 감지. 영속성 컨텍스트에 의해서 변경 감지 후 끝날때 AOP에 의해 반영됨.

    }
}
