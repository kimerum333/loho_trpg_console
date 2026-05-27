package com.loho.trpgconsole.auth.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.loho.trpgconsole.auth.domain.AuthCredential;
import com.loho.trpgconsole.auth.domain.AuthCredentialRepository;
import com.loho.trpgconsole.member.domain.Member;
import com.loho.trpgconsole.member.domain.MemberRepository;
import com.loho.trpgconsole.member.domain.MemberRole;
import com.loho.trpgconsole.member.domain.MemberStatus;

@Component
@Profile("local")
@ConditionalOnProperty(prefix = "loho.seed.test-accounts", name = "enabled", havingValue = "true")
public class TestAccountSeeder implements ApplicationRunner {

    private final MemberRepository memberRepository;
    private final AuthCredentialRepository credentialRepository;
    private final PasswordEncoder passwordEncoder;
    private final String password;

    public TestAccountSeeder(
            MemberRepository memberRepository,
            AuthCredentialRepository credentialRepository,
            PasswordEncoder passwordEncoder,
            @Value("${loho.seed.test-accounts.password:password123}") String password
    ) {
        this.memberRepository = memberRepository;
        this.credentialRepository = credentialRepository;
        this.passwordEncoder = passwordEncoder;
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        for (SeedAccount account : seedAccounts()) {
            upsert(account);
        }
    }

    private void upsert(SeedAccount account) {
        Member member = memberRepository.findByEmail(account.email())
                .orElseGet(() -> memberRepository.save(Member.createPlayer(account.email(), account.displayName())));

        member.changeRole(account.role());
        member.changeStatus(MemberStatus.ACTIVE);

        String passwordHash = passwordEncoder.encode(password);
        credentialRepository.findByMemberEmail(member.getEmail())
                .ifPresentOrElse(
                        credential -> credential.changePasswordHash(passwordHash),
                        () -> credentialRepository.save(AuthCredential.create(member, passwordHash))
                );
    }

    private List<SeedAccount> seedAccounts() {
        return List.of(
                new SeedAccount("admin@example.com", "Test Admin", MemberRole.ADMIN),
                new SeedAccount("gm@example.com", "Test GM", MemberRole.GM),
                new SeedAccount("player@example.com", "Test Player", MemberRole.PLAYER)
        );
    }

    private record SeedAccount(String email, String displayName, MemberRole role) {
    }
}
