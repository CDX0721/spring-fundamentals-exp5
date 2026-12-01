package cn.edu.xmu.javaee.productsecurity.config.security;

import cn.edu.xmu.javaee.core.model.UserToken;
import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.Objects;
import java.util.Set;

import static cn.edu.xmu.javaee.core.model.Constants.PLATFORM;

/**
 * WebFlux 方法级权限判断。
 *
 * <p>登录用户拥有五个商品权限短码；目标 shopId 还必须等于 token.departId，
 * 平台账号 departId=0 可跨商铺操作。</p>
 */
@Slf4j
@Component
public class AuthenticatedUserPermissionEvaluator implements PermissionEvaluator {

    public static final String PRODUCT_CREATE = "PC";
    public static final String PRODUCT_READ = "PR";
    public static final String PRODUCT_SEARCH = "PS";
    public static final String PRODUCT_MODIFY = "PU";
    public static final String PRODUCT_DELETE = "PD";

    private static final Set<String> ALL_PERMISSIONS = Set.of(
            PRODUCT_CREATE, PRODUCT_READ, PRODUCT_SEARCH, PRODUCT_MODIFY, PRODUCT_DELETE);

    @Override
    public boolean hasPermission(Authentication authentication,
                                 Object targetDomainObject,
                                 Object permission) {
        boolean allowed = hasBusinessPermission(authentication, permission);
        log.debug("permission check principal={} authorities={} permission={} target={} allowed={}",
                authentication == null ? null : authentication.getPrincipal(),
                authentication == null ? null : authentication.getAuthorities(),
                permission, targetDomainObject, allowed);
        if (!allowed) {
            return false;
        }
        return targetDomainObject == null || shopMatches(authentication, targetDomainObject);
    }

    @Override
    public boolean hasPermission(Authentication authentication,
                                 Serializable targetId,
                                 String targetType,
                                 Object permission) {
        return hasBusinessPermission(authentication, permission)
                && (targetId == null || shopMatches(authentication, targetId));
    }

    private boolean hasBusinessPermission(Authentication authentication, Object permission) {
        if (!isLoggedIn(authentication)
                || !(permission instanceof String code)
                || !ALL_PERMISSIONS.contains(code)) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> code.equals(authority.getAuthority()));
    }

    private boolean shopMatches(Authentication authentication, Object targetShopId) {
        Long tokenShopId = tokenShopId(authentication);
        Long requestedShopId = toLong(targetShopId);
        if (tokenShopId == null || requestedShopId == null) {
            return false;
        }
        boolean matched = PLATFORM.equals(tokenShopId) || Objects.equals(tokenShopId, requestedShopId);
        log.debug("shop check tokenShopId={} requestedShopId={} matched={}",
                tokenShopId, requestedShopId, matched);
        return matched;
    }

    private Long tokenShopId(Authentication authentication) {
        Object principal = authentication.getPrincipal();
        return principal instanceof UserToken userToken ? userToken.getDepartId() : null;
    }

    private Long toLong(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value instanceof String text) {
            try {
                return Long.valueOf(text);
            } catch (NumberFormatException exception) {
                return null;
            }
        }
        return null;
    }

    private boolean isLoggedIn(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }
}


