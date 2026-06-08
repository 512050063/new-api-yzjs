
package com.newapi.yzjs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newapi.yzjs.entity.MigrationHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MigrationHistoryMapper extends BaseMapper<MigrationHistory> {

    List<MigrationHistory> selectLatestMigrationByModelName(@Param("modelName") String modelName, @Param("migrationType") String migrationType);

    List<MigrationHistory> selectFailedMigrations(@Param("migrationType") String migrationType);
}
