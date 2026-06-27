package com.kftc.login.service;

import org.springframework.stereotype.Service;

import com.kftc.login.dto.GauthUser;
import com.kftc.login.dto.NaverUser;
import com.kftc.login.mapper.GauthUserMapper;

@Service
public class GauthUserService {

    private final GauthUserMapper gauthUserMapper;

    public GauthUserService(
            GauthUserMapper gauthUserMapper
    ) {
        this.gauthUserMapper = gauthUserMapper;
    }

    public GauthUser loginOrRegister(
            NaverUser naverUser
    ) {

        GauthUser existingUser =
            gauthUserMapper.selectByNaverId(
                naverUser.getId()
            );

        if (existingUser == null) {

            GauthUser newUser =
                new GauthUser();

            newUser.setNaverId(
                naverUser.getId()
            );

            newUser.setUserName(
                naverUser.getName()
            );

            newUser.setEmail(
                naverUser.getEmail()
            );

            gauthUserMapper.insertUser(newUser);

        } else {

            existingUser.setUserName(
                naverUser.getName()
            );

            existingUser.setEmail(
                naverUser.getEmail()
            );

            gauthUserMapper.updateLoginInfo(
                existingUser
            );
        }

        return gauthUserMapper.selectByNaverId(
            naverUser.getId()
        );
    }

    public GauthUser findByNaverId(
            String naverId
    ) {
        return gauthUserMapper.selectByNaverId(
            naverId
        );
    }
}