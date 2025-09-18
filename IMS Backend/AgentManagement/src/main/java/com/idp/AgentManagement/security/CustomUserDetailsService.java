package com.idp.AgentManagement.security;

import com.idp.AgentManagement.model.Agent;
import com.idp.AgentManagement.repository.AgentRepository;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;



@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    AgentRepository agentRepository;


    @Override
    public UserDetails loadUserByUsername(String contactInfo) throws UsernameNotFoundException {
        Agent agent = agentRepository.findByContactInfo(contactInfo);
        if(agent == null){
            throw new UsernameNotFoundException("Agent does not exist");
        }

        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername(agent.getContactInfo())
                .password("{noop}"+"1234")
                .roles("AGENT")
                .build();

        return userDetails;

    }
}
