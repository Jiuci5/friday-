package edu.friday.common.security.service;

import edu.friday.common.constant.Constants;
import edu.friday.common.security.LoginUser;
import edu.friday.config.TokenConfig;
import edu.friday.mapper.SysMenuMapper;
import edu.friday.model.vo.SysUserVO;
import edu.friday.utils.IdUtils;
import edu.friday.utils.RedisCache;
import edu.friday.utils.StringUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Service
public class TokenService {

    private final TokenConfig tokenConfig;

    @Resource
    private RedisCache redisCache;
    @Resource
    private SysPermissionService sysPermissionService;


    @Autowired
    public TokenService(TokenConfig tokenConfig) {
        this.tokenConfig = tokenConfig;
    }

    public void printTokenConfig() {
        System.out.println("Token Header: " + tokenConfig.getHeader());
        System.out.println("Token Secret: " + tokenConfig.getSecret());
        System.out.println("Token Expiration: " + tokenConfig.getExpiration());
        System.out.println("Token Prefix: " + tokenConfig.getPrefix());
        System.out.println("Token Issuer: " + tokenConfig.getIssuer());
    }

    /**
     * 将token放入缓存中
     * @param loginUser
     * @return
     */
    public String createToken(LoginUser loginUser) {
        String token = IdUtils.fastUUID();
        loginUser.setToken(token);
        refreshToken(loginUser);
        Map<String, Object> claims = new HashMap<>();
        claims.put(Constants.LOGIN_TOKEN_KEY, token);
        return createToken(claims);
    }

    public String createToken(Map<String, Object> claims) {
        String token = Jwts.builder()
                .setClaims(claims)
                .signWith(SignatureAlgorithm.HS512, tokenConfig.getSecret()).compact();
        return token;
    }

    private void refreshToken(LoginUser loginUser) {
        loginUser.setLoginTime(System.currentTimeMillis());
        loginUser.setExpireTime(loginUser.getLoginTime() + tokenConfig.getExpiration());
        //将用户权限存到缓存中
        loginUser.setPermissions(sysPermissionService.getMenuPermission(loginUser.getUser()));
        //根据uuid将loginUser缓存
        String userKey = getTokenKey(loginUser.getToken());
        redisCache.storeToken(userKey, loginUser, tokenConfig.getExpiration(), 30);
    }

    private String getTokenKey(String token) {
        return Constants.LOGIN_TOKEN_KEY + token;
    }

    public LoginUser getLoginUser(HttpServletRequest  request) {
        String token = getToken(request);
        if (StringUtils.isNotEmpty(token)) {
            if (redisCache.hasKey(getTokenKey(token))) {{
                    return (LoginUser) redisCache.getValue(getTokenKey(token));
                }
            }
            Claims claims = parseToken(token);
            String uuid = claims.get(Constants.LOGIN_TOKEN_KEY).toString();
            String userKey = getTokenKey(uuid);
            LoginUser loginUser = (LoginUser) redisCache.getValue(userKey);

            //角色集合
            Set<String> roles1 = sysPermissionService.getRolePermission(loginUser.getUser());
            Set<String> roles2 = new HashSet<>();
            //角色集合
            for (String role : roles1) {
                if ("1".equals(role)) {
                    roles2.add("admin");
                }else  {
                    roles2.add("common");
                }

            }

            //权限集合
            Set<String> permissions = sysPermissionService.getMenuPermission(loginUser.getUser());
            loginUser.setPermissions(permissions);
            SysUserVO userVO = loginUser.getUser();
            userVO.setRoles(roles2);
            userVO.setRoleIds(roles1);
            loginUser.setUser(userVO);
            redisCache.storeToken(userKey, loginUser, tokenConfig.getExpiration(), 30);
            return loginUser;
        }
        return null;
    }

    public String getToken(HttpServletRequest request) {
        String token = request.getHeader(tokenConfig.getHeader());
        if (StringUtils.isNotEmpty(token) && token.startsWith(Constants.TOKEN_PREFIX)) {
            token = token.replace(Constants.TOKEN_PREFIX, "");
        }
        return token;
    }

    /**
     * 解析 JWT Token
     */
    private Claims parseToken(String token) {
        // Key key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
        return Jwts.parser()
                .setSigningKey( tokenConfig.getSecret())
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 20分钟内自动刷新缓存
     * @param loginUser
     */
    public void verifyToken(LoginUser loginUser) {
        long expire = loginUser.getExpireTime();
        long currentTime = System.currentTimeMillis();
        if (expire - currentTime < tokenConfig.getExpiration()) {
            refreshToken(loginUser);
        }
    }
}