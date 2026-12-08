package com.jingshe.studyroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jingshe.studyroom.common.constant.JwtClaimsConstant;
import com.jingshe.studyroom.common.constant.MessageConstant;
import com.jingshe.studyroom.common.exception.BusinessException;
import com.jingshe.studyroom.dto.UserLoginDTO;
import com.jingshe.studyroom.entity.User;
import com.jingshe.studyroom.mapper.UserMapper;
import com.jingshe.studyroom.properties.JwtProperties;
import com.jingshe.studyroom.service.UserService;
import com.jingshe.studyroom.util.JwtUtil;
import com.jingshe.studyroom.vo.UserLoginVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private static final String WX_LOGIN_URL = "https://api.weixin.qq.com/sns/jscode2session";

    private final UserMapper userMapper;
    private final JwtProperties jwtProperties;
    private final ObjectMapper objectMapper;

    @Value("${studyroom.wechat.appid:}")
    private String appid;

    @Value("${studyroom.wechat.secret:}")
    private String secret;

    @Override
    public UserLoginVO login(UserLoginDTO dto) {
        String openid = resolveOpenid(dto.getCode());

        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getOpenid, openid));
        if (user == null) {
            user = User.builder()
                    .openid(openid)
                    .nickname("微信用户")
                    .build();
            userMapper.insert(user);
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.USER_ID, user.getId());
        String token = JwtUtil.createJWT(jwtProperties.getUserSecretKey(),
                jwtProperties.getUserTtl(), claims);

        return UserLoginVO.builder()
                .id(user.getId())
                .openid(user.getOpenid())
                .nickname(user.getNickname())
                .token(token)
                .build();
    }

    /**
     * 配置了微信 appid 时调用 jscode2session，否则使用本地模拟 openid，便于无小程序账号时联调
     */
    private String resolveOpenid(String code) {
        if (!StringUtils.hasText(appid)) {
            return "mock_" + code;
        }
        try {
            String url = WX_LOGIN_URL + "?appid=" + appid + "&secret=" + secret
                    + "&js_code=" + code + "&grant_type=authorization_code";
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .GET()
                    .timeout(Duration.ofSeconds(5))
                    .build();
            String body = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString())
                    .body();
            JsonNode node = objectMapper.readTree(body);
            if (!node.hasNonNull("openid")) {
                log.warn("微信登录失败: {}", body);
                throw new BusinessException(MessageConstant.LOGIN_FAILED);
            }
            return node.get("openid").asText();
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用微信登录接口异常", e);
            throw new BusinessException(MessageConstant.LOGIN_FAILED);
        }
    }
}
