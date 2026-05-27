package com.course.service;

import java.util.Optional;

import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import com.course.model.Account;
import com.course.model.Role;
import com.course.model.UserDetailsImpl;
import com.course.repository.AccountRepository;
import com.course.repository.RoleRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class OAuth2AccountService extends DefaultOAuth2UserService {

    private final AccountRepository accountRepository;
    private final RoleRepository roleRepository; 

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauth2User = super.loadUser(userRequest);

        String registrationId = userRequest.getClientRegistration().getRegistrationId(); 
        String email = null;
        String fullname = null; 
        String avatarUrl = null;

        if (registrationId.equals("google")) {
            email = oauth2User.getAttribute("email");
            fullname = oauth2User.getAttribute("name");
            avatarUrl = oauth2User.getAttribute("picture");
        } else if (registrationId.equals("facebook")) {
            email = oauth2User.getAttribute("email");
            fullname = oauth2User.getAttribute("name");
            if (email == null) {
               
                String facebookId = oauth2User.getAttribute("id");
                email = "facebook_" + facebookId + "@courseweb.com";
            }
            if (oauth2User.getAttributes().containsKey("id")) {
                avatarUrl = "https://graph.facebook.com/" + oauth2User.getAttribute("id") + "/picture?type=large";
            }
        } else if (registrationId.equals("github")) {
            email = oauth2User.getAttribute("email");
            if (email == null) {
                email = oauth2User.getAttribute("login") + "@github.com"; 
            }
            fullname = oauth2User.getAttribute("name");
            if (fullname == null) {
                fullname = oauth2User.getAttribute("login"); 
            }
            avatarUrl = oauth2User.getAttribute("avatar_url");
        }

        if (email == null) {
            log.error("Email not found for OAuth2 user from provider: {}", registrationId);
            throw new OAuth2AuthenticationException("Email not found from OAuth2 provider.");
        }

        Optional<Account> existingAccount = accountRepository.findByEmail(email);
        Account account;

        if (existingAccount.isEmpty()) {
            account = new Account();
            account.setEmail(email);
            account.setFullname(fullname != null ? fullname : email);
            account.setProvider(registrationId); 
            account.setPassword(null); 
            account.setAvatarUrl(avatarUrl);
            account.setActive(true); 

            Role userRole = roleRepository.findById(3)
                    .orElseThrow(() -> new RuntimeException("Error: Role USER is not found."));
            account.setRole(userRole);
            accountRepository.save(account);
            log.info("New account registered via {} with email: {}", registrationId, email);
        } else {
            account = existingAccount.get();
            if (account.getProvider() == null || !account.getProvider().equals(registrationId)) {
                account.setProvider(registrationId);
                account.setAvatarUrl(avatarUrl != null ? avatarUrl : account.getAvatarUrl()); 
                accountRepository.save(account);
                log.info("Account updated with new provider {} for email: {}", registrationId, email);
            }
            log.info("Existing account logged in via {} with email: {}", registrationId, email);
        }

        return new UserDetailsImpl(account, oauth2User.getAttributes());
    }
}
