package cn.edu.xmu.javaee.productsecurity.mapper;

import cn.edu.xmu.javaee.productsecurity.mapper.po.AppUserPo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 * 登录用户数据访问接口。
 */
public interface UserPoMapper extends JpaRepository<AppUserPo, String> {

    // 统计不同 BCrypt 哈希数量，用于确认同一初始密码均使用独立盐值。
    @Query("select count(distinct u.passwordHash) from AppUserPo u")
    long countDistinctPasswordHashes();
}

