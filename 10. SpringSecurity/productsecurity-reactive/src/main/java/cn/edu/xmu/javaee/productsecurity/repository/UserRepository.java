package cn.edu.xmu.javaee.productsecurity.repository;

import cn.edu.xmu.javaee.productsecurity.repository.entity.AppUserEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Mono;

/**
 * 登录用户响应式数据访问接口。
 */
public interface UserRepository extends R2dbcRepository<AppUserEntity, String> {

    @Query("SELECT COUNT(DISTINCT password_hash) FROM app_user")
    Mono<Long> countDistinctPasswordHashes();
}
