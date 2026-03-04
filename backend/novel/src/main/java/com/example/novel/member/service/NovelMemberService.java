package com.example.novel.member.service;

import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.novel.member.dto.MemberDTO;
import com.example.novel.member.dto.RegisterDTO;
import com.example.novel.member.entity.Member;
import com.example.novel.member.entity.constant.MemberRole;
import com.example.novel.member.repository.MemberRepository;

import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.extern.log4j.Log4j2;

@RequiredArgsConstructor
@Setter
@ToString
@Log4j2
@Service
public class NovelMemberService implements UserDetailsService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    // 회원가입 + 이메일 중복 확인 후 돌려보내기, 중복 시 메세지
    public void register(RegisterDTO dto) throws IllegalStateException {

        // 중복 이메일 확인
        Optional<Member> result = memberRepository.findById(dto.getEmail());
        if (result.isPresent()) {
            throw new IllegalStateException("이미 가입된 회원입니다."); // throw => return
        }

        Member member = Member.builder()
                .email(dto.getEmail())
                .nickname(dto.getNickname())
                .fromSocial(false)
                .pw(passwordEncoder.encode(dto.getPassword()))
                .build();
        member.addRole(MemberRole.MEMBER);
        memberRepository.save(member);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("clubservice username {} ", username);

        // orElseThrow() => NoSuchElementException
        Member member = memberRepository.findByEmailAndFromSocial(username, false)
                .orElseThrow(() -> new UsernameNotFoundException("이메일 확인"));

        // member => MemberDTO
        MemberDTO dto = new MemberDTO(member.getEmail(), member.getPw(), member.getNickname(), member.isFromSocial(),
                member.getRoles().stream().map(role -> role.name()).collect(Collectors.toList()));

        dto.setNickname(member.getNickname());

        return dto;
    }

}
