package com.kftc.login.mapper;

import org.apache.ibatis.annotations.Param;

import com.kftc.login.dto.GauthUser;

public interface GauthUserMapper {

    GauthUser selectByNaverId(
        @Param("naverId") String naverId
    );

    int insertUser(GauthUser user);

    int updateLoginInfo(GauthUser user);
}