package com.sona.storagesolution.repository;

import com.sona.storagesolution.entity.DBFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DBFileRepository extends JpaRepository<DBFile, Long> {
    List<DBFile> findAllByName(String name);
    List<DBFile> findByIsMigratedToGCSFalse();
    @Query("SELECT d FROM DBFile d WHERE d.isMigratedToGCS = false OR d.isMigratedToGCS IS NULL")
    List<DBFile> findByIsMigratedToGCSFalseOrNull();
    @Query("SELECT f FROM DBFile f WHERE (f.isMigratedToGCS = false OR f.isMigratedToGCS IS NULL) AND f.name IN :names")
    List<DBFile> findByIsMigratedToGCSFalseOrNullAndNameIn(@Param("names") List<String> names);
}
